package com.farshid78.priceintelligence.connectors.digikala

import com.farshid78.priceintelligence.core.connectors.*
import com.farshid78.priceintelligence.core.connectors.ConnectorResult.*
import com.farshid78.priceintelligence.core.logging.ErrorLog
import io.ktor.client.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.encodeURLQueryComponent
import kotlinx.serialization.json.*

class DigikalaConnector(
    private val httpClient: HttpClient = HttpClient(),
    override val storeId: String = "digikala",
) : StoreConnector {

    override val metadata: SourceMetadata = SourceMetadata(
        storeId = storeId,
        storeName = "Digikala",
        connectorVersion = "1.0",
        baseUrl = "https://api.digikala.com",
        supportedFeatures = setOf("details", "price", "stock", "seller", "warranty", "image"),
    )

    override suspend fun initialize(): ConnectorResult<Unit> = Success(Unit)

    override suspend fun healthCheck(): ConnectorResult<ConnectorStatus> = Success(ConnectorStatus.ACTIVE)

    override suspend fun searchByCategory(categoryId: String, page: Int): ConnectorResult<List<SearchResult>> = try {
        val resp = httpClient.get("https://api.digikala.com/discovery/api/v1/search?categories%5B0%5D=$categoryId&page=$page&has_selling_stock=1") {
            header("User-Agent", "PriceIntelligence/0.1 (Kotlin Multiplatform)")
        }
        val status = resp.status.value
        val body = resp.bodyAsText()
        if (status !in 200..299) return Failure(ConnectorError.NetworkError("http $status"))
        val results = parseCategoryResponse(body)
        if (results.isEmpty()) Failure(ConnectorError.ParseError("empty")) else Success(results)
    } catch (e: Exception) {
        ErrorLog.record(storeId, e.message ?: "network error")
        Failure(ConnectorError.NetworkError(e.message ?: "network error", e))
    }

    override suspend fun listCategories(): ConnectorResult<List<Category>> {
        return try {
            val discovered = discoverCategories()
            if (discovered.isEmpty()) {
                Success(listOf(
                    Category("1", "موبایل"), Category("2", "کالای دیجیتال"), Category("3", "خانه و آشپزخانه"),
                ))
            } else {
                Success(discovered)
            }
        } catch (e: Exception) {
            ErrorLog.record(storeId, e.message ?: "category discovery failed")
            Success(listOf(
                Category("1", "موبایل"), Category("2", "کالای دیجیتال"), Category("3", "خانه و آشپزخانه"),
            ))
        }
    }

    suspend fun discoverCategories(): List<Category> {
        val seeds = listOf("موبایل", "لپ تاپ", "پوشاک", "خانه", "آرایشی", "خودرو", "کتاب", "اسباب بازی", "ورزش", "ابزار", "سوپرمارکت", "دیجیتال")
        val seenTitles = mutableSetOf<String>()
        val suggestions = mutableListOf<String>()
        for (seed in seeds) {
            try {
                val resp = httpClient.get("https://api.digikala.com/discovery/api/v2/autocomplete?q=${seed.encodeURLQueryComponent()}") {
                    header("User-Agent", "PriceIntelligence/0.1 (Kotlin Multiplatform)")
                }
                val body = resp.bodyAsText()
                val root = Json.parseToJsonElement(body).jsonObject
                val items = root["data"]?.jsonObject?.get("auto_complete")?.jsonArray ?: continue
                for (it in items) {
                    val o = it.jsonObject
                    if (o["type"]?.jsonPrimitive?.content != "category") continue
                    val title = o["category_title"]?.jsonPrimitive?.content ?: continue
                    if (title in seenTitles) continue
                    seenTitles.add(title)
                    suggestions.add(title)
                }
            } catch (_: Exception) { }
        }
        // resolve numeric id for each unique category title via v2 search
        val result = mutableListOf<Category>()
        val seenIds = mutableSetOf<String>()
        for (title in suggestions) {
            try {
                val resp = httpClient.get("https://api.digikala.com/discovery/api/v2/search?q=${title.encodeURLQueryComponent()}&page=1") {
                    header("User-Agent", "PriceIntelligence/0.1 (Kotlin Multiplatform)")
                }
                val body = resp.bodyAsText()
                val root = Json.parseToJsonElement(body).jsonObject
                val ids = root["data"]?.jsonObject?.get("query_attributes")?.jsonObject?.get("category_ids")?.jsonArray
                val id = ids?.firstOrNull()?.jsonPrimitive?.content ?: continue
                if (id in seenIds) continue
                seenIds.add(id)
                result.add(Category(id, title))
            } catch (_: Exception) { }
        }
        return result
    }

    override suspend fun searchProducts(query: String): ConnectorResult<List<SearchResult>> = try {
        val resp = httpClient.get("https://api.digikala.com/discovery/api/v2/search?q=${query.encodeURLQueryComponent()}&page=1") {
            header("User-Agent", "PriceIntelligence/0.1 (Kotlin Multiplatform)")
        }
        val status = resp.status.value
        val contentType = resp.headers["Content-Type"] ?: ""
        val body = resp.bodyAsText()
        if (status !in 200..299) return Failure(ConnectorError.NetworkError("http $status"))
        if (!contentType.contains("json", ignoreCase = true) && !body.trimStart().startsWith("{")) {
            return Failure(ConnectorError.BlockedError("non-json response (status=$status, content-type=$contentType)"))
        }
        val root = Json.parseToJsonElement(body).jsonObject
        val listing = root["data"]?.jsonObject?.get("widgets")?.jsonArray
            ?.firstOrNull { it.jsonObject["type"]?.jsonPrimitive?.content == "vertical_product_listing" }
            ?.jsonObject?.get("data")?.jsonObject?.get("widgets")?.jsonArray
        val results = parseSearchResponse(body)
        Success(results)
    } catch (e: Exception) {
        ErrorLog.record(storeId, e.message ?: "network error")
        Failure(ConnectorError.NetworkError(e.message ?: "network error", e))
    }

    override suspend fun fetchProductDetails(url: String): ConnectorResult<ProductDetails> {
        val id = url.substringAfterLast("/").filter { it.isDigit() }
        if (id.isBlank()) return Failure(ConnectorError.NotFoundError("invalid product url"))
        return try {
            val resp = httpClient.get("https://api.digikala.com/v2/product/$id/") {
                header("User-Agent", "PriceIntelligence/0.1 (Kotlin Multiplatform)")
            }
            val status = resp.status.value
            val contentType = resp.headers["Content-Type"] ?: ""
            val body = resp.bodyAsText()
            if (status !in 200..299) return Failure(ConnectorError.BlockedError("http $status (anti-bot or not available)"))
            if (!contentType.contains("json", ignoreCase = true) && !body.trimStart().startsWith("{")) {
                return Failure(ConnectorError.BlockedError("non-json response (status=$status, content-type=$contentType)"))
            }
            val details = parseResponse(body)
            if (details != null) Success(details) else Failure(ConnectorError.ParseError("empty response"))
        } catch (e: Exception) {
            ErrorLog.record(storeId, e.message ?: "network error")
            Failure(ConnectorError.NetworkError(e.message ?: "network error", e))
        }
    }

    override suspend fun fetchOffers(url: String): ConnectorResult<List<OfferResult>> {
        val r = fetchProductDetails(url)
        return when (r) {
            is Success -> {
                val d = r.value
                val price = d.specs["selling_price"]?.toLongOrNull()
                if (price != null) Success(listOf(OfferResult(price, "IRR", "marketable", d.specs["seller"], System.currentTimeMillis())))
                else Failure(ConnectorError.ParseError("no price"))
            }
            is Failure -> r
        }
    }

    override suspend fun fetchStock(url: String): ConnectorResult<StockResult> {
        val r = fetchProductDetails(url)
        return when (r) {
            is Success -> {
                val status = r.value.specs["status"] ?: "unknown"
                Success(StockResult(status == "marketable", null, System.currentTimeMillis()))
            }
            is Failure -> r
        }
    }

    override fun parseProduct(raw: String): ConnectorResult<ProductDetails> {
        val d = parseResponse(raw)
        return if (d != null) Success(d) else Failure(ConnectorError.ParseError("parse failed"))
    }

    override fun normalizeData(details: ProductDetails): ProductDetails = details

    override fun validateResult(details: ProductDetails): Boolean =
        details.title.isNotBlank() && details.url.isNotBlank()

    override fun getSourceMetadata(): SourceMetadata = metadata

    fun parseCategoryResponse(json: String): List<SearchResult> {
        return try {
            val root = Json.parseToJsonElement(json).jsonObject
            val products = root["data"]?.jsonObject?.get("products")?.jsonArray ?: return emptyList()
            products.mapNotNull { p ->
                val o = p.jsonObject
                val title = o["title_fa"]?.jsonPrimitive?.content ?: return@mapNotNull null
                val uri = o["url"]?.jsonObject?.get("uri")?.jsonPrimitive?.content ?: ""
                val url = if (uri.startsWith("http")) uri else "https://www.digikala.com$uri"
                val price = o["default_variant"]?.jsonObject?.get("price")?.jsonObject?.get("selling_price")?.jsonPrimitive?.long
                val thumb = o["images"]?.jsonObject?.get("main")?.jsonObject?.get("url")?.jsonArray?.firstOrNull()?.jsonPrimitive?.content
                SearchResult(title = title, url = url, priceMinor = price, currency = "IRR", thumbnailUrl = thumb)
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun parseSearchResponse(json: String): List<SearchResult> {
        return try {
            val root = Json.parseToJsonElement(json).jsonObject
            val listing = root["data"]?.jsonObject?.get("widgets")?.jsonArray
                ?.firstOrNull { it.jsonObject["type"]?.jsonPrimitive?.content == "vertical_product_listing" }
                ?.jsonObject?.get("data")?.jsonObject?.get("widgets")?.jsonArray
            listing?.mapNotNull { w ->
                val p = w.jsonObject["data"]?.jsonObject ?: return@mapNotNull null
                val id = p["id"]?.jsonPrimitive?.long ?: return@mapNotNull null
                val title = p["title_fa"]?.jsonPrimitive?.content ?: return@mapNotNull null
                val uri = p["url"]?.jsonObject?.get("uri")?.jsonPrimitive?.content ?: ""
                val url = "https://www.digikala.com$uri"
                val price = p["default_variant"]?.jsonObject?.get("price")?.jsonObject?.get("selling_price")?.jsonPrimitive?.long
                SearchResult(title = title, url = url, priceMinor = price, currency = "IRR", thumbnailUrl = null)
            } ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun parseResponse(json: String): ProductDetails? {
        return try {
            val root = Json.parseToJsonElement(json).jsonObject
            val product = root["data"]?.jsonObject?.get("product")?.jsonObject ?: return null
            val id = product["id"]?.jsonPrimitive?.long ?: return null
            val title = product["title_fa"]?.jsonPrimitive?.content ?: ""
            val uri = product["url"]?.jsonObject?.get("uri")?.jsonPrimitive?.content ?: ""
            val url = "https://www.digikala.com$uri"
            val brand = product["brand"]?.jsonObject?.get("title_fa")?.jsonPrimitive?.content
            val status = product["status"]?.jsonPrimitive?.content
            val images = product["images"]?.jsonObject?.get("main")?.jsonObject
                ?.get("url")?.jsonArray?.mapNotNull { it.jsonPrimitive.contentOrNull } ?: emptyList()
            val seller = product["default_variant"]?.jsonObject?.get("seller")?.jsonObject
                ?.get("title")?.jsonPrimitive?.content
            val sellingPrice = product["default_variant"]?.jsonObject?.get("price")?.jsonObject
                ?.get("selling_price")?.jsonPrimitive?.long
            val rrpPrice = product["default_variant"]?.jsonObject?.get("price")?.jsonObject
                ?.get("rrp_price")?.jsonPrimitive?.long
            val warranty = product["warranty"]?.jsonObject?.get("title_fa")?.jsonPrimitive?.content
            val specs = mutableMapOf<String, String>()
            specs["status"] = status ?: ""
            if (sellingPrice != null) specs["selling_price"] = sellingPrice.toString()
            if (rrpPrice != null) specs["rrp_price"] = rrpPrice.toString()
            if (seller != null) specs["seller"] = seller
            if (warranty != null) specs["warranty"] = warranty
            ProductDetails(
                title = title,
                url = url,
                brand = brand,
                model = null,
                mpn = null,
                gtin = null,
                specs = specs,
                images = images,
            )
        } catch (e: Exception) {
            null
        }
    }
}
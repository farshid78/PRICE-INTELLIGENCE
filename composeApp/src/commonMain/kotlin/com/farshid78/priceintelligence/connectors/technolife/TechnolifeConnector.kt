package com.farshid78.priceintelligence.connectors.technolife

import com.farshid78.priceintelligence.core.connectors.*
import com.farshid78.priceintelligence.core.connectors.ConnectorResult.*
import com.farshid78.priceintelligence.core.logging.ErrorLog
import io.ktor.client.*
import io.ktor.client.request.*
import io.ktor.client.call.*
import io.ktor.client.statement.*
import io.ktor.http.encodeURLQueryComponent
import kotlinx.serialization.json.*

class TechnolifeConnector(
    private val httpClient: HttpClient = HttpClient(),
    override val storeId: String = "technolife",
) : StoreConnector {

    override val metadata: SourceMetadata = SourceMetadata(
        storeId = storeId,
        storeName = "Technolife",
        connectorVersion = "1.0",
        baseUrl = "https://www.technolife.com",
        supportedFeatures = setOf("search", "details", "price", "stock"),
    )

    override suspend fun initialize(): ConnectorResult<Unit> = Success(Unit)

    override suspend fun healthCheck(): ConnectorResult<ConnectorStatus> = try {
        val resp = httpClient.get("https://www.technolife.com/") {
            header("User-Agent", "PriceIntelligence/0.1 (Kotlin Multiplatform)")
        }
        val body = String(resp.body<ByteArray>(), Charsets.UTF_8)
        if (resp.status.value in 200..299) Success(ConnectorStatus.ACTIVE) else Failure(ConnectorError.NetworkError("http ${resp.status.value}"))
    } catch (e: Exception) {
        ErrorLog.record(storeId, e.message ?: "network error")
        Failure(ConnectorError.NetworkError(e.message ?: "network error", e))
    }

    private fun extractNextData(html: String): JsonObject? = try {
        val regex = Regex("""<script id="__NEXT_DATA__" type="application/json">(.*?)</script>""", RegexOption.DOT_MATCHES_ALL)
        val m = regex.find(html) ?: return null
        Json.parseToJsonElement(m.groupValues[1]).jsonObject
    } catch (e: Exception) {
        null
    }

    override suspend fun searchProducts(query: String): ConnectorResult<List<SearchResult>> = try {
        val url = "https://www.technolife.com/product/list/search?keywords=${query.encodeURLQueryComponent()}"
        val resp = httpClient.get(url) {
            header("User-Agent", "PriceIntelligence/0.1 (Kotlin Multiplatform)")
        }
        val status = resp.status.value
        val html = String(resp.body<ByteArray>(), Charsets.UTF_8)
        if (status !in 200..299) return Failure(ConnectorError.NetworkError("http $status"))
        val root = extractNextData(html) ?: return Failure(ConnectorError.ParseError("no __NEXT_DATA__"))
        val queries = root["props"]?.jsonObject?.get("pageProps")?.jsonObject?.get("dehydratedState")?.jsonObject?.get("queries")?.jsonArray
        val searchQuery = queries?.getOrNull(4)?.jsonObject?.get("state")?.jsonObject?.get("data")?.jsonObject
        val pages = searchQuery?.get("pages")?.jsonArray
        val results = pages?.firstOrNull()?.jsonObject?.get("results")?.jsonArray
        val list = results?.mapNotNull { el ->
            val o = el.jsonObject
            val name = o["name"]?.jsonPrimitive?.content ?: return@mapNotNull null
            val code = o["code"]?.jsonPrimitive?.content ?: return@mapNotNull null
            val numericId = code.removePrefix("TLP-")
            val productUrl = "https://www.technolife.com/product-$numericId"
            val price = o["discounted_price"]?.jsonPrimitive?.longOrNull ?: o["normal_price"]?.jsonPrimitive?.longOrNull
            val image = o["image"]?.jsonPrimitive?.content
            val thumb = if (image != null) "https://www.technolife.com$image" else null
            SearchResult(title = name, url = productUrl, priceMinor = price, currency = "IRR", thumbnailUrl = thumb)
        } ?: emptyList()
        Success(list)
    } catch (e: Exception) {
        ErrorLog.record(storeId, e.message ?: "network error")
        Failure(ConnectorError.NetworkError(e.message ?: "network error", e))
    }

    override suspend fun fetchProductDetails(url: String): ConnectorResult<ProductDetails> {
        return try {
            val resp = httpClient.get(url)
            val html = resp.bodyAsText()
            val details = parseProductDetails(html)
            if (details != null) Success(details.copy(url = details.url.ifBlank { url })) else Failure(ConnectorError.ParseError("empty response"))
        } catch (e: Exception) {
            Failure(ConnectorError.NetworkError(e.message ?: "network error", e))
        }
    }

    override suspend fun fetchOffers(url: String): ConnectorResult<List<OfferResult>> {
        val r = fetchProductDetails(url)
        return when (r) {
            is Success -> {
                val d = r.value
                val price = d.specs["selling_price"]?.toLongOrNull()
                if (price != null) Success(listOf(OfferResult(price, "IRR", d.specs["status"] ?: "unknown", null, System.currentTimeMillis())))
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
                Success(StockResult(status.contains("موجود"), null, System.currentTimeMillis()))
            }
            is Failure -> r
        }
    }

    override fun parseProduct(raw: String): ConnectorResult<ProductDetails> {
        val d = parseProductDetails(raw)
        return if (d != null) Success(d) else Failure(ConnectorError.ParseError("parse failed"))
    }

    override fun normalizeData(details: ProductDetails): ProductDetails = details

    override fun validateResult(details: ProductDetails): Boolean =
        details.title.isNotBlank() && details.url.isNotBlank()

    override fun getSourceMetadata(): SourceMetadata = metadata

    private fun extractNextDataFromString(raw: String): JsonObject? {
        if (raw.trim().startsWith("<")) {
            val regex = Regex("""<script id="__NEXT_DATA__" type="application/json">(.*?)</script>""", RegexOption.DOT_MATCHES_ALL)
            val m = regex.find(raw) ?: return null
            return try { Json.parseToJsonElement(m.groupValues[1]).jsonObject } catch (e: Exception) { null }
        }
        return try { Json.parseToJsonElement(raw).jsonObject } catch (e: Exception) { null }
    }

    fun parseSearchResponse(raw: String): List<SearchResult> {
        return try {
            val root = extractNextDataFromString(raw)
            val results = when {
                root?.get("results") is JsonArray -> root?.get("results")?.jsonArray
                else -> {
                    val queries = root?.get("props")?.jsonObject?.get("pageProps")?.jsonObject?.get("dehydratedState")?.jsonObject?.get("queries")?.jsonArray
                    val searchQuery = queries?.getOrNull(4)?.jsonObject?.get("state")?.jsonObject?.get("data")?.jsonObject
                    searchQuery?.get("pages")?.jsonArray?.firstOrNull()?.jsonObject?.get("results")?.jsonArray
                }
            }
            results?.mapNotNull { el ->
                val o = el.jsonObject
                val name = o["name"]?.jsonPrimitive?.content ?: return@mapNotNull null
                val code = o["code"]?.jsonPrimitive?.content ?: return@mapNotNull null
                val numericId = code.removePrefix("TLP-")
                val productUrl = "https://www.technolife.com/product-$numericId"
                val price = o["discounted_price"]?.jsonPrimitive?.longOrNull ?: o["normal_price"]?.jsonPrimitive?.longOrNull
                val image = o["image"]?.jsonPrimitive?.content
                val thumb = if (image != null) "https://www.technolife.com$image" else null
                SearchResult(title = name, url = productUrl, priceMinor = price, currency = "IRR", thumbnailUrl = thumb)
            } ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun parseProductDetails(raw: String): ProductDetails? {
        return try {
            val root = extractNextDataFromString(raw) ?: return null
            val pp = root["props"]?.jsonObject?.get("pageProps")?.jsonObject ?: return null
            val data = pp["dehydratedState"]?.jsonObject?.get("queries")?.jsonArray?.getOrNull(0)?.jsonObject?.get("state")?.jsonObject?.get("data")?.jsonObject
            val info = data?.get("product_info")?.jsonObject ?: return null
            val title = info["title"]?.jsonPrimitive?.content ?: return null
            val model = info["model"]?.jsonPrimitive?.content
            val brand = info["brand"]?.jsonObject?.get("name")?.jsonPrimitive?.content
            val images = info["main_image"]?.jsonPrimitive?.contentOrNull?.let { listOf("https://www.technolife.com$it") } ?: emptyList()
            val specs = mutableMapOf<String, String>()
            info["sample_configurations"]?.jsonArray?.forEach { el ->
                val s = el.jsonPrimitive.contentOrNull ?: return@forEach
                val parts = s.split(":", limit = 2)
                if (parts.size == 2) specs[parts[0].trim()] = parts[1].trim()
            }
            val sellerComp = data?.get("seller_items_component")?.jsonArray
            val firstSeller = sellerComp?.firstOrNull()?.jsonObject?.get("seller_items")?.jsonArray?.firstOrNull()?.jsonObject
            val price = firstSeller?.get("discounted_price")?.jsonPrimitive?.longOrNull ?: firstSeller?.get("price")?.jsonPrimitive?.longOrNull
            if (price != null) specs["selling_price"] = price.toString()
            val stockStatus = firstSeller?.get("stock_text")?.jsonPrimitive?.content
            if (stockStatus != null) specs["status"] = stockStatus
            val canonical = info["canonical"]?.jsonPrimitive?.content ?: ""
            ProductDetails(title = title, url = canonical.ifBlank { "" }, brand = brand, model = model, mpn = null, gtin = null, specs = specs, images = images)
        } catch (e: Exception) {
            null
        }
    }
}
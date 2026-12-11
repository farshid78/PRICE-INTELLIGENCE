package com.farshid78.priceintelligence.connectors.fake

import com.farshid78.priceintelligence.core.connectors.*
import com.farshid78.priceintelligence.core.connectors.ConnectorResult.*

class FakeStoreConnector(
    override val storeId: String = "fake-store",
    var status: ConnectorStatus = ConnectorStatus.ACTIVE,
    var searchResults: List<SearchResult> = emptyList(),
    var productDetails: ProductDetails? = null,
    var offers: List<OfferResult> = emptyList(),
    var stock: StockResult? = null,
    var shouldFail: Boolean = false,
    var failError: ConnectorError = ConnectorError.UnknownError("fake failure"),
    var delayMs: Long = 0,
) : StoreConnector {

    override val metadata: SourceMetadata = SourceMetadata(
        storeId = storeId,
        storeName = "Fake Store",
        connectorVersion = "1.0",
        baseUrl = "https://fake.example.com",
        supportedFeatures = setOf("search", "details", "offers", "stock"),
    )

    override suspend fun initialize(): ConnectorResult<Unit> =
        if (shouldFail) Failure(failError) else Success(Unit)

    override suspend fun healthCheck(): ConnectorResult<ConnectorStatus> =
        if (shouldFail) Failure(failError) else Success(status)

    override suspend fun searchProducts(query: String): ConnectorResult<List<SearchResult>> {
        if (delayMs > 0) kotlinx.coroutines.delay(delayMs)
        return if (shouldFail) Failure(failError) else Success(searchResults)
    }

    override suspend fun fetchProductDetails(url: String): ConnectorResult<ProductDetails> {
        if (delayMs > 0) kotlinx.coroutines.delay(delayMs)
        return if (shouldFail) Failure(failError)
        else productDetails?.let { Success(it) } ?: Failure(ConnectorError.NotFoundError("not found"))
    }

    override suspend fun fetchOffers(url: String): ConnectorResult<List<OfferResult>> =
        if (shouldFail) Failure(failError) else Success(offers)

    override suspend fun fetchStock(url: String): ConnectorResult<StockResult> =
        if (shouldFail) Failure(failError)
        else stock?.let { Success(it) } ?: Failure(ConnectorError.NotFoundError("not found"))

    override fun parseProduct(raw: String): ConnectorResult<ProductDetails> =
        if (shouldFail) Failure(failError)
        else productDetails?.let { Success(it) } ?: Failure(ConnectorError.ParseError("parse failed"))

    override fun normalizeData(details: ProductDetails): ProductDetails = details

    override fun validateResult(details: ProductDetails): Boolean =
        details.title.isNotBlank() && details.url.isNotBlank()

    override fun getSourceMetadata(): SourceMetadata = metadata
}
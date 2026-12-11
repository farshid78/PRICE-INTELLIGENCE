package com.farshid78.priceintelligence.core.connectors

interface StoreConnector {
    val storeId: String
    val metadata: SourceMetadata

    suspend fun initialize(): ConnectorResult<Unit>
    suspend fun healthCheck(): ConnectorResult<ConnectorStatus>
    suspend fun searchProducts(query: String): ConnectorResult<List<SearchResult>>
    suspend fun listCategories(): ConnectorResult<List<Category>> = ConnectorResult.Success(emptyList())
    suspend fun searchByCategory(categoryId: String, page: Int = 1): ConnectorResult<List<SearchResult>> = searchProducts("")
    suspend fun fetchProductDetails(url: String): ConnectorResult<ProductDetails>
    suspend fun fetchOffers(url: String): ConnectorResult<List<OfferResult>>
    suspend fun fetchStock(url: String): ConnectorResult<StockResult>
    fun parseProduct(raw: String): ConnectorResult<ProductDetails>
    fun normalizeData(details: ProductDetails): ProductDetails
    fun validateResult(details: ProductDetails): Boolean
    fun getSourceMetadata(): SourceMetadata
}
package com.farshid78.priceintelligence.core.connectors

data class SourceMetadata(
    val storeId: String,
    val storeName: String,
    val connectorVersion: String,
    val baseUrl: String,
    val supportedFeatures: Set<String> = emptySet(),
)

data class Category(
    val id: String,
    val name: String,
    val parentId: String? = null,
)

data class SearchResult(
    val title: String,
    val url: String,
    val priceMinor: Long?,
    val currency: String?,
    val thumbnailUrl: String?,
)

data class ProductDetails(
    val title: String,
    val url: String,
    val brand: String?,
    val model: String?,
    val mpn: String?,
    val gtin: String?,
    val specs: Map<String, String> = emptyMap(),
    val images: List<String> = emptyList(),
)

data class PriceResult(
    val priceMinor: Long,
    val currency: String,
    val observedAt: Long,
)

data class StockResult(
    val inStock: Boolean,
    val quantity: Int?,
    val observedAt: Long,
)

data class OfferResult(
    val priceMinor: Long,
    val currency: String,
    val stockStatus: String,
    val sellerName: String?,
    val observedAt: Long,
)

sealed class ConnectorResult<out T> {
    data class Success<T>(val value: T) : ConnectorResult<T>()
    data class Failure(val error: ConnectorError) : ConnectorResult<Nothing>()
}
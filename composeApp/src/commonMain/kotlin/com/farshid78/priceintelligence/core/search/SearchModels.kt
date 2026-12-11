package com.farshid78.priceintelligence.core.search

import com.farshid78.priceintelligence.core.domain.Product

data class StoredSearchResult(
    val product: Product,
    val url: String,
    val priceMinor: Long,
)

data class SearchQuery(
    val text: String = "",
    val categoryId: Long? = null,
    val brand: String? = null,
    val minPrice: Long? = null,
    val maxPrice: Long? = null,
    val inStockOnly: Boolean = false,
    val storeIds: Set<Long> = emptySet(),
    val specs: Map<String, String> = emptyMap(),
)

data class OfferSummary(
    val storeId: Long,
    val storeName: String,
    val sellerName: String?,
    val priceMinor: Long,
    val shippingMinor: Long = 0,
    val feesMinor: Long = 0,
    val discountMinor: Long = 0,
    val inStock: Boolean,
    val warranty: String?,
    val observedAt: Long,
    val productUrl: String = "",
    val sellerTrustScore: Int = 50,
) {
    val finalPriceMinor: Long get() = priceMinor + shippingMinor + feesMinor - discountMinor
}

data class ComparisonResult(
    val product: Product,
    val offers: List<OfferSummary>,
    val bestOffer: OfferSummary?,
)
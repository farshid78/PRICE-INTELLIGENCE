package com.farshid78.priceintelligence.core.search

enum class SortMode { LOWEST_PRICE, SELLER_TRUST, WARRANTY, STOCK, BEST_VALUE }

object ComparisonEngine {

    fun sort(offers: List<OfferSummary>, mode: SortMode): List<OfferSummary> = when (mode) {
        SortMode.LOWEST_PRICE -> offers.sortedBy { it.finalPriceMinor }
        SortMode.SELLER_TRUST -> offers.sortedByDescending { it.sellerTrustScore }
        SortMode.WARRANTY -> offers.sortedByDescending { it.warranty?.length ?: 0 }
        SortMode.STOCK -> offers.sortedByDescending { it.inStock }
        SortMode.BEST_VALUE -> offers.sortedBy { it.finalPriceMinor - (it.sellerTrustScore * 1000) }
    }

    fun bestOffer(offers: List<OfferSummary>): OfferSummary? =
        offers.minByOrNull { it.finalPriceMinor }
}
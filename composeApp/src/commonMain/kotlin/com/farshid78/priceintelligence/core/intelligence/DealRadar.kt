package com.farshid78.priceintelligence.core.intelligence

import com.farshid78.priceintelligence.core.price.PricePoint

enum class DealType { PRICE_DROP, HISTORICAL_LOW, MARKET_ANOMALY, RESTOCK, NEW_DEAL }

data class Deal(
    val productId: Long,
    val type: DealType,
    val reason: String,
    val currentPrice: Long,
    val referencePrice: Long?,
)

object DealRadar {
    fun scan(
        productId: Long,
        current: Long,
        previous: Long?,
        history: List<PricePoint>,
        marketAverage: Double?,
        wasOutOfStock: Boolean,
        inStock: Boolean,
    ): List<Deal> {
        val deals = mutableListOf<Deal>()
        // Price drop
        if (previous != null && current < previous) {
            val dropPct = (previous - current).toDouble() / previous * 100.0
            if (dropPct >= 5.0) {
                deals.add(Deal(productId, DealType.PRICE_DROP, "Price dropped ${"%.1f".format(dropPct)}%", current, previous))
            }
        }
        // Historical low
        if (history.isNotEmpty() && current <= history.minOf { it.priceMinor }) {
            deals.add(Deal(productId, DealType.HISTORICAL_LOW, "At historical low", current, null))
        }
        // Market anomaly
        if (marketAverage != null && current < marketAverage * 0.85) {
            deals.add(Deal(productId, DealType.MARKET_ANOMALY, "Below market average", current, marketAverage.toLong()))
        }
        // Restock
        if (wasOutOfStock && inStock) {
            deals.add(Deal(productId, DealType.RESTOCK, "Back in stock", current, null))
        }
        return deals
    }
}
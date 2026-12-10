package com.farshid78.priceintelligence.core.price

enum class DiscountVerdict {
    REAL_DISCOUNT_SUPPORTED,
    SUSPICIOUS_DISCOUNT,
    NORMAL_PRICE,
    ABOVE_MARKET,
    INSUFFICIENT_HISTORY,
    PRICE_ANOMALY,
}

data class DiscountAnalysis(
    val verdict: DiscountVerdict,
    val reasons: List<String>,
    val currentPrice: Long,
    val referencePrice: Long?,
    val marketAverage: Double?,
)

object DiscountAnalyzer {

    const val MIN_HISTORY_POINTS = 5

    fun analyze(
        currentPrice: Long,
        referencePrice: Long?,
        history: List<PricePoint>,
        marketAverage: Double?,
        now: Long = System.currentTimeMillis(),
    ): DiscountAnalysis {
        val reasons = mutableListOf<String>()

        if (history.size < MIN_HISTORY_POINTS) {
            reasons.add("Insufficient history: ${history.size} points (need $MIN_HISTORY_POINTS)")
            return DiscountAnalysis(DiscountVerdict.INSUFFICIENT_HISTORY, reasons, currentPrice, referencePrice, marketAverage)
        }

        val stats = PriceStatsCalculator.calculate(history, now) ?: return DiscountAnalysis(
            DiscountVerdict.INSUFFICIENT_HISTORY, reasons, currentPrice, referencePrice, marketAverage
        )

        // Price anomaly: current price way below min
        if (currentPrice < stats.min * 0.5) {
            reasons.add("Current price far below historical min (${stats.min})")
            return DiscountAnalysis(DiscountVerdict.PRICE_ANOMALY, reasons, currentPrice, referencePrice, marketAverage)
        }

        // Above market
        if (marketAverage != null && currentPrice > marketAverage * 1.15) {
            reasons.add("Current price above market average (${"%.0f".format(marketAverage)})")
            return DiscountAnalysis(DiscountVerdict.ABOVE_MARKET, reasons, currentPrice, referencePrice, marketAverage)
        }

        // Suspicious: reference price higher than historical max (inflated RRP)
        if (referencePrice != null && referencePrice > stats.max * 1.2) {
            reasons.add("Reference price (${referencePrice}) exceeds historical max (${stats.max}) by >20%")
            return DiscountAnalysis(DiscountVerdict.SUSPICIOUS_DISCOUNT, reasons, currentPrice, referencePrice, marketAverage)
        }

        // Suspicious: price increased shortly before discount
        val recentMax = history.filter { it.observedAt >= now - 7 * 24 * 60 * 60 * 1000L }.maxOfOrNull { it.priceMinor } ?: currentPrice
        if (referencePrice != null && recentMax > stats.median * 1.3 && currentPrice < recentMax * 0.8) {
            reasons.add("Price spike before discount detected")
            return DiscountAnalysis(DiscountVerdict.SUSPICIOUS_DISCOUNT, reasons, currentPrice, referencePrice, marketAverage)
        }

        // Real discount: current price below median and reference price reasonable
        if (referencePrice != null && currentPrice < referencePrice && currentPrice <= stats.median) {
            reasons.add("Current price below median and reference price")
            return DiscountAnalysis(DiscountVerdict.REAL_DISCOUNT_SUPPORTED, reasons, currentPrice, referencePrice, marketAverage)
        }

        reasons.add("No significant discount detected")
        return DiscountAnalysis(DiscountVerdict.NORMAL_PRICE, reasons, currentPrice, referencePrice, marketAverage)
    }
}
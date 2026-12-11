package com.farshid78.priceintelligence.core.intelligence

import com.farshid78.priceintelligence.core.price.PricePoint

data class ForecastResult(
    val forecastMinor: Double,
    val confidence: Double, // 0-1
    val method: String,
    val errorMetric: Double?, // MAE on holdout
    val reasons: List<String>,
)

object PriceForecast {
    const val MIN_POINTS = 10

    fun forecast(points: List<PricePoint>, horizonDays: Int = 7): ForecastResult? {
        if (points.size < MIN_POINTS) return null
        val reasons = mutableListOf<String>()
        val sorted = points.sortedBy { it.observedAt }
        val prices = sorted.map { it.priceMinor.toDouble() }

        // Simple moving average (last 7 or all)
        val window = minOf(7, prices.size)
        val sma = prices.takeLast(window).average()

        // Holdout error: predict last point from previous
        val errors = mutableListOf<Double>()
        for (i in window until prices.size) {
            val pred = prices.subList(i - window, i).average()
            errors.add(kotlin.math.abs(pred - prices[i]))
        }
        val mae = if (errors.isNotEmpty()) errors.average() else null

        val confidence = when {
            points.size >= 30 -> 0.7
            points.size >= 20 -> 0.5
            else -> 0.3
        }
        reasons.add("SMA window=$window")
        reasons.add("n=${points.size}")
        if (mae != null) reasons.add("MAE=${"%.0f".format(mae)}")

        return ForecastResult(sma, confidence, "SMA", mae, reasons)
    }
}
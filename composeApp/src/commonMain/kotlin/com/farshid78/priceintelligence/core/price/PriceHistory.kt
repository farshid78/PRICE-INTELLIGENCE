package com.farshid78.priceintelligence.core.price

data class PricePoint(val priceMinor: Long, val observedAt: Long)

data class PriceStatistics(
    val count: Int,
    val min: Long,
    val max: Long,
    val average: Double,
    val median: Double,
    val stdDev: Double,
    val changePercent: Double,
    val trend: Trend,
)

enum class Trend { INCREASING, DECREASING, STABLE, UNKNOWN }

object PriceStatsCalculator {

    fun calculate(points: List<PricePoint>, now: Long = System.currentTimeMillis()): PriceStatistics? {
        if (points.isEmpty()) return null
        val prices = points.map { it.priceMinor }.sorted()
        val count = prices.size
        val min = prices.first()
        val max = prices.last()
        val avg = prices.average()
        val median = if (count % 2 == 0) (prices[count / 2 - 1] + prices[count / 2]) / 2.0 else prices[count / 2].toDouble()
        val variance = prices.map { (it - avg) * (it - avg) }.average()
        val stdDev = kotlin.math.sqrt(variance)
        val first = points.minByOrNull { it.observedAt }?.priceMinor ?: prices.first()
        val last = points.maxByOrNull { it.observedAt }?.priceMinor ?: prices.last()
        val changePercent = if (first != 0L) ((last - first).toDouble() / first) * 100.0 else 0.0
        val trend = when {
            changePercent > 2.0 -> Trend.INCREASING
            changePercent < -2.0 -> Trend.DECREASING
            else -> Trend.STABLE
        }
        return PriceStatistics(count, min, max, avg, median, stdDev, changePercent, trend)
    }

    fun filterByPeriod(points: List<PricePoint>, days: Int, now: Long = System.currentTimeMillis()): List<PricePoint> {
        val cutoff = now - days * 24L * 60 * 60 * 1000
        return points.filter { it.observedAt >= cutoff }
    }
}
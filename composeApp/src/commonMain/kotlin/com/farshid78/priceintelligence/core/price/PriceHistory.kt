package com.farshid78.priceintelligence.core.price

data class PricePoint(val priceMinor: Long, val observedAt: Long)

// Money statistics are stored as Long in Rial (no floating point).
// changePercent is in basis points (1 bp = 0.01%); 10000 bp = 100.00%.
data class PriceStatistics(
    val count: Int,
    val min: Long,
    val max: Long,
    val average: Long,
    val median: Long,
    val stdDev: Long,
    val changePercent: Long,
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
        val sum = prices.sum()
        val avg = sum / count
        val median = if (count % 2 == 0) (prices[count / 2 - 1] + prices[count / 2]) / 2 else prices[count / 2]
        val variance = prices.map { (it - avg) * (it - avg) }.sum() / count
        val stdDev = kotlin.math.sqrt(variance.toDouble()).toLong()
        val first = points.minByOrNull { it.observedAt }?.priceMinor ?: prices.first()
        val last = points.maxByOrNull { it.observedAt }?.priceMinor ?: prices.last()
        val changePercent = if (first != 0L) ((last - first) * 10000L) / first else 0L
        val trend = when {
            changePercent > 200L -> Trend.INCREASING
            changePercent < -200L -> Trend.DECREASING
            else -> Trend.STABLE
        }
        return PriceStatistics(count, min, max, avg, median, stdDev, changePercent, trend)
    }

    fun filterByPeriod(points: List<PricePoint>, days: Int, now: Long = System.currentTimeMillis()): List<PricePoint> {
        val cutoff = now - days * 24L * 60 * 60 * 1000
        return points.filter { it.observedAt >= cutoff }
    }
}
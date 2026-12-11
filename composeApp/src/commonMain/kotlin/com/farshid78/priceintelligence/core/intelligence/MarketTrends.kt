package com.farshid78.priceintelligence.core.intelligence

import com.farshid78.priceintelligence.core.price.PricePoint
import com.farshid78.priceintelligence.core.price.PriceStatsCalculator

data class TrendSummary(val label: String, val changePercent: Double, val trend: com.farshid78.priceintelligence.core.price.Trend)

object MarketTrends {
    fun analyze(label: String, points: List<PricePoint>): TrendSummary? {
        val stats = PriceStatsCalculator.calculate(points) ?: return null
        return TrendSummary(label, stats.changePercent / 100.0, stats.trend)
    }
}
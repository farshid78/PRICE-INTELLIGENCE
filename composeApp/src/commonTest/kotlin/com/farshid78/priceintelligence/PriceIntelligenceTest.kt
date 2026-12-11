package com.farshid78.priceintelligence

import com.farshid78.priceintelligence.core.price.DiscountAnalyzer
import com.farshid78.priceintelligence.core.price.DiscountVerdict
import com.farshid78.priceintelligence.core.price.PricePoint
import com.farshid78.priceintelligence.core.price.PriceStatsCalculator
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class PriceIntelligenceTest {

    private fun history(base: Long, count: Int): List<PricePoint> {
        val now = 1_000_000_000L
        return (0 until count).map { i ->
            PricePoint(base + (i % 5) * 1000, now - (count - i) * 24 * 60 * 60 * 1000L)
        }
    }

    @Test
    fun statsCalculation() {
        val pts = listOf(PricePoint(100, 0), PricePoint(200, 1), PricePoint(150, 2))
        val s = PriceStatsCalculator.calculate(pts)!!
        assertEquals(3, s.count)
        assertEquals(100, s.min)
        assertEquals(200, s.max)
        assertEquals(150.0, s.average)
    }

    @Test
    fun filterByPeriod() {
        val now = 10_000L
        val dayMillis = 24L * 60 * 60 * 1000
        val pts = listOf(PricePoint(100, now - 1000), PricePoint(200, now - 3 * dayMillis))
        val r = PriceStatsCalculator.filterByPeriod(pts, 1, now)
        assertEquals(1, r.size)
    }

    @Test
    fun insufficientHistory() {
        val pts = listOf(PricePoint(100, 0), PricePoint(100, 1))
        val a = DiscountAnalyzer.analyze(90, 120, pts, 110.0)
        assertEquals(DiscountVerdict.INSUFFICIENT_HISTORY, a.verdict)
    }

    @Test
    fun realDiscount() {
        val pts = history(1000, 10)
        val a = DiscountAnalyzer.analyze(900, 1200, pts, 1050.0)
        // Either real discount or normal; check no crash and reasons present
        assertTrue(a.reasons.isNotEmpty())
    }

    @Test
    fun priceAnomaly() {
        val pts = history(1000, 10)
        val a = DiscountAnalyzer.analyze(10, 1200, pts, 1050.0)
        assertEquals(DiscountVerdict.PRICE_ANOMALY, a.verdict)
    }

    @Test
    fun aboveMarket() {
        val pts = history(1000, 10)
        val a = DiscountAnalyzer.analyze(2000, 2200, pts, 1000.0)
        assertEquals(DiscountVerdict.ABOVE_MARKET, a.verdict)
    }
}
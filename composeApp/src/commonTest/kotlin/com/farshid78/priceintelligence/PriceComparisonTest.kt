package com.farshid78.priceintelligence

import com.farshid78.priceintelligence.core.matching.CandidateOffer
import com.farshid78.priceintelligence.core.matching.MatchLevel
import com.farshid78.priceintelligence.core.matching.PriceComparator
import com.farshid78.priceintelligence.core.matching.StockStatus
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class PriceComparisonTest {

    private fun offer(
        source: String,
        price: Long,
        shipping: Long? = null,
        stock: StockStatus = StockStatus.IN_STOCK,
        level: MatchLevel = MatchLevel.EXACT,
    ) = CandidateOffer(source = source, priceMinor = price, shippingMinor = shipping, stockStatus = stock, matchLevel = level)

    @Test
    fun cheapestExactSelected() {
        val r = PriceComparator.compare(listOf(
            offer("b", 1000), offer("a", 800), offer("c", 1200)
        ))
        assertEquals("a", r.cheapestExact?.source)
        assertEquals(800L, r.cheapestExact?.priceMinor)
    }

    @Test
    fun probableNeverCheapest() {
        val r = PriceComparator.compare(listOf(
            offer("p", 500, level = MatchLevel.PROBABLE),
            offer("e", 1000, level = MatchLevel.EXACT),
        ))
        assertEquals("e", r.cheapestExact?.source)
        assertTrue(r.probable.any { it.source == "p" })
    }

    @Test
    fun outOfStockRemoved() {
        val r = PriceComparator.compare(listOf(
            offer("oos", 100, stock = StockStatus.OUT_OF_STOCK),
            offer("is", 200),
        ))
        assertEquals(1, r.exactSorted.size)
        assertEquals("is", r.exactSorted[0].source)
    }

    @Test
    fun stockUnknownInUnknowns() {
        val r = PriceComparator.compare(listOf(
            offer("u", 100, stock = StockStatus.UNKNOWN),
        ))
        assertEquals(1, r.unknowns.size)
        assertEquals("u", r.unknowns[0].first.source)
        assertNull(r.cheapestExact)
    }

    @Test
    fun tieBreakStableBySource() {
        val r = PriceComparator.compare(listOf(
            offer("b", 1000), offer("a", 1000), offer("c", 1000)
        ))
        assertEquals(listOf("a", "b", "c"), r.exactSorted.map { it.source })
    }

    @Test
    fun shippingUnknownFlagged() {
        val r = PriceComparator.compare(listOf(offer("a", 1000, shipping = null)))
        assertTrue(r.exactSorted[0].shippingUnknown)
    }

    @Test
    fun shippingKnownAffectsSort() {
        // price 1000 + shipping 0 vs price 900 + shipping 200 => 1000 vs 1100
        val r = PriceComparator.compare(listOf(
            offer("a", 1000, shipping = 0L),
            offer("b", 900, shipping = 200L),
        ))
        assertEquals("a", r.cheapestExact?.source)
    }

    @Test
    fun emptyListCheapestNull() {
        val r = PriceComparator.compare(emptyList())
        assertNull(r.cheapestExact)
        assertTrue(r.exactSorted.isEmpty())
    }

    @Test
    fun priceDifferenceBasisPoints() {
        val r = PriceComparator.compare(listOf(
            offer("a", 10000), offer("b", 11000)
        ))
        val diff = r.differences[r.exactSorted.first { it.source == "b" }]!!
        assertEquals(1000L, diff.rial)
        assertEquals(1000L, diff.basisPoints) // 10.00%
    }

    @Test
    fun mismatchExcluded() {
        val r = PriceComparator.compare(listOf(
            offer("m", 100, level = MatchLevel.MISMATCH),
        ))
        assertTrue(r.exactSorted.isEmpty())
        assertTrue(r.probable.isEmpty())
    }
}
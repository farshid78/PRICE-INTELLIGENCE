package com.farshid78.priceintelligence

import com.farshid78.priceintelligence.core.PriceCalculator
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.test.assertNull

class PriceCalculatorTest {

    @Test
    fun lowestPriceReturnsMin() {
        assertEquals(5L, PriceCalculator.lowestPrice(listOf(10L, 5L, 7L)))
    }

    @Test
    fun lowestPriceEmptyReturnsNull() {
        assertNull(PriceCalculator.lowestPrice(emptyList()))
    }

    @Test
    fun lowestPriceZeroAndLarge() {
        assertEquals(0L, PriceCalculator.lowestPrice(listOf(0L, 5L)))
        assertEquals(1L, PriceCalculator.lowestPrice(listOf(1L, 10_000_000_000_000L)))
    }

    @Test
    fun sumPrices() {
        assertEquals(22L, PriceCalculator.sumPrices(listOf(10L, 5L, 7L)))
        assertEquals(0L, PriceCalculator.sumPrices(emptyList()))
    }

    @Test
    fun difference() {
        assertEquals(20L, PriceCalculator.difference(100L, 80L))
        assertEquals(-20L, PriceCalculator.difference(80L, 100L))
    }

    @Test
    fun discountPercentBasisPoints() {
        // 10000 -> 8000 = 20.00% = 2000 bp
        assertEquals(2000L, PriceCalculator.discountPercent(10000L, 8000L))
    }

    @Test
    fun percentDifferenceTenThousandNineThousand() {
        // 10000 and 9000 -> 10.00% = 1000 bp
        assertEquals(1000L, PriceCalculator.percentDifferenceBasisPoints(10000L, 9000L))
    }

    @Test
    fun isBetterOfferComparesPrices() {
        assertTrue(PriceCalculator.isBetterOffer(50L, 80L))
    }

    @Test
    fun tomanRialRoundTrip() {
        // 1 toman = 10 rial
        assertEquals(1000L, PriceCalculator.tomanToRial(100L))
        assertEquals(100L, PriceCalculator.rialToToman(1000L))
    }

    @Test
    fun rialToTomanFloors() {
        // 12345 rial -> 1234 toman (floor, remainder 5 rial)
        assertEquals(1234L, PriceCalculator.rialToToman(12345L))
        assertEquals(0L, PriceCalculator.rialToToman(5L))
    }

    @Test
    fun invalidInputPercent() {
        assertEquals(0L, PriceCalculator.percentDifferenceBasisPoints(0L, 100L))
        assertEquals(0L, PriceCalculator.percentDifferenceBasisPoints(-5L, 100L))
    }

    @Test
    fun largeValueTenTo13() {
        val big = 10_000_000_000_000L // 10^13 rial
        assertEquals(big, PriceCalculator.lowestPrice(listOf(big, big + 1)))
        assertEquals(0L, PriceCalculator.percentDifferenceBasisPoints(big, big))
    }
}
package com.farshid78.priceintelligence

import com.farshid78.priceintelligence.core.PriceCalculator
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class PriceCalculatorTest {
    @Test
    fun lowestPriceReturnsMin() {
        assertEquals(5.0, PriceCalculator.lowestPrice(listOf(10.0, 5.0, 7.5)))
    }

    @Test
    fun lowestPriceEmptyReturnsNull() {
        assertEquals(null, PriceCalculator.lowestPrice(emptyList()))
    }

    @Test
    fun discountPercentCalculatesCorrectly() {
        assertEquals(20.0, PriceCalculator.discountPercent(100.0, 80.0))
    }

    @Test
    fun isBetterOfferComparesPrices() {
        assertTrue(PriceCalculator.isBetterOffer(50.0, 80.0))
    }
}
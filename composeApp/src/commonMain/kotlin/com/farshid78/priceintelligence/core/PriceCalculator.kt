package com.farshid78.priceintelligence.core

object PriceCalculator {
    fun lowestPrice(prices: List<Double>): Double? = prices.minOrNull()

    fun discountPercent(original: Double, current: Double): Double {
        if (original <= 0.0) return 0.0
        return ((original - current) / original) * 100.0
    }

    fun isBetterOffer(priceA: Double, priceB: Double): Boolean = priceA < priceB
}
package com.farshid78.priceintelligence.core

// Money is always stored and computed as Long in Rial.
// 1 toman = 10 rial. Conversion to toman happens only for display.
object PriceCalculator {

    fun lowestPrice(prices: List<Long>): Long? = prices.minOrNull()

    fun sumPrices(prices: List<Long>): Long = prices.sum()

    fun difference(a: Long, b: Long): Long = a - b

    // Discount in basis points (1 bp = 0.01%). 10000 bp = 100.00%.
    fun discountPercent(original: Long, current: Long): Long {
        if (original <= 0L) return 0L
        return ((original - current) * 10000L) / original
    }

    // Percent difference in basis points (1 bp = 0.01%).
    fun percentDifferenceBasisPoints(original: Long, current: Long): Long {
        if (original <= 0L) return 0L
        return ((original - current) * 10000L) / original
    }

    fun isBetterOffer(priceA: Long, priceB: Long): Boolean = priceA < priceB

    // 1 toman = 10 rial.
    fun tomanToRial(toman: Long): Long = toman * 10L

    // Rial -> toman: floor division. A rial amount not divisible by 10
    // (e.g. 12345 rial) rounds DOWN to the whole toman (1234 toman),
    // because 1 toman = 10 rial and a remainder < 10 rial cannot form
    // a whole toman. Documented rounding: floor.
    fun rialToToman(rial: Long): Long = rial / 10L
}
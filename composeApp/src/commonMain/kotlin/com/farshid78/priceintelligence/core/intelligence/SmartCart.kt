package com.farshid78.priceintelligence.core.intelligence

import com.farshid78.priceintelligence.core.search.OfferSummary

data class CartItem(val productId: Long, val quantity: Int = 1)

data class CartPlan(val assignments: Map<Long, Long>, val totalMinor: Long, val shippingMinor: Long)

object SmartCart {
    /**
     * Assign each cart item to a store offer minimizing total (price + shipping).
     * assignments: productId -> storeId
     */
    fun plan(items: List<CartItem>, offersByProduct: Map<Long, List<OfferSummary>>): CartPlan? {
        if (items.isEmpty()) return null
        // Simple greedy: pick cheapest final price offer per product
        val assignments = mutableMapOf<Long, Long>()
        var total = 0L
        var shipping = 0L
        for (item in items) {
            val offers = offersByProduct[item.productId] ?: return null
            if (offers.isEmpty()) return null
            val best = offers.minByOrNull { it.finalPriceMinor } ?: return null
            assignments[item.productId] = best.storeId
            total += best.finalPriceMinor * item.quantity
            shipping += best.shippingMinor * item.quantity
        }
        return CartPlan(assignments, total, shipping)
    }
}
package com.farshid78.priceintelligence.core.monitoring

object AlertEvaluator {

    fun evaluate(
        item: WatchlistItem,
        previous: PriceSnapshot?,
        current: PriceSnapshot,
        historicalMin: Long?,
    ): List<AlertCondition> {
        if (!item.active) return emptyList()
        val fired = mutableListOf<AlertCondition>()

        // Target price
        item.targetPriceMinor?.let { target ->
            if (current.priceMinor <= target && (previous == null || previous.priceMinor > target)) {
                fired.add(AlertCondition.TARGET_PRICE)
            }
        }

        // Percent drop
        item.percentDrop?.let { pct ->
            if (previous != null && previous.priceMinor > 0) {
                val drop = (previous.priceMinor - current.priceMinor).toDouble() / previous.priceMinor * 100.0
                if (drop >= pct) fired.add(AlertCondition.PERCENT_DROP)
            }
        }

        // Lowest price
        if (AlertCondition.LOWEST_PRICE in item.conditions) {
            if (historicalMin != null && current.priceMinor <= historicalMin) {
                fired.add(AlertCondition.LOWEST_PRICE)
            }
        }

        // Back in stock
        if (AlertCondition.BACK_IN_STOCK in item.conditions) {
            if (current.inStock && (previous == null || !previous.inStock)) {
                fired.add(AlertCondition.BACK_IN_STOCK)
            }
        }

        // Out of stock
        if (AlertCondition.OUT_OF_STOCK in item.conditions) {
            if (!current.inStock && (previous == null || previous.inStock)) {
                fired.add(AlertCondition.OUT_OF_STOCK)
            }
        }

        // Cheaper seller
        if (AlertCondition.CHEAPER_SELLER in item.conditions) {
            if (previous != null && current.sellerName != null && previous.sellerName != null &&
                current.sellerName != previous.sellerName && current.priceMinor < previous.priceMinor) {
                fired.add(AlertCondition.CHEAPER_SELLER)
            }
        }

        // New discount
        if (AlertCondition.NEW_DISCOUNT in item.conditions) {
            if (current.discountVerdict == com.farshid78.priceintelligence.core.price.DiscountVerdict.REAL_DISCOUNT_SUPPORTED) {
                fired.add(AlertCondition.NEW_DISCOUNT)
            }
        }

        return fired.distinct()
    }
}
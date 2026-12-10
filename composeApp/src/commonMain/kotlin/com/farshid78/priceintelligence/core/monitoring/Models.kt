package com.farshid78.priceintelligence.core.monitoring

import com.farshid78.priceintelligence.core.price.DiscountVerdict

enum class AlertCondition {
    TARGET_PRICE,
    PERCENT_DROP,
    LOWEST_PRICE,
    BACK_IN_STOCK,
    OUT_OF_STOCK,
    CHEAPER_SELLER,
    NEW_DISCOUNT,
}

data class WatchlistItem(
    val id: Long,
    val productId: Long,
    val targetPriceMinor: Long? = null,
    val percentDrop: Double? = null,
    val conditions: Set<AlertCondition>,
    val active: Boolean = true,
)

data class PriceSnapshot(
    val priceMinor: Long,
    val inStock: Boolean,
    val sellerName: String?,
    val discountVerdict: DiscountVerdict? = null,
    val observedAt: Long,
)

data class AlertEvent(
    val id: Long,
    val watchlistItemId: Long,
    val productId: Long,
    val condition: AlertCondition,
    val message: String,
    val triggeredAt: Long,
    var read: Boolean = false,
    var dismissed: Boolean = false,
)
package com.farshid78.priceintelligence.core.domain

data class Brand(val id: Long, val name: String, val createdAt: Long)

data class Category(val id: Long, val name: String, val parentId: Long?)

data class Store(val id: Long, val name: String, val baseUrl: String, val isActive: Boolean, val createdAt: Long)

data class Seller(val id: Long, val storeId: Long, val name: String, val rating: Double?)

data class Product(
    val id: Long,
    val brandId: Long?,
    val categoryId: Long?,
    val canonicalName: String,
    val description: String?,
    val createdAt: Long,
    val updatedAt: Long,
)

data class ProductVariant(val id: Long, val productId: Long, val variantName: String, val color: String?, val size: String?)

data class ProductIdentifier(val id: Long, val productId: Long, val type: String, val value: String)

data class Listing(
    val id: Long,
    val productId: Long,
    val storeId: Long,
    val sellerId: Long?,
    val url: String,
    val sku: String?,
    val isActive: Boolean,
    val createdAt: Long,
    val updatedAt: Long,
)

data class Offer(val id: Long, val listingId: Long, val priceMinor: Long, val currency: String, val stockStatus: String, val observedAt: Long)

data class PriceObservation(val id: Long, val listingId: Long, val priceMinor: Long, val currency: String, val observedAt: Long)

data class StockObservation(val id: Long, val listingId: Long, val inStock: Boolean, val quantity: Int?, val observedAt: Long)

data class ScanJob(
    val id: Long,
    val status: String,
    val startedAt: Long?,
    val finishedAt: Long?,
    val attemptCount: Int,
    val errorReason: String?,
    val processedCount: Int,
    val changedCount: Int,
    val createdAt: Long,
)

data class ScanLog(val id: Long, val scanJobId: Long, val listingId: Long?, val level: String, val message: String, val createdAt: Long)

data class Watchlist(val id: Long, val productId: Long, val createdAt: Long)

data class AlertRule(val id: Long, val productId: Long, val ruleType: String, val threshold: Long?, val isActive: Boolean, val createdAt: Long)

data class AlertEvent(val id: Long, val alertRuleId: Long, val message: String, val triggeredAt: Long, val isRead: Boolean)
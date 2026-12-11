package com.farshid78.priceintelligence.core.mapper

import com.farshid78.priceintelligence.core.domain.*
import com.farshid78.priceintelligence.db.*

fun Brand.toDomain() = Brand(id, name, createdAt)
fun Category.toDomain() = Category(id, name, parentId)
fun Store.toDomain() = Store(id, name, baseUrl, isActive == 1L, createdAt)
fun Seller.toDomain() = Seller(id, storeId, name, rating)
fun Product.toDomain() = Product(id, brandId, categoryId, canonicalName, description, createdAt, updatedAt)
fun ProductVariant.toDomain() = ProductVariant(id, productId, variantName, color, size)
fun ProductIdentifier.toDomain() = ProductIdentifier(id, productId, type, value)
fun Listing.toDomain() = Listing(id, productId, storeId, sellerId, url, sku, isActive == 1L, createdAt, updatedAt)
fun Offer.toDomain() = Offer(id, listingId, price, currency, stockStatus, observedAt)
fun PriceObservation.toDomain() = PriceObservation(id, listingId, price, currency, observedAt)
fun StockObservation.toDomain() = StockObservation(id, listingId, inStock == 1L, quantity?.toInt(), observedAt)
fun ScanJob.toDomain() = ScanJob(id, status, startedAt, finishedAt, attemptCount.toInt(), errorReason, processedCount.toInt(), changedCount.toInt(), createdAt)
fun ScanLog.toDomain() = ScanLog(id, scanJobId, listingId, level, message, createdAt)
fun Watchlist.toDomain() = Watchlist(id, productId, createdAt)
fun AlertRule.toDomain() = AlertRule(id, productId, ruleType, threshold, isActive == 1L, createdAt)
fun AlertEvent.toDomain() = AlertEvent(id, alertRuleId, message, triggeredAt, isRead == 1L)
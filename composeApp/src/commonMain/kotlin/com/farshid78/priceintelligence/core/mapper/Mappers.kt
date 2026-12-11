package com.farshid78.priceintelligence.core.mapper

import com.farshid78.priceintelligence.core.domain.AlertEvent
import com.farshid78.priceintelligence.core.domain.AlertRule
import com.farshid78.priceintelligence.core.domain.Brand
import com.farshid78.priceintelligence.core.domain.Category
import com.farshid78.priceintelligence.core.domain.Listing
import com.farshid78.priceintelligence.core.domain.Offer
import com.farshid78.priceintelligence.core.domain.PriceObservation
import com.farshid78.priceintelligence.core.domain.Product
import com.farshid78.priceintelligence.core.domain.ProductIdentifier
import com.farshid78.priceintelligence.core.domain.ProductVariant
import com.farshid78.priceintelligence.core.domain.ScanJob
import com.farshid78.priceintelligence.core.domain.ScanLog
import com.farshid78.priceintelligence.core.domain.Seller
import com.farshid78.priceintelligence.core.domain.StockObservation
import com.farshid78.priceintelligence.core.domain.Store
import com.farshid78.priceintelligence.core.domain.Watchlist
import com.farshid78.priceintelligence.db.AlertEvent as AlertEventRow
import com.farshid78.priceintelligence.db.AlertRule as AlertRuleRow
import com.farshid78.priceintelligence.db.Brand as BrandRow
import com.farshid78.priceintelligence.db.Category as CategoryRow
import com.farshid78.priceintelligence.db.Listing as ListingRow
import com.farshid78.priceintelligence.db.Offer as OfferRow
import com.farshid78.priceintelligence.db.PriceObservation as PriceObservationRow
import com.farshid78.priceintelligence.db.Product as ProductRow
import com.farshid78.priceintelligence.db.ProductIdentifier as ProductIdentifierRow
import com.farshid78.priceintelligence.db.ProductVariant as ProductVariantRow
import com.farshid78.priceintelligence.db.ScanJob as ScanJobRow
import com.farshid78.priceintelligence.db.ScanLog as ScanLogRow
import com.farshid78.priceintelligence.db.Seller as SellerRow
import com.farshid78.priceintelligence.db.StockObservation as StockObservationRow
import com.farshid78.priceintelligence.db.Store as StoreRow
import com.farshid78.priceintelligence.db.Watchlist as WatchlistRow

fun BrandRow.toDomain() = Brand(id = id, name = name, createdAt = createdAt)

fun CategoryRow.toDomain() = Category(id = id, name = name, parentId = parentId)

fun StoreRow.toDomain() = Store(
    id = id,
    name = name,
    baseUrl = baseUrl,
    isActive = isActive == 1L,
    createdAt = createdAt,
)

fun SellerRow.toDomain() = Seller(id = id, storeId = storeId, name = name, rating = rating)

fun ProductRow.toDomain() = Product(
    id = id,
    brandId = brandId,
    categoryId = categoryId,
    canonicalName = canonicalName,
    description = description,
    createdAt = createdAt,
    updatedAt = updatedAt,
)

fun ProductVariantRow.toDomain() = ProductVariant(
    id = id,
    productId = productId,
    variantName = variantName,
    color = color,
    size = size,
)

fun ProductIdentifierRow.toDomain() = ProductIdentifier(
    id = id,
    productId = productId,
    type = type,
    value = identifierValue,
)

fun ListingRow.toDomain() = Listing(
    id = id,
    productId = productId,
    storeId = storeId,
    sellerId = sellerId,
    url = url,
    sku = sku,
    isActive = isActive == 1L,
    createdAt = createdAt,
    updatedAt = updatedAt,
)

fun OfferRow.toDomain() = Offer(
    id = id,
    listingId = listingId,
    priceMinor = price,
    currency = currency,
    stockStatus = stockStatus,
    observedAt = observedAt,
)

fun PriceObservationRow.toDomain() = PriceObservation(
    id = id,
    listingId = listingId,
    priceMinor = price,
    currency = currency,
    observedAt = observedAt,
)

fun StockObservationRow.toDomain() = StockObservation(
    id = id,
    listingId = listingId,
    inStock = inStock == 1L,
    quantity = quantity?.toInt(),
    observedAt = observedAt,
)

fun ScanJobRow.toDomain() = ScanJob(
    id = id,
    status = status,
    startedAt = startedAt,
    finishedAt = finishedAt,
    attemptCount = attemptCount.toInt(),
    errorReason = errorReason,
    processedCount = processedCount.toInt(),
    changedCount = changedCount.toInt(),
    createdAt = createdAt,
)

fun ScanLogRow.toDomain() = ScanLog(
    id = id,
    scanJobId = scanJobId,
    listingId = listingId,
    level = level,
    message = message,
    createdAt = createdAt,
)

fun WatchlistRow.toDomain() = Watchlist(id = id, productId = productId, createdAt = createdAt)

fun AlertRuleRow.toDomain() = AlertRule(
    id = id,
    productId = productId,
    ruleType = ruleType,
    threshold = threshold,
    isActive = isActive == 1L,
    createdAt = createdAt,
)

fun AlertEventRow.toDomain() = AlertEvent(
    id = id,
    alertRuleId = alertRuleId,
    message = message,
    triggeredAt = triggeredAt,
    isRead = isRead == 1L,
)

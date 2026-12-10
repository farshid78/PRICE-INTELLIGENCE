package com.farshid78.priceintelligence.core.search

import com.farshid78.priceintelligence.core.domain.Product
import com.farshid78.priceintelligence.core.matching.TextSimilarity
import com.farshid78.priceintelligence.core.normalization.Normalizer

object SearchEngine {

    fun search(products: List<Product>, query: SearchQuery): List<Product> {
        var result = products

        // Text filter
        if (query.text.isNotBlank()) {
            val q = Normalizer.unifyPersianLatin(query.text).lowercase()
            result = result.filter { p ->
                val name = Normalizer.unifyPersianLatin(p.canonicalName).lowercase()
                name.contains(q) || TextSimilarity.jaccard(q, name) >= 0.3
            }
        }

        // Category filter
        query.categoryId?.let { cid -> result = result.filter { it.categoryId == cid } }

        // Brand filter
        query.brand?.let { b -> result = result.filter { it.brandId?.toString() == b || it.canonicalName.contains(b, ignoreCase = true) } }

        // Spec filters
        if (query.specs.isNotEmpty()) {
            // specs stored in product description for now; match by name contains
            result = result.filter { p ->
                query.specs.all { (k, v) -> p.canonicalName.contains(v, ignoreCase = true) || (p.description?.contains(v, ignoreCase = true) == true) }
            }
        }

        return result
    }

    fun filterOffers(offers: List<OfferSummary>, query: SearchQuery): List<OfferSummary> {
        var result = offers
        if (query.minPrice != null) result = result.filter { it.finalPriceMinor >= query.minPrice }
        if (query.maxPrice != null) result = result.filter { it.finalPriceMinor <= query.maxPrice }
        if (query.inStockOnly) result = result.filter { it.inStock }
        if (query.storeIds.isNotEmpty()) result = result.filter { it.storeId in query.storeIds }
        return result
    }
}
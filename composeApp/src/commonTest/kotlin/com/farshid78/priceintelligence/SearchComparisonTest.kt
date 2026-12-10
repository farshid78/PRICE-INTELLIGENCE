package com.farshid78.priceintelligence

import com.farshid78.priceintelligence.core.domain.Product
import com.farshid78.priceintelligence.core.search.ComparisonEngine
import com.farshid78.priceintelligence.core.search.Freshness
import com.farshid78.priceintelligence.core.search.FreshnessLabeler
import com.farshid78.priceintelligence.core.search.OfferSummary
import com.farshid78.priceintelligence.core.search.SearchEngine
import com.farshid78.priceintelligence.core.search.SearchQuery
import com.farshid78.priceintelligence.core.search.SortMode
import com.farshid78.priceintelligence.core.search.UrlValidator
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SearchComparisonTest {

    @Test
    fun offerFinalPriceCalculation() {
        val o = OfferSummary(1, "Store", null, 1000, shippingMinor = 50, feesMinor = 10, discountMinor = 100, inStock = true, warranty = null, observedAt = 0)
        assertEquals(960, o.finalPriceMinor)
    }

    @Test
    fun searchFiltersByText() {
        val products = listOf(
            Product(1, null, null, "Nokia 105", null, 0, 0),
            Product(2, null, null, "Samsung A14", null, 0, 0),
        )
        val r = SearchEngine.search(products, SearchQuery(text = "Nokia"))
        assertEquals(1, r.size)
    }

    @Test
    fun filterOffersByStock() {
        val offers = listOf(
            OfferSummary(1, "S1", null, 100, inStock = true, warranty = null, observedAt = 0),
            OfferSummary(2, "S2", null, 90, inStock = false, warranty = null, observedAt = 0),
        )
        val r = SearchEngine.filterOffers(offers, SearchQuery(inStockOnly = true))
        assertEquals(1, r.size)
    }

    @Test
    fun sortLowestPrice() {
        val offers = listOf(
            OfferSummary(1, "S1", null, 100, inStock = true, warranty = null, observedAt = 0),
            OfferSummary(2, "S2", null, 90, inStock = true, warranty = null, observedAt = 0),
        )
        val sorted = ComparisonEngine.sort(offers, SortMode.LOWEST_PRICE)
        assertEquals(90, sorted[0].finalPriceMinor)
    }

    @Test
    fun bestOffer() {
        val offers = listOf(
            OfferSummary(1, "S1", null, 100, inStock = true, warranty = null, observedAt = 0),
            OfferSummary(2, "S2", null, 90, inStock = true, warranty = null, observedAt = 0),
        )
        assertEquals(90, ComparisonEngine.bestOffer(offers)?.finalPriceMinor)
    }

    @Test
    fun freshnessLabel() {
        val now = 1000000L
        assertEquals(Freshness.FRESH, FreshnessLabeler.label(now - 1000, now))
        assertEquals(Freshness.OLD, FreshnessLabeler.label(now - 100000000, now))
    }

    @Test
    fun urlValidatorRejectsSearchUrl() {
        assertTrue(!UrlValidator.isProductUrl("https://example.com/search?q=phone"))
        assertTrue(UrlValidator.isProductUrl("https://example.com/product/123"))
    }
}
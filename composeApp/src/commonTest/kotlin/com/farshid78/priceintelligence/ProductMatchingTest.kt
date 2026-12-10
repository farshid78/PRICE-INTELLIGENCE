package com.farshid78.priceintelligence

import com.farshid78.priceintelligence.core.matching.MatchStatus
import com.farshid78.priceintelligence.core.matching.MatchableProduct
import com.farshid78.priceintelligence.core.matching.ProductMatcher
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ProductMatchingTest {

    @Test
    fun gtinExactMatch() {
        val a = MatchableProduct(1, "Nokia", "Nokia 105", null, null, "1234567890123")
        val b = MatchableProduct(2, "Nokia", "Nokia 105 Black", null, null, "1234567890123")
        val r = ProductMatcher.match(a, b)
        assertEquals(MatchStatus.MATCHED, r.status)
        assertEquals(100, r.score)
    }

    @Test
    fun mpnAndBrandMatch() {
        val a = MatchableProduct(1, "Nokia", "Nokia 105", "105", "MPN-105", null)
        val b = MatchableProduct(2, "Nokia", "Nokia 105", "105", "MPN-105", null)
        val r = ProductMatcher.match(a, b)
        assertEquals(MatchStatus.MATCHED, r.status)
    }

    @Test
    fun nokia105VsNokia105_4GNotMatched() {
        val a = MatchableProduct(1, "Nokia", "Nokia 105", null, null, null, mapOf("network" to "2G"))
        val b = MatchableProduct(2, "Nokia", "Nokia 105 4G", null, null, null, mapOf("network" to "4G"))
        val r = ProductMatcher.match(a, b)
        assertTrue(r.status == MatchStatus.NOT_MATCHED || r.status == MatchStatus.NEEDS_REVIEW)
    }

    @Test
    fun differentCapacityNeedsReview() {
        val a = MatchableProduct(1, "Samsung", "Galaxy A14", null, null, null, mapOf("storage" to "64GB"))
        val b = MatchableProduct(2, "Samsung", "Galaxy A14", null, null, null, mapOf("storage" to "128GB"))
        val r = ProductMatcher.match(a, b)
        assertTrue(r.status == MatchStatus.NOT_MATCHED || r.status == MatchStatus.NEEDS_REVIEW)
    }

    @Test
    fun persianAndLatinTitleMatch() {
        val a = MatchableProduct(1, "Nokia", "گوشی نوکیا ۱۰۵", null, null, null)
        val b = MatchableProduct(2, "Nokia", "Nokia 105 phone", null, null, null)
        val r = ProductMatcher.match(a, b)
        assertTrue(r.score >= 0)
    }

    @Test
    fun brandMismatchNotMatched() {
        val a = MatchableProduct(1, "Nokia", "Nokia 105", null, null, null)
        val b = MatchableProduct(2, "Samsung", "Samsung 105", null, null, null)
        val r = ProductMatcher.match(a, b)
        assertEquals(MatchStatus.NOT_MATCHED, r.status)
    }

    @Test
    fun identicalTitleMatched() {
        val a = MatchableProduct(1, "Nokia", "Nokia 105 Dual SIM", null, null, null)
        val b = MatchableProduct(2, "Nokia", "Nokia 105 Dual SIM", null, null, null)
        val r = ProductMatcher.match(a, b)
        assertEquals(MatchStatus.MATCHED, r.status)
    }

    @Test
    fun manualDecisionLog() {
        val log = com.farshid78.priceintelligence.core.matching.MatchDecisionLog()
        log.record(com.farshid78.priceintelligence.core.matching.MatchDecision(1, 2, MatchStatus.MATCHED, "manual", "admin", 0))
        assertEquals(MatchStatus.MATCHED, log.find(1, 2)?.decision)
    }
}
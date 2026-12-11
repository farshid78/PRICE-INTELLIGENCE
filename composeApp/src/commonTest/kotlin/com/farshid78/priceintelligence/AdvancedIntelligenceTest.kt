package com.farshid78.priceintelligence

import com.farshid78.priceintelligence.core.intelligence.DealRadar
import com.farshid78.priceintelligence.core.intelligence.DealType
import com.farshid78.priceintelligence.core.intelligence.MarketTrends
import com.farshid78.priceintelligence.core.intelligence.PriceForecast
import com.farshid78.priceintelligence.core.intelligence.SellerEvidence
import com.farshid78.priceintelligence.core.intelligence.SellerIntelligence
import com.farshid78.priceintelligence.core.intelligence.SimilarProducts
import com.farshid78.priceintelligence.core.intelligence.SmartCart
import com.farshid78.priceintelligence.core.intelligence.SmartSearchParser
import com.farshid78.priceintelligence.core.matching.MatchableProduct
import com.farshid78.priceintelligence.core.price.PricePoint
import com.farshid78.priceintelligence.core.search.OfferSummary
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class AdvancedIntelligenceTest {

    @Test
    fun dealRadarPriceDrop() {
        val deals = DealRadar.scan(1, 90, 100, emptyList(), null, false, true)
        assertTrue(deals.any { it.type == DealType.PRICE_DROP })
    }

    @Test
    fun dealRadarRestock() {
        val deals = DealRadar.scan(1, 100, 100, emptyList(), null, true, true)
        assertTrue(deals.any { it.type == DealType.RESTOCK })
    }

    @Test
    fun similarProductsFinds() {
        val target = MatchableProduct(1, "Nokia", "Nokia 105", null, null, null, mapOf("color" to "black"))
        val cands = listOf(MatchableProduct(2, "Nokia", "Nokia 105 Dual", null, null, null, mapOf("color" to "black")))
        val r = SimilarProducts.find(target, cands)
        assertEquals(1, r.size)
        assertTrue(r[0].score > 0)
    }

    @Test
    fun smartSearchParsesPrice() {
        val p = SmartSearchParser.parse("گوشی ساده زیر دو میلیون تومان")
        assertEquals(20_000_000L, p.maxPriceMinor)
    }

    @Test
    fun sellerScore() {
        val s = SellerIntelligence.score(SellerEvidence(4.5, 100, 99.5, 95.0, 99.0, true, false))
        assertTrue(s.score > 50)
    }

    @Test
    fun smartCartPlans() {
        val offers = listOf(OfferSummary(1, "S1", null, 100, inStock = true, warranty = null, observedAt = 0))
        val plan = SmartCart.plan(listOf(com.farshid78.priceintelligence.core.intelligence.CartItem(1)), mapOf(1L to offers))
        assertNotNull(plan)
        assertEquals(100, plan?.totalMinor)
    }

    @Test
    fun marketTrends() {
        val pts = listOf(PricePoint(100, 0), PricePoint(110, 1), PricePoint(120, 2))
        val t = MarketTrends.analyze("cat", pts)
        assertNotNull(t)
    }

    @Test
    fun priceForecastInsufficient() {
        val pts = (0 until 5).map { PricePoint(100, it.toLong()) }
        assertEquals(null, PriceForecast.forecast(pts))
    }

    @Test
    fun priceForecastSufficient() {
        val pts = (0 until 15).map { PricePoint((100 + it).toLong(), it.toLong()) }
        val f = PriceForecast.forecast(pts)
        assertNotNull(f)
        assertTrue(f!!.confidence > 0)
    }
}
package com.farshid78.priceintelligence.core.intelligence

data class SellerEvidence(
    val rating: Double?,          // 0-5
    val totalRatings: Int?,
    val commitmentPercent: Double?,
    val onTimeShippingPercent: Double?,
    val noReturnPercent: Double?,
    val isTrusted: Boolean?,
    val isOfficial: Boolean?,
)

data class SellerScore(val score: Int, val reasons: List<String>)

object SellerIntelligence {
    fun score(evidence: SellerEvidence): SellerScore {
        val reasons = mutableListOf<String>()
        var score = 50

        evidence.rating?.let {
            val r = (it / 5.0 * 30).toInt()
            score += r - 15
            reasons.add("rating ${it}")
        }
        evidence.commitmentPercent?.let {
            if (it >= 99.0) { score += 10; reasons.add("high commitment") }
            else if (it < 95.0) { score -= 10; reasons.add("low commitment") }
        }
        evidence.onTimeShippingPercent?.let {
            if (it >= 90.0) { score += 10; reasons.add("on-time shipping") }
            else if (it < 80.0) { score -= 10; reasons.add("late shipping") }
        }
        if (evidence.isTrusted == true) { score += 5; reasons.add("trusted") }
        if (evidence.isOfficial == true) { score += 5; reasons.add("official") }

        return SellerScore(score.coerceIn(0, 100), reasons)
    }
}
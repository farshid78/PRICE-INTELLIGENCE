package com.farshid78.priceintelligence.core.intelligence

import com.farshid78.priceintelligence.core.matching.MatchableProduct
import com.farshid78.priceintelligence.core.matching.TextSimilarity

data class SimilarityScore(val productId: Long, val score: Double, val reasons: List<String>)

object SimilarProducts {
    fun find(target: MatchableProduct, candidates: List<MatchableProduct>, topN: Int = 5): List<SimilarityScore> {
        return candidates
            .filter { it.id != target.id }
            .map { c ->
                val reasons = mutableListOf<String>()
                var score = 0.0
                // Brand match
                if (target.brand?.equals(c.brand, ignoreCase = true) == true) {
                    score += 0.25; reasons.add("same brand")
                }
                // Spec overlap
                val targetSpecs = target.specs
                val candSpecs = c.specs
                val commonKeys = targetSpecs.keys.intersect(candSpecs.keys)
                var specMatch = 0
                for (k in commonKeys) {
                    if (targetSpecs[k] == candSpecs[k]) specMatch++
                }
                if (commonKeys.isNotEmpty()) {
                    val specScore = specMatch.toDouble() / commonKeys.size
                    score += 0.4 * specScore
                    reasons.add("specs ${"%.0f".format(specScore * 100)}%")
                }
                // Title similarity
                val titleSim = TextSimilarity.jaccard(target.title, c.title)
                score += 0.35 * titleSim
                reasons.add("title ${"%.0f".format(titleSim * 100)}%")
                SimilarityScore(c.id, score, reasons)
            }
            .sortedByDescending { it.score }
            .take(topN)
    }
}
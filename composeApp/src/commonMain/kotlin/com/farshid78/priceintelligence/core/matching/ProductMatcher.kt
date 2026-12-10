package com.farshid78.priceintelligence.core.matching

import com.farshid78.priceintelligence.core.normalization.Normalizer

object ProductMatcher {

    private val effectiveSpecKeys = setOf("color", "capacity", "ram", "storage", "network", "version", "size")

    fun match(a: MatchableProduct, b: MatchableProduct): MatchResult {
        val reasons = mutableListOf<String>()

        // Stage 1: GTIN exact
        if (!a.gtin.isNullOrBlank() && a.gtin == b.gtin) {
            reasons.add("GTIN exact match: ${a.gtin}")
            return MatchResult(MatchStatus.MATCHED, 100, reasons)
        }

        // Stage 2: MPN + brand
        if (!a.mpn.isNullOrBlank() && a.mpn == b.mpn &&
            !a.brand.isNullOrBlank() && normalizeBrand(a.brand) == normalizeBrand(b.brand ?: "")
        ) {
            reasons.add("MPN + brand match: ${a.mpn}")
            return MatchResult(MatchStatus.MATCHED, 95, reasons)
        }

        // Stage 3: brand check
        val brandA = normalizeBrand(a.brand ?: "")
        val brandB = normalizeBrand(b.brand ?: "")
        if (brandA.isNotBlank() && brandA != brandB) {
            reasons.add("Brand mismatch: ${a.brand} vs ${b.brand}")
            return MatchResult(MatchStatus.NOT_MATCHED, 0, reasons)
        }
        if (brandA.isNotBlank()) reasons.add("Brand match: ${a.brand}")

        // Stage 4: effective specs comparison
        val specConflicts = mutableListOf<String>()
        for (key in effectiveSpecKeys) {
            val va = a.specs[key]?.trim()?.lowercase()
            val vb = b.specs[key]?.trim()?.lowercase()
            if (va != null && vb != null && va != vb) {
                specConflicts.add("$key: $va vs $vb")
            }
        }
        if (specConflicts.isNotEmpty()) {
            reasons.add("Spec conflicts: ${specConflicts.joinToString(", ")}")
            // Model/version differences are hard blockers
            if (specConflicts.any { it.startsWith("network") || it.startsWith("version") }) {
                return MatchResult(MatchStatus.NOT_MATCHED, 10, reasons)
            }
            return MatchResult(MatchStatus.NEEDS_REVIEW, 30, reasons)
        }

        // Stage 5: title similarity
        val sim = TextSimilarity.jaccard(
            Normalizer.unifyPersianLatin(a.title),
            Normalizer.unifyPersianLatin(b.title),
        )
        val score = (sim * 100).toInt().coerceIn(0, 99)
        reasons.add("Title similarity: ${"%.2f".format(sim)}")

        return when {
            sim >= 0.85 -> MatchResult(MatchStatus.MATCHED, score, reasons)
            sim >= 0.60 -> MatchResult(MatchStatus.POSSIBLE_MATCH, score, reasons)
            else -> MatchResult(MatchStatus.NOT_MATCHED, score, reasons)
        }
    }

    private fun normalizeBrand(name: String): String =
        Normalizer.normalizeBrand(name)
}
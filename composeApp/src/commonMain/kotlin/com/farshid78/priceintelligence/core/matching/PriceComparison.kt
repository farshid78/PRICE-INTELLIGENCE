package com.farshid78.priceintelligence.core.matching

// Match level for a candidate relative to the user query.
enum class MatchLevel {
    EXACT,
    PROBABLE,
    MISMATCH,
}

// Alias for S5 (Exact/Probable/Mismatch).
typealias MatchTier = MatchLevel
typealias MatchType = MatchLevel

enum class StockStatus {
    IN_STOCK,
    OUT_OF_STOCK,
    UNKNOWN,
}

// Alias
typealias Availability = StockStatus

data class CandidateOffer(
    val id: String? = null,
    val title: String = "",
    val source: String = "",
    val matchLevel: MatchLevel = MatchLevel.MISMATCH,
    val priceMinor: Long = 0L,
    val shippingMinor: Long? = null,
    val stockStatus: StockStatus = StockStatus.UNKNOWN,
    val shippingUnknown: Boolean = (shippingMinor == null),
)

data class PriceDifference(
    val rial: Long,
    val basisPoints: Long,
)

data class ComparisonResult(
    val exactSorted: List<CandidateOffer>,
    val probable: List<CandidateOffer>,
    val cheapestExact: CandidateOffer?,
    val unknowns: List<Pair<CandidateOffer, String>>,
    val differences: Map<CandidateOffer, PriceDifference> = emptyMap(),
)

object PriceComparator {

    fun compare(matches: List<CandidateOffer>): ComparisonResult {
        val exactInStock = mutableListOf<CandidateOffer>()
        val probable = mutableListOf<CandidateOffer>()
        val unknowns = mutableListOf<Pair<CandidateOffer, String>>()

        for (c in matches) {
            val offer = c.copy(shippingUnknown = (c.shippingMinor == null))
            when (c.matchLevel) {
                MatchLevel.EXACT -> {
                    when (c.stockStatus) {
                        StockStatus.IN_STOCK -> exactInStock.add(offer)
                        StockStatus.OUT_OF_STOCK -> { /* removed */ }
                        StockStatus.UNKNOWN -> unknowns.add(offer to "stock_unknown")
                    }
                }
                MatchLevel.PROBABLE -> probable.add(offer)
                MatchLevel.MISMATCH -> { /* excluded */ }
            }
        }

        // sort by final price (price + shipping when known), then source name for stable tie-break
        fun finalPrice(c: CandidateOffer): Long =
            c.priceMinor + (c.shippingMinor ?: 0L)

        val exactSorted = exactInStock.sortedWith(
            compareBy<CandidateOffer> { finalPrice(it) }
                .thenBy { it.source }
                .thenBy { it.title }
        )

        val probableSorted = probable.sortedWith(
            compareBy<CandidateOffer> { finalPrice(it) }
                .thenBy { it.source }
                .thenBy { it.title }
        )

        val cheapest = exactSorted.firstOrNull()

        // differences: each exact vs cheapest
        val diffs = linkedMapOf<CandidateOffer, PriceDifference>()
        if (cheapest != null) {
            for (c in exactSorted) {
                val rial = finalPrice(c) - finalPrice(cheapest)
                val bp = if (finalPrice(cheapest) > 0L) {
                    (rial * 10000L) / finalPrice(cheapest)
                } else 0L
                diffs[c] = PriceDifference(rial, bp)
            }
        }

        return ComparisonResult(
            exactSorted = exactSorted,
            probable = probableSorted,
            cheapestExact = cheapest,
            unknowns = unknowns,
            differences = diffs,
        )
    }
}

// Aliases for the comparator object.
object OfferComparator {
    fun compare(matches: List<CandidateOffer>): ComparisonResult = PriceComparator.compare(matches)
}

object CompareEngine {
    fun compare(matches: List<CandidateOffer>): ComparisonResult = PriceComparator.compare(matches)
}

// Alias matching the search package name (different package, safe).
// (No conflict because this is core.matching package.)
object ComparisonEngineMatch {
    fun compare(matches: List<CandidateOffer>): ComparisonResult = PriceComparator.compare(matches)
}
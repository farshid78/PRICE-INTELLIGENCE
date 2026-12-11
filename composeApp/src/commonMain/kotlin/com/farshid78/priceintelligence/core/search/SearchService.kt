package com.farshid78.priceintelligence.core.search

import com.farshid78.priceintelligence.core.connectors.StoreConnector
import com.farshid78.priceintelligence.core.matching.CandidateOffer
import com.farshid78.priceintelligence.core.matching.ComparisonResult
import com.farshid78.priceintelligence.core.matching.MatchLevel
import com.farshid78.priceintelligence.core.matching.PriceComparator
import com.farshid78.priceintelligence.core.matching.StockStatus
import com.farshid78.priceintelligence.connectors.digikala.DigikalaConnector
import com.farshid78.priceintelligence.connectors.technolife.TechnolifeConnector
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

interface SearchService {
    val sourceIds: List<String>
    fun lastResults(): List<ValidatedCandidate> = emptyList()
    suspend fun search(query: String, params: ScanParams = ScanParams()): ScanResult

    fun toCandidates(result: ScanResult, query: String): List<CandidateOffer> {
        val q = query.lowercase()
        return result.items.map { v ->
            val level = if (q.isBlank() || v.title.lowercase().contains(q)) MatchLevel.EXACT else MatchLevel.PROBABLE
            CandidateOffer(
                id = v.url,
                title = v.title,
                source = v.sourceId,
                matchLevel = level,
                priceMinor = v.priceMinor ?: 0L,
                stockStatus = if (v.priceMinor != null) StockStatus.IN_STOCK else StockStatus.UNKNOWN,
            )
        }
    }

    fun compare(result: ScanResult, query: String): ComparisonResult =
        PriceComparator.compare(toCandidates(result, query))
}

class ScanSearchService(
    private val connectors: List<StoreConnector>,
    private val repository: ScanResultRepository? = null,
) : SearchService {
    override val sourceIds: List<String> = connectors.map { it.storeId }

    override fun lastResults(): List<ValidatedCandidate> = repository?.lastRunItems() ?: emptyList()

    override suspend fun search(query: String, params: ScanParams): ScanResult =
        withContext(Dispatchers.Default) {
            var last: ScanProgress? = null
            ScanManager(connectors, repository).scan(query, params).collect { p -> last = p }
            last?.result ?: ScanResult(ScanStatus.FAILURE, emptyList())
        }
}

fun defaultSearchService(): SearchService = ScanSearchService(listOf(DigikalaConnector(), TechnolifeConnector()))

class FunctionSearchService(private val fn: suspend (String) -> ScanResult) : SearchService {
    override val sourceIds: List<String> = listOf("default")
    override suspend fun search(query: String, params: ScanParams): ScanResult = fn(query)
}
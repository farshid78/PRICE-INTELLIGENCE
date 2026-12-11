package com.farshid78.priceintelligence.core.search

import com.farshid78.priceintelligence.core.connectors.ConnectorResult.*
import com.farshid78.priceintelligence.core.connectors.StoreConnector
import com.farshid78.priceintelligence.core.normalization.RawRecord
import com.farshid78.priceintelligence.core.normalization.ValidationResult
import com.farshid78.priceintelligence.core.logging.ErrorLog
import com.farshid78.priceintelligence.core.normalization.Validator
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout

enum class SourceStatus { SUCCESS, FAILURE, TIMEOUT, CANCELLED }

enum class ScanStatus { SUCCESS, PARTIAL, FAILURE, CANCELLED }

data class ScanParams(
    val maxPagesPerSource: Int = 1,
    val requestDelayMs: Long = 0L,
    val concurrency: Int = 1,
    val timeoutMs: Long = 30_000L,
    val sources: Set<String> = emptySet(),
)

data class SourceReport(
    val sourceId: String,
    val status: SourceStatus,
    val pagesScanned: Int = 0,
    val found: Int = 0,
    val valid: Int = 0,
    val rejected: Int = 0,
    val stage: String = "",
    val error: String? = null,
)

@kotlinx.serialization.Serializable
data class ValidatedCandidate(
    val sourceId: String,
    val title: String,
    val url: String,
    val priceMinor: Long?,
    val currency: String = "IRR",
    val thumbnailUrl: String? = null,
)

data class ScanResult(
    val status: ScanStatus,
    val sources: List<SourceReport>,
    val items: List<ValidatedCandidate> = emptyList(),
)

data class ScanProgress(
    val stage: String,
    val sourceId: String? = null,
    val message: String = "",
    val percent: Int = 0,
    val sourceReports: List<SourceReport> = emptyList(),
    val terminal: Boolean = false,
    val result: ScanResult? = null,
)

class ScanManager(private val connectors: List<StoreConnector>, private val repository: ScanResultRepository? = null) {

    fun scan(query: String, params: ScanParams = ScanParams()): Flow<ScanProgress> = flow {
        val activeConnectors = if (params.sources.isEmpty()) connectors else connectors.filter { it.storeId in params.sources }
        val reports = mutableListOf<SourceReport>()
        val items = mutableListOf<ValidatedCandidate>()
        val total = activeConnectors.size.coerceAtLeast(1)
        var cancelled = false

        emit(ScanProgress(stage = "started", message = "scan started", percent = 0))

        try {
            val concurrency = params.concurrency.coerceAtLeast(1)
            val batches = activeConnectors.chunked(concurrency)
            for ((batchIdx, batch) in batches.withIndex()) {
                // run batch in parallel
                val batchReports = coroutineScope {
                    batch.map { connector ->
                        async { scanSource(connector, query, params, items) }
                    }.map { it.await() }
                }
                for (report in batchReports) {
                    reports.add(report)
                    val done = reports.size
                    emit(ScanProgress(
                        stage = "source_done",
                        sourceId = report.sourceId,
                        message = "${report.sourceId}: ${report.status}",
                        percent = (done * 100) / total,
                        sourceReports = reports.toList(),
                    ))
                }
                if (params.requestDelayMs > 0 && reports.size < activeConnectors.size) {
                    delay(params.requestDelayMs)
                }
            }
        } catch (e: CancellationException) {
            cancelled = true
        }

        val overallStatus = if (cancelled) ScanStatus.CANCELLED
        else if (reports.isEmpty()) ScanStatus.FAILURE
        else if (reports.all { it.status == SourceStatus.SUCCESS }) ScanStatus.SUCCESS
        else if (reports.any { it.status == SourceStatus.SUCCESS }) ScanStatus.PARTIAL
        else ScanStatus.FAILURE

        val finalResult = ScanResult(overallStatus, reports.toList(), items.toList())
        repository?.let { repo ->
            val runId = repo.startRun(query)
            for (c in items) repo.addItem(runId, c)
            repo.finishRun(runId, overallStatus.name, items.size)
        }
        emit(ScanProgress(
            stage = "finished",
            message = "scan finished: $overallStatus",
            percent = 100,
            sourceReports = reports.toList(),
            terminal = true,
            result = finalResult,
        ))
    }

    private suspend fun scanSource(
        connector: StoreConnector,
        query: String,
        params: ScanParams,
        items: MutableList<ValidatedCandidate>,
    ): SourceReport {
        var pagesScanned = 0
        var found = 0
        var valid = 0
        var rejected = 0
        var stage = "healthCheck"
        return try {
            withTimeout(params.timeoutMs) {
                when (val hc = connector.healthCheck()) {
                    is Failure -> { ErrorLog.record(connector.storeId, hc.error.message); throw IllegalStateException(hc.error.message) }
                    is Success -> Unit
                }
                stage = "search"
                val pages = params.maxPagesPerSource.coerceAtLeast(1)
                val searchList = mutableListOf<com.farshid78.priceintelligence.core.connectors.SearchResult>()
                repeat(pages) {
                    val searchResult = connector.searchProducts(query)
                    val list = when (searchResult) {
                        is Success -> searchResult.value
                        is Failure -> { ErrorLog.record(connector.storeId, searchResult.error.message); throw IllegalStateException(searchResult.error.message) }
                    }
                    searchList.addAll(list)
                    pagesScanned++
                }
                found = searchList.size

                stage = "details"
                var detailsBlocked = false
                for (sr in searchList) {
                    val details = if (sr.url.isNotBlank() && !detailsBlocked) {
                        when (val d = connector.fetchProductDetails(sr.url)) {
                            is Success -> d.value
                            is Failure -> { if (d.error.toString().contains("403")) detailsBlocked = true; ErrorLog.record(connector.storeId, d.error.message); null }
                        }
                    } else null

                    stage = "validate"
                    val title = details?.title ?: sr.title
                    val url = details?.url ?: sr.url
                    val price = details?.specs?.get("selling_price")?.toLongOrNull() ?: sr.priceMinor
                    val currency = sr.currency ?: "IRR"

                    val raw = RawRecord(
                        title = title,
                        priceMinor = price,
                        priceUnit = currency,
                        url = url,
                        source = connector.storeId,
                        sourceId = sr.url,
                    )
                    val v = Validator.validate(raw, emptySet())
                    if (v == ValidationResult.Valid) {
                        items.add(ValidatedCandidate(connector.storeId, title, url, price, currency, sr.thumbnailUrl))
                        valid++
                    } else {
                        rejected++
                    }
                }
                stage = "done"
                SourceReport(connector.storeId, SourceStatus.SUCCESS, pagesScanned, found, valid, rejected, stage, null)
            }
        } catch (e: TimeoutCancellationException) {
            ErrorLog.record(connector.storeId, "timeout at $stage")
            SourceReport(connector.storeId, SourceStatus.TIMEOUT, pagesScanned, found, valid, rejected, stage, "timeout")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            ErrorLog.record(connector.storeId, e.message ?: "error at $stage")
            SourceReport(connector.storeId, SourceStatus.FAILURE, pagesScanned, found, valid, rejected, stage, e.message)
        }
    }
}
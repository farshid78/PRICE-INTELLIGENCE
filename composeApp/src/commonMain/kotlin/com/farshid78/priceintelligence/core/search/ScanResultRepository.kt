package com.farshid78.priceintelligence.core.search

import com.farshid78.priceintelligence.core.database.AppDatabaseWrapper
import com.farshid78.priceintelligence.db.ScanRun
import com.farshid78.priceintelligence.db.ScanItem

class ScanResultRepository(private val db: AppDatabaseWrapper) {
    fun startRun(query: String): Long {
        db.database.priceIntelligenceQueries.insertScanRun(query, System.currentTimeMillis(), "RUNNING", 0)
        return db.database.priceIntelligenceQueries.selectLastScanRun().executeAsOne().id
    }

    fun addItem(runId: Long, candidate: ValidatedCandidate) {
        db.database.priceIntelligenceQueries.insertScanItem(
            runId = runId,
            sourceId = candidate.sourceId,
            title = candidate.title,
            url = candidate.url,
            priceMinor = candidate.priceMinor ?: 0L,
            currency = candidate.currency,
            thumbnailUrl = candidate.thumbnailUrl,
        )
    }

    fun finishRun(runId: Long, status: String, count: Int) {
        db.database.priceIntelligenceQueries.updateScanRunStatus(status, count.toLong(), runId)
    }

    fun lastRunItems(): List<ValidatedCandidate> {
        val run = db.database.priceIntelligenceQueries.selectLastScanRun().executeAsOneOrNull() ?: return emptyList()
        return db.database.priceIntelligenceQueries.selectScanItemsByRun(run.id).executeAsList().map { si ->
            ValidatedCandidate(
                sourceId = si.sourceId,
                title = si.title,
                url = si.url,
                priceMinor = si.priceMinor,
                currency = si.currency,
                thumbnailUrl = si.thumbnailUrl,
            )
        }
    }
}
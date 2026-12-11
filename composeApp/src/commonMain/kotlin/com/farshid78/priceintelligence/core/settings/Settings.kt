package com.farshid78.priceintelligence.core.settings

import com.farshid78.priceintelligence.core.search.ScanParams

data class AppSettings(
    val maxPagesPerSource: Int = 1,
    val requestDelayMs: Long = 0L,
    val concurrency: Int = 1,
    val timeoutMs: Long = 30_000L,
    val priceUnit: String = "IRR", // IRR or TOMAN
    val showProbable: Boolean = true,
)

class SettingsService(private val store: SettingsStore) {
    fun load(): AppSettings {
        val maxPages = store.get("maxPagesPerSource")?.toIntOrNull() ?: 1
        val delay = store.get("requestDelayMs")?.toLongOrNull() ?: 0L
        val conc = store.get("concurrency")?.toIntOrNull() ?: 1
        val timeout = store.get("timeoutMs")?.toLongOrNull() ?: 30_000L
        val unit = store.get("priceUnit") ?: "IRR"
        val probable = (store.get("showProbable") ?: "true").toBoolean()
        return AppSettings(maxPages, delay, conc, timeout, unit, probable)
    }

    fun save(s: AppSettings) {
        store.set("maxPagesPerSource", s.maxPagesPerSource.toString())
        store.set("requestDelayMs", s.requestDelayMs.toString())
        store.set("concurrency", s.concurrency.toString())
        store.set("timeoutMs", s.timeoutMs.toString())
        store.set("priceUnit", s.priceUnit)
        store.set("showProbable", s.showProbable.toString())
    }

    fun toScanParams(s: AppSettings): ScanParams = ScanParams(
        maxPagesPerSource = s.maxPagesPerSource,
        requestDelayMs = s.requestDelayMs,
        concurrency = s.concurrency,
        timeoutMs = s.timeoutMs,
    )
}

interface SettingsStore {
    fun get(key: String): String?
    fun set(key: String, value: String)
}
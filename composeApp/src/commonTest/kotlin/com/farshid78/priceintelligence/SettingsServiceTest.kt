package com.farshid78.priceintelligence

import com.farshid78.priceintelligence.core.settings.AppSettings
import com.farshid78.priceintelligence.core.settings.SettingsService
import com.farshid78.priceintelligence.core.settings.SettingsStore
import kotlin.test.Test
import kotlin.test.assertEquals

class SettingsServiceTest {
    class InMemoryStore : SettingsStore {
        private val m = mutableMapOf<String, String>()
        override fun get(key: String): String? = m[key]
        override fun set(key: String, value: String) { m[key] = value }
    }

    @Test
    fun writeThenReadNewInstance() {
        val store = InMemoryStore()
        val svc1 = SettingsService(store)
        svc1.save(AppSettings(maxPagesPerSource = 3, requestDelayMs = 500, concurrency = 2, timeoutMs = 10000, priceUnit = "TOMAN", showProbable = false))
        val svc2 = SettingsService(store)
        val loaded = svc2.load()
        assertEquals(3, loaded.maxPagesPerSource)
        assertEquals(500L, loaded.requestDelayMs)
        assertEquals(2, loaded.concurrency)
        assertEquals(10000L, loaded.timeoutMs)
        assertEquals("TOMAN", loaded.priceUnit)
        assertEquals(false, loaded.showProbable)
    }
}
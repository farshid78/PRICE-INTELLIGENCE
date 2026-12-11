package com.farshid78.priceintelligence

import com.farshid78.priceintelligence.core.search.ScanResultPersistence
import com.farshid78.priceintelligence.core.search.ValidatedCandidate
import com.farshid78.priceintelligence.core.settings.SettingsStore
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class E2E_PersistenceTest {
    class InMemStore : SettingsStore {
        private val m = mutableMapOf<String, String>()
        override fun get(key: String): String? = m[key]
        override fun set(key: String, value: String) { m[key] = value }
    }

    @Test
    fun saveAndLoadScanResult() {
        val store = InMemStore()
        val p = ScanResultPersistence(store)
        val items = listOf(ValidatedCandidate("digikala", "Galaxy S25", "https://example.com/1", 1000L))
        p.save(items)
        val loaded = p.load()
        assertEquals(1, loaded.size)
        assertEquals("Galaxy S25", loaded[0].title)
        assertTrue(loaded[0].priceMinor == 1000L)
    }
}
package com.farshid78.priceintelligence

import com.farshid78.priceintelligence.connectors.digikala.DigikalaConnector
import kotlin.test.Test
import kotlin.test.assertTrue

class DigikalaSnapshotTest {

    private fun readResource(path: String): String? {
        // Try classpath first (desktop).
        this::class.java.getResourceAsStream(path)?.let { return it.bufferedReader().readText() }
        // Fallback to filesystem (project root).
        val fsPath = "composeApp/src/commonTest/resources${path}"
        val f = java.io.File(fsPath)
        if (f.exists()) return f.readText()
        return null
    }

    @Test
    fun searchSnapshotParses() {
        val json = readResource("/fixtures/digikala/search_samsung_s25_ultra.json") ?: return
        val connector = DigikalaConnector()
        val results = connector.parseSearchResponse(json)
        assertTrue(results.isNotEmpty(), "expected search results")
        assertTrue(results.size >= 10, "expected at least 10 results, got ${results.size}")
        assertTrue(results.all { it.title.isNotBlank() }, "all titles non-blank")
        assertTrue(results.all { it.url.startsWith("https://www.digikala.com") }, "all urls valid")
        assertTrue(results.count { it.priceMinor != null && it.priceMinor!! > 0 } >= 10, "most results have price")
    }

    @Test
    fun detailSnapshotParsesIfPresent() {
        val path = "/fixtures/digikala/detail_17918956.json"
        val stream = this::class.java.getResourceAsStream(path)
        if (stream == null) {
            // details fixture not provided yet; skip
            return
        }
        val json = stream.bufferedReader().readText()
        val connector = DigikalaConnector()
        val details = connector.parseResponse(json)
        assertTrue(details != null, "details parsed")
        assertTrue(details!!.title.isNotBlank())
        assertTrue(details.url.startsWith("https://www.digikala.com"))
    }
}
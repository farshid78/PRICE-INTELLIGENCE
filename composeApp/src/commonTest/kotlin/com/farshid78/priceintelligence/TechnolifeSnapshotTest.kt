package com.farshid78.priceintelligence

import com.farshid78.priceintelligence.connectors.technolife.TechnolifeConnector
import kotlin.test.Test
import kotlin.test.assertTrue

class TechnolifeSnapshotTest {

    private fun readResource(path: String): String? {
        this::class.java.getResourceAsStream(path)?.let { return it.bufferedReader().readText() }
        val fsPath = "composeApp/src/commonTest/resources${path}"
        val f = java.io.File(fsPath)
        if (f.exists()) return f.readText()
        return null
    }

    @Test
    fun searchSnapshotParses() {
        val html = readResource("/fixtures/technolife/search_samsung_s25_ultra.html") ?: return
        val connector = TechnolifeConnector()
        val results = connector.parseSearchResponse(html)
        assertTrue(results.isNotEmpty(), "expected search results")
        assertTrue(results.size >= 10, "expected at least 10 results, got ${results.size}")
        assertTrue(results.all { it.title.isNotBlank() }, "all titles non-blank")
        assertTrue(results.all { it.url.startsWith("https://www.technolife.com") }, "all urls valid")
        assertTrue(results.count { it.priceMinor != null && it.priceMinor!! > 0 } >= 10, "most results have price")
    }

    @Test
    fun searchJsonSnapshotParses() {
        val json = readResource("/fixtures/technolife/search_samsung_s25_ultra.json") ?: return
        val connector = TechnolifeConnector()
        val results = connector.parseSearchResponse(json)
        assertTrue(results.isNotEmpty(), "expected search results from json")
    }

    @Test
    fun detailSnapshotParses() {
        val html = readResource("/fixtures/technolife/detail_78111.html") ?: return
        val connector = TechnolifeConnector()
        val details = connector.parseProductDetails(html)
        assertTrue(details != null, "details parsed")
        assertTrue(details!!.title.isNotBlank())
        assertTrue(details.url.startsWith("https://www.technolife.com"))
        assertTrue(details.specs.containsKey("selling_price"), "price present")
    }
}
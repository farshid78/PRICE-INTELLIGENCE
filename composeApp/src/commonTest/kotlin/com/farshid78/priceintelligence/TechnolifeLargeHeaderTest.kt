package com.farshid78.priceintelligence

import com.farshid78.priceintelligence.connectors.technolife.TechnolifeConnector
import kotlin.test.Test
import kotlin.test.assertTrue

class TechnolifeLargeHeaderTest {
    @Test
    fun parseSearchResponseHandlesLargePayload() {
        val big = "x".repeat(10000)
        val html = """{"results":[{"name":"$big","code":"TLP-1","discounted_price":1000}]}"""
        val c = TechnolifeConnector()
        val res = c.parseSearchResponse(html)
        assertTrue(res.isNotEmpty())
    }
}
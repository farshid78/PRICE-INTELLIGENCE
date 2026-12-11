package com.farshid78.priceintelligence

import com.farshid78.priceintelligence.connectors.digikala.DigikalaConnector
import com.farshid78.priceintelligence.core.connectors.ConnectorResult
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertTrue

class DigikalaCategorySearchTest {
    @Test
    fun searchByCategoryReturnsPhones() = runBlocking {
        val c = DigikalaConnector()
        c.initialize()
        val res = c.searchByCategory("11", 1)
        println("CAT_RESULT=$res")
        assertTrue(res is ConnectorResult.Success, "expected success, got $res")
        val items = (res as ConnectorResult.Success).value
        assertTrue(items.isNotEmpty(), "expected >0 items, got ${items.size}")
        assertTrue(items.any { it.title.contains("گوشی") || it.title.contains("موبایل") }, "expected phone titles")
    }
}

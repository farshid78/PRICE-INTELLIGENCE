package com.farshid78.priceintelligence

import com.farshid78.priceintelligence.connectors.digikala.DigikalaConnector
import com.farshid78.priceintelligence.connectors.technolife.TechnolifeConnector
import com.farshid78.priceintelligence.core.search.ScanManager
import com.farshid78.priceintelligence.core.search.ScanParams
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertTrue

class E2E_RealSearchTest {
    @Test
    fun realSearchReturnsResults() = runBlocking {
        val connectors = listOf(DigikalaConnector(), TechnolifeConnector())
        connectors.forEach { it.initialize() }
        val sm = ScanManager(connectors)
        var total = 0
        sm.scan("Samsung Galaxy S25 Ultra", ScanParams()).collect { p ->
            if (p.terminal && p.result != null) total = p.result!!.items.size
        }
        println("E2E_TOTAL=$total")
        assertTrue(total > 0, "expected >0 results, got $total")
    }
}
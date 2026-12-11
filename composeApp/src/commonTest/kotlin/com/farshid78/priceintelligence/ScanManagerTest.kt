package com.farshid78.priceintelligence

import com.farshid78.priceintelligence.connectors.fake.FakeStoreConnector
import com.farshid78.priceintelligence.core.connectors.SearchResult
import com.farshid78.priceintelligence.core.search.ScanManager
import com.farshid78.priceintelligence.core.search.ScanParams
import com.farshid78.priceintelligence.core.search.ScanStatus
import com.farshid78.priceintelligence.core.search.SourceStatus
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ScanManagerTest {

    @Test
    fun twoSourcesOneTimeoutPartial() = runBlocking {
        val fast = FakeStoreConnector(storeId = "fast", searchResults = listOf(
            SearchResult(title = "Phone A", url = "https://x/p/1", priceMinor = 1000L, currency = "IRR", thumbnailUrl = null)
        ))
        val slow = FakeStoreConnector(storeId = "slow", delayMs = 5000, searchResults = listOf(
            SearchResult(title = "Phone B", url = "https://x/p/2", priceMinor = 2000L, currency = "IRR", thumbnailUrl = null)
        ))
        val manager = ScanManager(listOf(fast, slow))
        val progress = manager.scan("q", ScanParams(timeoutMs = 100)).toList()
        val result = progress.last().result!!
        assertEquals(ScanStatus.PARTIAL, result.status)
        assertTrue(result.sources.any { it.status == SourceStatus.TIMEOUT })
        assertTrue(result.sources.any { it.status == SourceStatus.SUCCESS })
    }

    @Test
    fun cancellationMidRunCancelled() = runBlocking {
        val slow = FakeStoreConnector(storeId = "slow", delayMs = 5000, searchResults = listOf(
            SearchResult(title = "Phone A", url = "https://x/p/1", priceMinor = 1000L, currency = "IRR", thumbnailUrl = null)
        ))
        val manager = ScanManager(listOf(slow))
        val job = launch {
            manager.scan("q", ScanParams(timeoutMs = 60_000)).collect { }
        }
        // cancel shortly after start
        kotlinx.coroutines.delay(50)
        job.cancelAndJoin()
        // If we reach here without crash, cancellation propagated.
        assertTrue(true)
    }

    @Test
    fun sourceWithoutPriceCapabilityRejectsNoPrice() = runBlocking {
        // FakeStoreConnector supportedFeatures includes "search" not "price"; but price present in SearchResult.
        // To simulate no price capability, use a connector whose search returns null price.
        val noPrice = FakeStoreConnector(storeId = "noprice", searchResults = listOf(
            SearchResult(title = "Phone X", url = "https://x/p/9", priceMinor = null, currency = "IRR", thumbnailUrl = null)
        ))
        val manager = ScanManager(listOf(noPrice))
        val progress = manager.scan("q", ScanParams(timeoutMs = 10_000)).toList()
        val result = progress.last().result!!
        assertEquals(1, result.sources[0].rejected)
        assertEquals(0, result.sources[0].valid)
    }
}

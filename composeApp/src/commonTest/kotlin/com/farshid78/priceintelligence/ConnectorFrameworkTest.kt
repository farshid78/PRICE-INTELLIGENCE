package com.farshid78.priceintelligence

import com.farshid78.priceintelligence.connectors.fake.FakeStoreConnector
import com.farshid78.priceintelligence.core.connectors.ConnectorError
import com.farshid78.priceintelligence.core.connectors.ConnectorResult
import com.farshid78.priceintelligence.core.connectors.ConnectorStatus
import com.farshid78.priceintelligence.core.connectors.execution.CircuitBreaker
import com.farshid78.priceintelligence.core.connectors.execution.RateLimiter
import com.farshid78.priceintelligence.core.connectors.execution.RetryPolicy
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ConnectorFrameworkTest {

    @Test
    fun fakeConnectorHealthCheckReturnsActive() = runBlocking {
        val c = FakeStoreConnector()
        val r = c.healthCheck()
        assertTrue(r is ConnectorResult.Success)
        assertEquals(ConnectorStatus.ACTIVE, (r as ConnectorResult.Success).value)
    }

    @Test
    fun fakeConnectorFailureReturnsError() = runBlocking {
        val c = FakeStoreConnector(shouldFail = true)
        val r = c.searchProducts("x")
        assertTrue(r is ConnectorResult.Failure)
    }

    @Test
    fun fakeConnectorSearchReturnsResults() = runBlocking {
        val c = FakeStoreConnector(searchResults = listOf(
            com.farshid78.priceintelligence.core.connectors.SearchResult("t", "u", 100L, "IRR", null)
        ))
        val r = c.searchProducts("x")
        assertTrue(r is ConnectorResult.Success)
        assertEquals(1, (r as ConnectorResult.Success).value.size)
    }

    @Test
    fun fakeConnectorValidateRejectsBlank() {
        val c = FakeStoreConnector()
        val bad = com.farshid78.priceintelligence.core.connectors.ProductDetails("", "u", null, null, null, null)
        assertFalse(c.validateResult(bad))
    }

    @Test
    fun retryPolicyBackoffIncreases() {
        val p = RetryPolicy(initialDelayMs = 100, backoffFactor = 2.0, maxDelayMs = 1000)
        assertTrue(p.delayForAttempt(2) > p.delayForAttempt(1))
    }

    @Test
    fun rateLimiterBlocksRapidRequests() {
        val rl = RateLimiter(1000)
        rl.recordRequest(0)
        assertFalse(rl.canProceed(500))
        assertTrue(rl.canProceed(1500))
    }

    @Test
    fun circuitBreakerOpensAfterThreshold() {
        val cb = CircuitBreaker(failureThreshold = 2)
        cb.recordFailure()
        cb.recordFailure()
        assertTrue(cb.isOpen())
    }

    @Test
    fun circuitBreakerResetsOnSuccess() {
        val cb = CircuitBreaker(failureThreshold = 2)
        cb.recordFailure()
        cb.recordSuccess()
        assertFalse(cb.isOpen())
    }
}
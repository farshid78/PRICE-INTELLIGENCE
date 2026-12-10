package com.farshid78.priceintelligence.core.connectors.execution

class RateLimiter(private val minIntervalMs: Long) {
    private var lastRequestTime: Long = 0

    fun canProceed(now: Long = System.currentTimeMillis()): Boolean {
        return (now - lastRequestTime) >= minIntervalMs
    }

    fun recordRequest(now: Long = System.currentTimeMillis()) {
        lastRequestTime = now
    }

    fun waitTimeMs(now: Long = System.currentTimeMillis()): Long {
        val elapsed = now - lastRequestTime
        return if (elapsed >= minIntervalMs) 0 else minIntervalMs - elapsed
    }
}
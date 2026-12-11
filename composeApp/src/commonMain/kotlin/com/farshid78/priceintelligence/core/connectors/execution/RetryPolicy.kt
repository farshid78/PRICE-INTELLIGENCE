package com.farshid78.priceintelligence.core.connectors.execution

data class RetryPolicy(
    val maxAttempts: Int = 3,
    val initialDelayMs: Long = 500,
    val maxDelayMs: Long = 5000,
    val backoffFactor: Double = 2.0,
) {
    fun delayForAttempt(attempt: Int): Long {
        val delay = initialDelayMs * Math.pow(backoffFactor, (attempt - 1).toDouble()).toLong()
        return minOf(delay, maxDelayMs)
    }
}
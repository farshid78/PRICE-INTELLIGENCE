package com.farshid78.priceintelligence.core.connectors.execution

class CircuitBreaker(
    private val failureThreshold: Int = 5,
    private val resetTimeoutMs: Long = 30000,
) {
    private var failureCount: Int = 0
    private var lastFailureTime: Long = 0
    private var state: State = State.CLOSED

    enum class State { CLOSED, OPEN, HALF_OPEN }

    fun currentState(now: Long = System.currentTimeMillis()): State {
        if (state == State.OPEN && (now - lastFailureTime) >= resetTimeoutMs) {
            state = State.HALF_OPEN
        }
        return state
    }

    fun recordSuccess() {
        failureCount = 0
        state = State.CLOSED
    }

    fun recordFailure(now: Long = System.currentTimeMillis()) {
        failureCount++
        lastFailureTime = now
        if (failureCount >= failureThreshold) {
            state = State.OPEN
        }
    }

    fun isOpen(now: Long = System.currentTimeMillis()): Boolean =
        currentState(now) == State.OPEN
}
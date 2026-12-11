package com.farshid78.priceintelligence.core.search

import com.farshid78.priceintelligence.core.normalization.Normalizer

enum class Freshness { FRESH, STALE, OLD }

object FreshnessLabeler {
    const val FRESH_THRESHOLD_MS = 6 * 60 * 60 * 1000L // 6 hours
    const val STALE_THRESHOLD_MS = 24 * 60 * 60 * 1000L // 24 hours

    fun label(observedAt: Long, now: Long = System.currentTimeMillis()): Freshness {
        val age = now - observedAt
        return when {
            age <= FRESH_THRESHOLD_MS -> Freshness.FRESH
            age <= STALE_THRESHOLD_MS -> Freshness.STALE
            else -> Freshness.OLD
        }
    }
}
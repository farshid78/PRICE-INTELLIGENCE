package com.farshid78.priceintelligence.core.monitoring

class AlertDeduplicator {
    private val seen = mutableSetOf<String>()

    fun key(watchlistItemId: Long, condition: AlertCondition, priceMinor: Long): String =
        "$watchlistItemId:${condition.name}:$priceMinor"

    fun isDuplicate(key: String): Boolean = key in seen

    fun mark(key: String) { seen.add(key) }

    fun reset() { seen.clear() }
}
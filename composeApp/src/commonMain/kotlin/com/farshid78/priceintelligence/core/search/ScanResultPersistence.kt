package com.farshid78.priceintelligence.core.search

import com.farshid78.priceintelligence.core.settings.SettingsStore
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json

class ScanResultPersistence(private val store: SettingsStore) {
    private val json = Json { ignoreUnknownKeys = true }
    private val key = "lastScanItems"

    fun save(items: List<ValidatedCandidate>) {
        store.set(key, json.encodeToString(ListSerializer(ValidatedCandidate.serializer()), items))
    }

    fun load(): List<ValidatedCandidate> = try {
        val raw = store.get(key) ?: return emptyList()
        json.decodeFromString(ListSerializer(ValidatedCandidate.serializer()), raw)
    } catch (e: Exception) {
        emptyList()
    }
}
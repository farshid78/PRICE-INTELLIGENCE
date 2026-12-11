package com.farshid78.priceintelligence.core.logging

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class ErrorEntry(val timestamp: Long, val source: String, val message: String)

object ErrorLog {
    private val _entries = MutableStateFlow<List<ErrorEntry>>(emptyList())
    val entries: StateFlow<List<ErrorEntry>> = _entries.asStateFlow()

    fun record(source: String, message: String) {
        _entries.value = _entries.value + ErrorEntry(System.currentTimeMillis(), source, message)
    }

    fun clear() { _entries.value = emptyList() }
}
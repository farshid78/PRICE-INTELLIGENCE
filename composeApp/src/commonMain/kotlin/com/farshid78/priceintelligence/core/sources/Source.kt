package com.farshid78.priceintelligence.core.sources

import com.farshid78.priceintelligence.core.connectors.StoreConnector
import com.farshid78.priceintelligence.connectors.digikala.DigikalaConnector
import com.farshid78.priceintelligence.connectors.technolife.TechnolifeConnector

enum class SourceStatus {
    DEFINED,
    NEEDS_CONFIG,
    CONNECTED,
    SEARCH_OK,
    ERROR,
    DISABLED,
}

data class Source(
    val id: Long,
    val name: String,
    val baseUrl: String,
    val isActive: Boolean = true,
    val status: SourceStatus = SourceStatus.DEFINED,
    val lastTestResult: String? = null,
    val lastTestTime: Long? = null,
    val errorMessage: String? = null,
)

class SourceService(
    private val connectors: Map<String, StoreConnector> = emptyMap(),
) {
    private val sources = mutableListOf<Source>()
    private var nextId = 1L

    fun list(): List<Source> = sources.toList()

    fun add(name: String, baseUrl: String): Source {
        val s = Source(
            id = nextId++,
            name = name,
            baseUrl = baseUrl,
            status = if (baseUrl.isBlank()) SourceStatus.NEEDS_CONFIG else SourceStatus.DEFINED,
        )
        sources.add(s)
        return s
    }

    fun update(id: Long, name: String, baseUrl: String): Boolean {
        val idx = sources.indexOfFirst { it.id == id }
        if (idx < 0) return false
        val old = sources[idx]
        sources[idx] = old.copy(
            name = name,
            baseUrl = baseUrl,
            status = if (baseUrl.isBlank()) SourceStatus.NEEDS_CONFIG else if (old.status == SourceStatus.NEEDS_CONFIG) SourceStatus.DEFINED else old.status,
        )
        return true
    }

    fun delete(id: Long): Boolean = sources.removeAll { it.id == id }

    fun toggle(id: Long): Boolean {
        val idx = sources.indexOfFirst { it.id == id }
        if (idx < 0) return false
        val old = sources[idx]
        sources[idx] = old.copy(
            isActive = !old.isActive,
            status = if (old.isActive) SourceStatus.DISABLED else SourceStatus.DEFINED,
        )
        return true
    }

    private fun connectorFor(source: Source): StoreConnector? = connectors[source.name]

    suspend fun testConnection(id: Long): Source {
        val idx = sources.indexOfFirst { it.id == id }
        if (idx < 0) throw IllegalArgumentException("source not found")
        val old = sources[idx]
        if (!old.isActive) {
            val updated = old.copy(status = SourceStatus.DISABLED, lastTestResult = "disabled", lastTestTime = now())
            sources[idx] = updated
            return updated
        }
        val connector = connectorFor(old)
        if (connector == null) {
            val updated = old.copy(
                status = SourceStatus.NEEDS_CONFIG,
                lastTestResult = "no implementation",
                lastTestTime = now(),
                errorMessage = "no connector implementation",
            )
            sources[idx] = updated
            return updated
        }
        return try {
            val r = connector.healthCheck()
            val ok = r is com.farshid78.priceintelligence.core.connectors.ConnectorResult.Success
            val updated = old.copy(
                status = if (ok) SourceStatus.CONNECTED else SourceStatus.ERROR,
                lastTestResult = if (ok) "ok" else "fail",
                lastTestTime = now(),
                errorMessage = if (ok) null else (r as? com.farshid78.priceintelligence.core.connectors.ConnectorResult.Failure)?.error?.toString(),
            )
            sources[idx] = updated
            updated
        } catch (e: Exception) {
            val updated = old.copy(
                status = SourceStatus.ERROR,
                lastTestResult = "fail",
                lastTestTime = now(),
                errorMessage = e.message,
            )
            sources[idx] = updated
            updated
        }
    }

    suspend fun testSearch(id: Long): Source {
        val idx = sources.indexOfFirst { it.id == id }
        if (idx < 0) throw IllegalArgumentException("source not found")
        val old = sources[idx]
        if (!old.isActive) {
            val updated = old.copy(status = SourceStatus.DISABLED, lastTestResult = "disabled", lastTestTime = now())
            sources[idx] = updated
            return updated
        }
        val connector = connectorFor(old)
        if (connector == null) {
            val updated = old.copy(
                status = SourceStatus.NEEDS_CONFIG,
                lastTestResult = "no implementation",
                lastTestTime = now(),
                errorMessage = "no connector implementation",
            )
            sources[idx] = updated
            return updated
        }
        return try {
            val r = connector.searchProducts("test")
            val ok = r is com.farshid78.priceintelligence.core.connectors.ConnectorResult.Success
            val updated = old.copy(
                status = if (ok) SourceStatus.SEARCH_OK else SourceStatus.ERROR,
                lastTestResult = if (ok) "ok" else "fail",
                lastTestTime = now(),
                errorMessage = if (ok) null else (r as? com.farshid78.priceintelligence.core.connectors.ConnectorResult.Failure)?.error?.toString(),
            )
            sources[idx] = updated
            updated
        } catch (e: Exception) {
            val updated = old.copy(
                status = SourceStatus.ERROR,
                lastTestResult = "fail",
                lastTestTime = now(),
                errorMessage = e.message,
            )
            sources[idx] = updated
            updated
        }
    }

    private var clock: Long = 0L
    private fun now(): Long = ++clock
}

fun defaultSourceService(): SourceService = SourceService(mapOf("Digikala" to DigikalaConnector(), "Technolife" to TechnolifeConnector()))
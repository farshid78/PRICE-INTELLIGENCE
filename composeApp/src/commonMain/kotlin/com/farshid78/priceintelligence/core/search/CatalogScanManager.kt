package com.farshid78.priceintelligence.core.search

import com.farshid78.priceintelligence.connectors.digikala.DigikalaConnector
import com.farshid78.priceintelligence.core.connectors.SearchResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class CatalogScanManager(private val connector: DigikalaConnector) {
    fun scanCategories(categoryIds: List<String>, maxPages: Int = 5): Flow<List<SearchResult>> = flow {
        val all = mutableListOf<SearchResult>()
        for (cat in categoryIds) {
            var page = 1
            while (page <= maxPages) {
                val res = connector.searchByCategory(cat, page)
                val list = (res as? com.farshid78.priceintelligence.core.connectors.ConnectorResult.Success)?.value ?: emptyList()
                if (list.isEmpty()) break
                all.addAll(list)
                emit(all.toList())
                page++
            }
        }
    }
}
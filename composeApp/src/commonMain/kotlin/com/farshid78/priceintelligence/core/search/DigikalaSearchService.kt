package com.farshid78.priceintelligence.core.search

import com.farshid78.priceintelligence.core.connectors.ConnectorResult
import com.farshid78.priceintelligence.connectors.digikala.DigikalaConnector
import com.farshid78.priceintelligence.core.database.AppDatabaseWrapper
import com.farshid78.priceintelligence.core.domain.Product
import com.farshid78.priceintelligence.core.repository.ProductRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class DigikalaSearchService(
    private val db: AppDatabaseWrapper,
    private val repository: ProductRepository,
    private val connector: DigikalaConnector = DigikalaConnector(),
) {
    private val q = db.database.priceIntelligenceQueries

    suspend fun searchAndStore(query: String): List<StoredSearchResult> = withContext(Dispatchers.Default) {
        val connectorResults = when (val r = connector.searchProducts(query)) {
            is ConnectorResult.Success -> r.value
            is ConnectorResult.Failure -> emptyList()
        }
        val storeId = getOrCreateStore("Digikala", "https://www.digikala.com")
        val now = 0L
        val results = mutableListOf<StoredSearchResult>()
        for (sr in connectorResults) {
            val price = sr.priceMinor ?: 0L
            val product = Product(0, null, null, sr.title, sr.url, now, now)
            val id = repository.insert(product)
            val productWithId = product.copy(id = id)
            results.add(StoredSearchResult(productWithId, sr.url, price))
            q.insertListing(
                productId = id,
                storeId = storeId,
                sellerId = null,
                url = sr.url,
                sku = null,
                isActive = 1,
                createdAt = now,
                updatedAt = now,
            )
            val listingId = q.lastInsertRowId().executeAsOne()
            q.insertOffer(
                listingId = listingId,
                price = price,
                currency = sr.currency ?: "IRR",
                stockStatus = "UNKNOWN",
                observedAt = now,
            )
            q.insertPriceObservation(
                listingId = listingId,
                price = price,
                currency = sr.currency ?: "IRR",
                observedAt = now,
            )
        }
        results
    }

    private fun getOrCreateStore(name: String, baseUrl: String): Long {
        val existing = q.selectAllStores().executeAsList().firstOrNull { it.name == name }
        if (existing != null) return existing.id
        q.insertStore(name = name, baseUrl = baseUrl, isActive = 1, createdAt = 0)
        return q.selectAllStores().executeAsList().first { it.name == name }.id
    }
}
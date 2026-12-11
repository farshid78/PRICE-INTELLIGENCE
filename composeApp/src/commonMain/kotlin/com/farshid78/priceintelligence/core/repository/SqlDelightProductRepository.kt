package com.farshid78.priceintelligence.core.repository

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import com.farshid78.priceintelligence.core.database.AppDatabaseWrapper
import com.farshid78.priceintelligence.core.domain.Product
import com.farshid78.priceintelligence.core.mapper.toDomain
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class SqlDelightProductRepository(private val db: AppDatabaseWrapper) : ProductRepository {
    private val q = db.database.priceIntelligenceQueries

    override fun observeAll(): Flow<List<Product>> =
        q.selectAllProducts().asFlow().mapToList(Dispatchers.Default).map { rows ->
            rows.map { it.toDomain() }
        }

    override suspend fun getById(id: Long): Product? =
        q.selectProductById(id).executeAsOneOrNull()?.toDomain()

    override suspend fun insert(product: Product): Long {
        q.insertProduct(
            brandId = product.brandId,
            categoryId = product.categoryId,
            canonicalName = product.canonicalName,
            description = product.description,
            createdAt = product.createdAt,
            updatedAt = product.updatedAt,
        )
        return q.lastInsertRowId().executeAsOne()
    }

    override suspend fun update(product: Product) {
        q.updateProduct(
            brandId = product.brandId,
            categoryId = product.categoryId,
            canonicalName = product.canonicalName,
            description = product.description,
            updatedAt = product.updatedAt,
            id = product.id,
        )
    }

    override suspend fun delete(id: Long) {
        q.deleteProduct(id)
    }
}
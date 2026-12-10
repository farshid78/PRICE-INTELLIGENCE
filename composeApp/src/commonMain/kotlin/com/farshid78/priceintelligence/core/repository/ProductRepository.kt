package com.farshid78.priceintelligence.core.repository

import com.farshid78.priceintelligence.core.domain.Product
import kotlinx.coroutines.flow.Flow

interface ProductRepository {
    fun observeAll(): Flow<List<Product>>
    suspend fun getById(id: Long): Product?
    suspend fun insert(product: Product): Long
    suspend fun update(product: Product)
    suspend fun delete(id: Long)
}
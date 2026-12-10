package com.farshid78.priceintelligence.core.domain

data class AttributeDefinition(
    val id: Long,
    val key: String,
    val displayName: String,
    val dataType: String,
    val unit: String?,
)

data class CategoryAttribute(val categoryId: Long, val attributeId: Long, val isRequired: Boolean)

data class ProductAttribute(
    val id: Long,
    val productId: Long,
    val attributeId: Long,
    val rawValue: String,
    val standardValue: String?,
)

data class StoreCategoryMapping(val id: Long, val storeId: Long, val storeCategoryName: String, val categoryId: Long)

data class ProductAlternative(val id: Long, val productId: Long, val alternativeProductId: Long, val relationType: String)

data class CategoryNode(val category: Category, val children: List<CategoryNode> = emptyList())
package com.farshid78.priceintelligence.core.catalog

import com.farshid78.priceintelligence.core.domain.Category
import com.farshid78.priceintelligence.core.domain.CategoryNode

object CategoryEngine {

    fun buildTree(categories: List<Category>): List<CategoryNode> {
        val byParent = categories.groupBy { it.parentId }
        fun build(parentId: Long?): List<CategoryNode> {
            return (byParent[parentId] ?: emptyList()).map { cat ->
                CategoryNode(cat, build(cat.id))
            }
        }
        return build(null)
    }

    fun findByName(categories: List<Category>, name: String): Category? =
        categories.firstOrNull { it.name.equals(name, ignoreCase = true) }

    fun isDuplicate(categories: List<Category>, name: String, parentId: Long?): Boolean =
        categories.any { it.name.equals(name, ignoreCase = true) && it.parentId == parentId }

    fun ancestors(categories: List<Category>, categoryId: Long): List<Category> {
        val result = mutableListOf<Category>()
        var current = categories.firstOrNull { it.id == categoryId }
        while (current != null && current.parentId != null) {
            val parent = categories.firstOrNull { it.id == current!!.parentId }
            if (parent != null) result.add(parent)
            current = parent
        }
        return result
    }
}
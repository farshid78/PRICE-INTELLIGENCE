package com.farshid78.priceintelligence.core.catalog

import com.farshid78.priceintelligence.core.domain.AttributeDefinition
import com.farshid78.priceintelligence.core.domain.CategoryAttribute

object AttributeEngine {

    fun applicableAttributes(
        all: List<AttributeDefinition>,
        links: List<CategoryAttribute>,
        categoryId: Long,
    ): List<AttributeDefinition> {
        val ids = links.filter { it.categoryId == categoryId }.map { it.attributeId }.toSet()
        return all.filter { it.id in ids }
    }

    fun requiredAttributes(
        links: List<CategoryAttribute>,
        categoryId: Long,
    ): Set<Long> =
        links.filter { it.categoryId == categoryId && it.isRequired }.map { it.attributeId }.toSet()

    fun missingRequired(
        required: Set<Long>,
        provided: Set<Long>,
    ): Set<Long> = required - provided
}
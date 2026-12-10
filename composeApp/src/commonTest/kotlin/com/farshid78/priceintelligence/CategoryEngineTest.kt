package com.farshid78.priceintelligence

import com.farshid78.priceintelligence.core.catalog.CategoryEngine
import com.farshid78.priceintelligence.core.domain.Category
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class CategoryEngineTest {
    private val cats = listOf(
        Category(1, "Electronics", null),
        Category(2, "Phones", 1),
        Category(3, "Laptops", 1),
    )

    @Test
    fun buildTreeGroupsChildren() {
        val tree = CategoryEngine.buildTree(cats)
        assertEquals(1, tree.size)
        assertEquals(2, tree[0].children.size)
    }

    @Test
    fun isDuplicateDetectsSameNameAndParent() {
        assertTrue(CategoryEngine.isDuplicate(cats, "Phones", 1))
        assertTrue(!CategoryEngine.isDuplicate(cats, "Phones", null))
    }

    @Test
    fun ancestorsWalksUp() {
        val anc = CategoryEngine.ancestors(cats, 2)
        assertEquals(1, anc.size)
        assertEquals("Electronics", anc[0].name)
    }
}
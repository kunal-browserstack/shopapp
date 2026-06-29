package com.example.shopapp.data.repo

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Unit tests for [ProductRepository] — catalog source (PRD R1 browse) and search
 * matching (PRD R3: filter by name and category, case-insensitive).
 */
class ProductRepositoryTest {

    @Test
    fun catalog_isNonEmptyAndHasUniqueIds() {
        val products = ProductRepository.products
        assertTrue(products.isNotEmpty())
        assertEquals(products.size, products.map { it.id }.toSet().size)
    }

    @Test
    fun getById_returnsMatchingProduct() {
        val product = ProductRepository.getById(1)
        assertEquals("Aurora Headphones", product?.name)
    }

    @Test
    fun getById_unknownId_returnsNull() {
        assertNull(ProductRepository.getById(9999))
    }

    @Test
    fun search_blankOrEmptyQuery_returnsEmpty() {
        assertTrue(ProductRepository.search("").isEmpty())
        assertTrue(ProductRepository.search("   ").isEmpty())
    }

    @Test
    fun search_matchesByNameSubstring() {
        val results = ProductRepository.search("head")
        assertTrue(results.any { it.name == "Aurora Headphones" })
    }

    @Test
    fun search_matchesByCategory() {
        val results = ProductRepository.search("Audio")
        assertEquals(3, results.size)
        assertTrue(results.all { it.category == "Audio" })
    }

    @Test
    fun search_isCaseInsensitive() {
        val lower = ProductRepository.search("aurora")
        val upper = ProductRepository.search("AURORA")
        assertEquals(1, lower.size)
        assertEquals(lower.map { it.id }, upper.map { it.id })
    }

    @Test
    fun search_trimsQueryBeforeMatching() {
        val trimmed = ProductRepository.search("  Audio  ")
        assertEquals(3, trimmed.size)
    }

    @Test
    fun search_noMatch_returnsEmpty() {
        assertTrue(ProductRepository.search("zzz-nonexistent").isEmpty())
    }
}

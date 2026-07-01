package com.example.shopapp.data.repo

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Unit tests for [ProductRepository]. Covers PRD R1 (browse) and R3 (search). */
class ProductRepositoryTest {

    @Test
    fun getById_returnsProduct_whenIdExists() {
        val product = ProductRepository.getById(1)
        assertEquals(1, product?.id)
        assertEquals("Aurora Headphones", product?.name)
    }

    @Test
    fun getById_returnsNull_whenIdMissing() {
        assertNull(ProductRepository.getById(9999))
    }

    @Test
    fun search_matchesByName_caseInsensitive() {
        val results = ProductRepository.search("aurora")
        assertEquals(1, results.size)
        assertEquals("Aurora Headphones", results.first().name)
    }

    @Test
    fun search_matchesByCategory() {
        val results = ProductRepository.search("Audio")
        // Aurora Headphones, Pulse Earbuds, Nimbus Speaker are all "Audio".
        assertEquals(3, results.size)
        assertTrue(results.all { it.category == "Audio" })
    }

    @Test
    fun search_trimsWhitespace() {
        val results = ProductRepository.search("  Glide  ")
        assertEquals(1, results.size)
        assertEquals("Glide Mouse", results.first().name)
    }

    @Test
    fun search_returnsEmpty_whenQueryBlank() {
        assertTrue(ProductRepository.search("").isEmpty())
        assertTrue(ProductRepository.search("   ").isEmpty())
    }

    @Test
    fun search_returnsEmpty_whenNoMatch() {
        assertTrue(ProductRepository.search("nonexistent-xyz").isEmpty())
    }
}

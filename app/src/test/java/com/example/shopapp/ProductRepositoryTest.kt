package com.example.shopapp

import com.example.shopapp.data.repo.ProductRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ProductRepositoryTest {

    @Test
    fun search_emptyQuery_returnsEmpty() {
        assertTrue(ProductRepository.search("").isEmpty())
        assertTrue(ProductRepository.search("   ").isEmpty())
    }

    @Test
    fun search_matchesNameCaseInsensitive() {
        val results = ProductRepository.search("aurora")
        assertEquals(1, results.size)
        assertEquals("Aurora Headphones", results.first().name)
    }

    @Test
    fun search_matchesCategory() {
        val results = ProductRepository.search("Audio")
        assertEquals(3, results.size)
    }

    @Test
    fun getById_returnsCorrectProduct() {
        assertEquals("Glide Mouse", ProductRepository.getById(5)?.name)
        assertEquals(null, ProductRepository.getById(999))
    }
}

package com.example.shopapp.data

import com.example.shopapp.data.repo.ProductRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ProductRepositoryTest {

    @Test
    fun `catalog is non-empty with unique ids, names and positive prices`() {
        val products = ProductRepository.products
        assertTrue(products.isNotEmpty())
        assertEquals(products.size, products.map { it.id }.distinct().size)
        assertTrue(products.all { it.name.isNotBlank() && it.price > 0 && it.description.isNotBlank() })
    }

    @Test
    fun `getById returns matching product`() {
        assertEquals("Aurora Headphones", ProductRepository.getById(1)?.name)
    }

    @Test
    fun `getById returns null for unknown id`() {
        assertNull(ProductRepository.getById(999))
    }

    @Test
    fun `search matches by name case-insensitively`() {
        val results = ProductRepository.search("aurora")
        assertEquals(listOf(1), results.map { it.id })
    }

    @Test
    fun `search matches by category`() {
        val results = ProductRepository.search("Audio")
        assertTrue(results.isNotEmpty())
        assertTrue(results.all { it.category == "Audio" })
    }

    @Test
    fun `search trims whitespace`() {
        assertEquals(ProductRepository.search("aurora"), ProductRepository.search("  aurora  "))
    }

    @Test
    fun `search with blank query returns empty`() {
        assertTrue(ProductRepository.search("").isEmpty())
        assertTrue(ProductRepository.search("   ").isEmpty())
    }

    @Test
    fun `search with no match returns empty`() {
        assertTrue(ProductRepository.search("zzzzz").isEmpty())
    }
}

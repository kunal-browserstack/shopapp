package com.example.shopapp

import com.example.shopapp.data.repo.ProductRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ProductRepositoryTest {

    // T001 / T002 — Catalog has products with required fields
    @Test
    fun `products list is not empty`() {
        assertTrue(ProductRepository.products.isNotEmpty())
    }

    @Test
    fun `every product has non-blank name category and positive price`() {
        ProductRepository.products.forEach { p ->
            assertTrue("name blank for id=${p.id}", p.name.isNotBlank())
            assertTrue("category blank for id=${p.id}", p.category.isNotBlank())
            assertTrue("price <= 0 for id=${p.id}", p.price > 0)
        }
    }

    // T003 — getById returns correct product
    @Test
    fun `getById returns product for valid id`() {
        val product = ProductRepository.getById(1)
        assertNotNull(product)
        assertEquals(1, product!!.id)
    }

    @Test
    fun `getById returns null for unknown id`() {
        assertNull(ProductRepository.getById(9999))
    }

    // T007 / T008 — Search by name
    @Test
    fun `search by product name returns matching results`() {
        val results = ProductRepository.search("Headphones")
        assertTrue(results.isNotEmpty())
        assertTrue(results.all { it.name.contains("Headphones", ignoreCase = true) })
    }

    // T008 — Search by category
    @Test
    fun `search by category returns products in that category`() {
        val results = ProductRepository.search("Audio")
        assertTrue(results.isNotEmpty())
        assertTrue(results.all { it.category.equals("Audio", ignoreCase = true) })
    }

    // T009 — Empty query returns empty list
    @Test
    fun `search with blank query returns empty list`() {
        val results = ProductRepository.search("   ")
        assertTrue(results.isEmpty())
    }

    // T009 — No-results state
    @Test
    fun `search with unmatched query returns empty list`() {
        val results = ProductRepository.search("xyznotaproduct")
        assertTrue(results.isEmpty())
    }

    // Case-insensitive search
    @Test
    fun `search is case insensitive`() {
        val lower = ProductRepository.search("headphones")
        val upper = ProductRepository.search("HEADPHONES")
        assertEquals(lower.size, upper.size)
    }
}
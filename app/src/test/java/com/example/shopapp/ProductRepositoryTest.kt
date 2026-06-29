package com.example.shopapp

import com.example.shopapp.data.repo.ProductRepository
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertNotNull
import junit.framework.TestCase.assertNull
import junit.framework.TestCase.assertTrue
import org.junit.Test

/** R1 — Browse catalog; R3 — Search catalog */
class ProductRepositoryTest {

    // R1
    @Test
    fun catalog_hasTwelveProducts() {
        assertEquals(12, ProductRepository.products.size)
    }

    @Test
    fun catalog_allProductsHaveNamePriceAndDescription() {
        ProductRepository.products.forEach { product ->
            assertTrue("name blank for id=${product.id}", product.name.isNotBlank())
            assertTrue("price zero for id=${product.id}", product.price > 0)
            assertTrue("description blank for id=${product.id}", product.description.isNotBlank())
        }
    }

    @Test
    fun getById_knownId_returnsProduct() {
        val product = ProductRepository.getById(1)
        assertNotNull(product)
        assertEquals(1, product!!.id)
    }

    @Test
    fun getById_unknownId_returnsNull() {
        assertNull(ProductRepository.getById(999))
    }

    // R3
    @Test
    fun search_byName_returnsMatches() {
        val results = ProductRepository.search("Headphones")
        assertTrue(results.isNotEmpty())
        assertTrue(results.all { it.name.contains("Headphones", ignoreCase = true) })
    }

    @Test
    fun search_byCategory_returnsMatches() {
        val results = ProductRepository.search("Audio")
        assertTrue(results.isNotEmpty())
        assertTrue(results.all { it.category.contains("Audio", ignoreCase = true) })
    }

    @Test
    fun search_caseInsensitive_returnsMatches() {
        val lower = ProductRepository.search("audio")
        val upper = ProductRepository.search("AUDIO")
        assertEquals(lower.size, upper.size)
        assertTrue(lower.isNotEmpty())
    }

    @Test
    fun search_emptyQuery_returnsEmpty() {
        val results = ProductRepository.search("")
        assertTrue(results.isEmpty())
    }

    @Test
    fun search_whitespaceQuery_returnsEmpty() {
        val results = ProductRepository.search("   ")
        assertTrue(results.isEmpty())
    }

    @Test
    fun search_noMatch_returnsEmpty() {
        val results = ProductRepository.search("xyznonexistent")
        assertTrue(results.isEmpty())
    }
}

package com.example.shopapp.data.repo

import com.example.shopapp.data.model.Product
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * Unit tests for [CartRepository] — the in-memory cart that backs PRD R4 (manage cart)
 * and R7 (cart persistence within a session). The repo is a process-global singleton,
 * so each test resets it via [clear] before and after.
 */
class CartRepositoryTest {

    private val headphones = Product(1, "Aurora Headphones", "Audio", 129.99, "desc", 0)
    private val mouse = Product(5, "Glide Mouse", "Accessories", 24.99, "desc", 0)

    @Before
    fun reset() = CartRepository.clear()

    @After
    fun tearDown() = CartRepository.clear()

    @Test
    fun add_newProduct_appendsItemWithGivenQuantity() {
        CartRepository.add(headphones, 2)

        val items = CartRepository.items.value
        assertEquals(1, items.size)
        assertEquals(headphones.id, items[0].product.id)
        assertEquals(2, items[0].quantity)
    }

    @Test
    fun add_defaultsToQuantityOne() {
        CartRepository.add(headphones)

        assertEquals(1, CartRepository.items.value.single().quantity)
    }

    @Test
    fun add_existingProduct_incrementsQuantityInsteadOfDuplicating() {
        CartRepository.add(headphones, 1)
        CartRepository.add(headphones, 3)

        val items = CartRepository.items.value
        assertEquals(1, items.size)
        assertEquals(4, items.single().quantity)
    }

    @Test
    fun add_zeroOrNegativeQuantity_isNoOp() {
        CartRepository.add(headphones, 0)
        CartRepository.add(headphones, -5)

        assertTrue(CartRepository.items.value.isEmpty())
    }

    @Test
    fun add_distinctProducts_keptAsSeparateLines() {
        CartRepository.add(headphones, 1)
        CartRepository.add(mouse, 1)

        assertEquals(2, CartRepository.items.value.size)
    }

    @Test
    fun updateQuantity_changesQuantityForMatchingProduct() {
        CartRepository.add(headphones, 1)

        CartRepository.updateQuantity(headphones.id, 5)

        assertEquals(5, CartRepository.items.value.single().quantity)
    }

    @Test
    fun updateQuantity_toZero_removesItem() {
        CartRepository.add(headphones, 2)

        CartRepository.updateQuantity(headphones.id, 0)

        assertTrue(CartRepository.items.value.isEmpty())
    }

    @Test
    fun updateQuantity_negative_removesItem() {
        CartRepository.add(headphones, 2)

        CartRepository.updateQuantity(headphones.id, -1)

        assertTrue(CartRepository.items.value.isEmpty())
    }

    @Test
    fun remove_dropsOnlyTheMatchingProduct() {
        CartRepository.add(headphones, 1)
        CartRepository.add(mouse, 1)

        CartRepository.remove(headphones.id)

        val items = CartRepository.items.value
        assertEquals(1, items.size)
        assertEquals(mouse.id, items.single().product.id)
    }

    @Test
    fun clear_emptiesCart() {
        CartRepository.add(headphones, 1)
        CartRepository.add(mouse, 2)

        CartRepository.clear()

        assertTrue(CartRepository.items.value.isEmpty())
    }

    @Test
    fun totalPrice_sumsLineTotals() {
        CartRepository.add(headphones, 2) // 259.98
        CartRepository.add(mouse, 1)      // 24.99

        assertEquals(284.97, CartRepository.items.value.totalPrice(), 0.001)
    }

    @Test
    fun totalCount_sumsQuantities() {
        CartRepository.add(headphones, 2)
        CartRepository.add(mouse, 3)

        assertEquals(5, CartRepository.items.value.totalCount())
    }

    @Test
    fun totalsOnEmptyCart_areZero() {
        assertEquals(0.0, CartRepository.items.value.totalPrice(), 0.001)
        assertEquals(0, CartRepository.items.value.totalCount())
        assertFalse(CartRepository.items.value.isNotEmpty())
    }
}

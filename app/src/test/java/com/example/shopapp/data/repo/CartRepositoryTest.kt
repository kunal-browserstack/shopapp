package com.example.shopapp.data.repo

import com.example.shopapp.data.model.Product
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * Unit tests for [CartRepository]. Covers PRD R2 (add to cart) and R4 (manage cart).
 *
 * [CartRepository] is a shared-state singleton `object`, so state is reset before and
 * after every test to keep cases isolated.
 */
class CartRepositoryTest {

    private val headphones = Product(1, "Aurora Headphones", "Audio", 129.99, "desc", 0)
    private val mouse = Product(5, "Glide Mouse", "Accessories", 24.99, "desc", 0)

    @Before
    fun setUp() = CartRepository.clear()

    @After
    fun tearDown() = CartRepository.clear()

    @Test
    fun add_insertsNewItem() {
        CartRepository.add(headphones, 2)
        val items = CartRepository.items.value
        assertEquals(1, items.size)
        assertEquals(2, items.first().quantity)
    }

    @Test
    fun add_mergesQuantity_whenProductAlreadyInCart() {
        CartRepository.add(headphones, 2)
        CartRepository.add(headphones, 3)
        val items = CartRepository.items.value
        assertEquals(1, items.size)
        assertEquals(5, items.first().quantity)
    }

    @Test
    fun add_isIgnored_whenQuantityNotPositive() {
        CartRepository.add(headphones, 0)
        CartRepository.add(headphones, -1)
        assertTrue(CartRepository.items.value.isEmpty())
    }

    @Test
    fun updateQuantity_setsExactQuantity() {
        CartRepository.add(headphones, 1)
        CartRepository.updateQuantity(headphones.id, 7)
        assertEquals(7, CartRepository.items.value.first().quantity)
    }

    @Test
    fun updateQuantity_toZeroOrLess_removesItem() {
        CartRepository.add(headphones, 3)
        CartRepository.updateQuantity(headphones.id, 0)
        assertTrue(CartRepository.items.value.isEmpty())
    }

    @Test
    fun remove_dropsOnlyMatchingItem() {
        CartRepository.add(headphones, 1)
        CartRepository.add(mouse, 1)
        CartRepository.remove(headphones.id)
        val items = CartRepository.items.value
        assertEquals(1, items.size)
        assertEquals(mouse.id, items.first().product.id)
    }

    @Test
    fun clear_emptiesCart() {
        CartRepository.add(headphones, 1)
        CartRepository.add(mouse, 1)
        CartRepository.clear()
        assertTrue(CartRepository.items.value.isEmpty())
    }

    @Test
    fun totalPrice_sumsLineTotals() {
        CartRepository.add(headphones, 2) // 259.98
        CartRepository.add(mouse, 1)      //  24.99
        assertEquals(284.97, CartRepository.items.value.totalPrice(), 0.001)
    }

    @Test
    fun totalCount_sumsQuantities() {
        CartRepository.add(headphones, 2)
        CartRepository.add(mouse, 3)
        assertEquals(5, CartRepository.items.value.totalCount())
    }
}

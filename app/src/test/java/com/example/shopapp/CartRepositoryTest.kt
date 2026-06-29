package com.example.shopapp

import com.example.shopapp.data.model.Product
import com.example.shopapp.data.repo.CartRepository
import com.example.shopapp.data.repo.totalCount
import com.example.shopapp.data.repo.totalPrice
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertTrue
import org.junit.After
import org.junit.Before
import org.junit.Test

/** R4 — Manage the cart */
class CartRepositoryTest {

    private val product1 = Product(1, "Widget", "Tools", 10.00, "desc", 0)
    private val product2 = Product(2, "Gadget", "Tech", 25.50, "desc", 0)

    @Before fun setUp() = CartRepository.clear()
    @After fun tearDown() = CartRepository.clear()

    @Test
    fun add_newProduct_appearsInCart() {
        CartRepository.add(product1)
        val items = CartRepository.items.value
        assertEquals(1, items.size)
        assertEquals(product1.id, items[0].product.id)
        assertEquals(1, items[0].quantity)
    }

    @Test
    fun add_existingProduct_incrementsQuantity() {
        CartRepository.add(product1)
        CartRepository.add(product1, 3)
        val items = CartRepository.items.value
        assertEquals(1, items.size)
        assertEquals(4, items[0].quantity)
    }

    @Test
    fun add_zeroQuantity_ignored() {
        CartRepository.add(product1, 0)
        assertTrue(CartRepository.items.value.isEmpty())
    }

    @Test
    fun add_negativeQuantity_ignored() {
        CartRepository.add(product1, -1)
        assertTrue(CartRepository.items.value.isEmpty())
    }

    @Test
    fun updateQuantity_reducesToZero_removesItem() {
        CartRepository.add(product1)
        CartRepository.updateQuantity(product1.id, 0)
        assertTrue(CartRepository.items.value.isEmpty())
    }

    @Test
    fun updateQuantity_negative_removesItem() {
        CartRepository.add(product1)
        CartRepository.updateQuantity(product1.id, -1)
        assertTrue(CartRepository.items.value.isEmpty())
    }

    @Test
    fun updateQuantity_positive_setsExactQuantity() {
        CartRepository.add(product1)
        CartRepository.updateQuantity(product1.id, 5)
        assertEquals(5, CartRepository.items.value[0].quantity)
    }

    @Test
    fun remove_deletesItemById() {
        CartRepository.add(product1)
        CartRepository.add(product2)
        CartRepository.remove(product1.id)
        val items = CartRepository.items.value
        assertEquals(1, items.size)
        assertEquals(product2.id, items[0].product.id)
    }

    @Test
    fun clear_emptiesCart() {
        CartRepository.add(product1)
        CartRepository.add(product2)
        CartRepository.clear()
        assertTrue(CartRepository.items.value.isEmpty())
    }

    @Test
    fun totalPrice_sumsLineItems() {
        CartRepository.add(product1, 2)
        CartRepository.add(product2, 1)
        val expected = product1.price * 2 + product2.price
        assertEquals(expected, CartRepository.items.value.totalPrice(), 0.001)
    }

    @Test
    fun totalCount_sumsQuantities() {
        CartRepository.add(product1, 2)
        CartRepository.add(product2, 3)
        assertEquals(5, CartRepository.items.value.totalCount())
    }
}

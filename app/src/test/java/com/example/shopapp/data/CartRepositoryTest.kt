package com.example.shopapp.data

import com.example.shopapp.data.model.CartItem
import com.example.shopapp.data.repo.CartRepository
import com.example.shopapp.data.repo.ProductRepository
import com.example.shopapp.data.repo.totalCount
import com.example.shopapp.data.repo.totalPrice
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class CartRepositoryTest {

    private val headphones = ProductRepository.products[0] // 129.99
    private val earbuds = ProductRepository.products[1] // 79.99

    @Before fun setUp() = CartRepository.clear()
    @After fun tearDown() = CartRepository.clear()

    @Test
    fun `add new product creates line item`() {
        CartRepository.add(headphones, 2)
        val items = CartRepository.items.value
        assertEquals(1, items.size)
        assertEquals(headphones, items[0].product)
        assertEquals(2, items[0].quantity)
    }

    @Test
    fun `add existing product merges quantity`() {
        CartRepository.add(headphones, 1)
        CartRepository.add(headphones, 3)
        assertEquals(1, CartRepository.items.value.size)
        assertEquals(4, CartRepository.items.value[0].quantity)
    }

    @Test
    fun `add with zero or negative quantity is ignored`() {
        CartRepository.add(headphones, 0)
        CartRepository.add(headphones, -5)
        assertTrue(CartRepository.items.value.isEmpty())
    }

    @Test
    fun `updateQuantity changes quantity`() {
        CartRepository.add(headphones, 1)
        CartRepository.updateQuantity(headphones.id, 5)
        assertEquals(5, CartRepository.items.value[0].quantity)
    }

    @Test
    fun `updateQuantity to zero removes item`() {
        CartRepository.add(headphones, 2)
        CartRepository.updateQuantity(headphones.id, 0)
        assertTrue(CartRepository.items.value.isEmpty())
    }

    @Test
    fun `updateQuantity only affects matching product`() {
        CartRepository.add(headphones, 1)
        CartRepository.add(earbuds, 1)
        CartRepository.updateQuantity(earbuds.id, 3)
        val items = CartRepository.items.value
        assertEquals(1, items.first { it.product.id == headphones.id }.quantity)
        assertEquals(3, items.first { it.product.id == earbuds.id }.quantity)
    }

    @Test
    fun `remove deletes item`() {
        CartRepository.add(headphones, 1)
        CartRepository.add(earbuds, 1)
        CartRepository.remove(headphones.id)
        assertEquals(listOf(earbuds), CartRepository.items.value.map { it.product })
    }

    @Test
    fun `clear empties cart`() {
        CartRepository.add(headphones, 1)
        CartRepository.clear()
        assertTrue(CartRepository.items.value.isEmpty())
    }

    @Test
    fun `lineTotal and totals compute correctly`() {
        val items = listOf(CartItem(headphones, 2), CartItem(earbuds, 1))
        assertEquals(259.98, items[0].lineTotal, 0.001)
        assertEquals(339.97, items.totalPrice(), 0.001)
        assertEquals(3, items.totalCount())
    }

    @Test
    fun `totals on empty list are zero`() {
        assertEquals(0.0, emptyList<CartItem>().totalPrice(), 0.001)
        assertEquals(0, emptyList<CartItem>().totalCount())
    }
}

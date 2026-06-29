package com.example.shopapp

import com.example.shopapp.data.model.Product
import com.example.shopapp.data.repo.CartRepository
import com.example.shopapp.data.repo.totalPrice
import com.example.shopapp.data.repo.totalCount
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CartRepositoryTest {

    private val productA = Product(1, "Aurora Headphones", "Audio", 129.99, "Desc A", 0)
    private val productB = Product(2, "Pulse Earbuds", "Audio", 79.99, "Desc B", 0)

    @After
    fun tearDown() {
        CartRepository.clear()
    }

    // T010 / T011 — Cart lists items; decrement to zero removes item
    @Test
    fun `add product creates cart entry with correct quantity`() = runTest {
        CartRepository.add(productA, 2)
        val items = CartRepository.items.first()
        assertEquals(1, items.size)
        assertEquals(productA.id, items[0].product.id)
        assertEquals(2, items[0].quantity)
    }

    // T028 — Adding same product again increments quantity
    @Test
    fun `add same product twice increments quantity`() = runTest {
        CartRepository.add(productA, 1)
        CartRepository.add(productA, 1)
        val items = CartRepository.items.first()
        assertEquals(1, items.size)
        assertEquals(2, items[0].quantity)
    }

    // T011 — Decrement to zero removes item
    @Test
    fun `updateQuantity to zero removes item`() = runTest {
        CartRepository.add(productA, 1)
        CartRepository.updateQuantity(productA.id, 0)
        val items = CartRepository.items.first()
        assertTrue(items.isEmpty())
    }

    // T011 — Negative quantity also removes item
    @Test
    fun `updateQuantity with negative value removes item`() = runTest {
        CartRepository.add(productA, 1)
        CartRepository.updateQuantity(productA.id, -1)
        val items = CartRepository.items.first()
        assertTrue(items.isEmpty())
    }

    // T012 — Running total updates correctly
    @Test
    fun `totalPrice reflects sum of all line totals`() = runTest {
        CartRepository.add(productA, 1)
        CartRepository.add(productB, 2)
        val items = CartRepository.items.first()
        val expected = productA.price * 1 + productB.price * 2
        assertEquals(expected, items.totalPrice(), 0.001)
    }

    // T034 — Remove item
    @Test
    fun `remove deletes specific item leaving others intact`() = runTest {
        CartRepository.add(productA, 1)
        CartRepository.add(productB, 1)
        CartRepository.remove(productA.id)
        val items = CartRepository.items.first()
        assertEquals(1, items.size)
        assertEquals(productB.id, items[0].product.id)
    }

    // T013 — Empty cart state
    @Test
    fun `clear empties the cart`() = runTest {
        CartRepository.add(productA, 3)
        CartRepository.clear()
        val items = CartRepository.items.first()
        assertTrue(items.isEmpty())
    }

    // T030 — Unit price reflected in total
    @Test
    fun `lineTotal equals price times quantity`() {
        CartRepository.add(productA, 3)
        val item = CartRepository.items.value.first()
        assertEquals(productA.price * 3, item.lineTotal, 0.001)
    }

    // totalCount helper
    @Test
    fun `totalCount sums all quantities`() = runTest {
        CartRepository.add(productA, 2)
        CartRepository.add(productB, 3)
        val items = CartRepository.items.first()
        assertEquals(5, items.totalCount())
    }

    // add with quantity <= 0 is ignored
    @Test
    fun `add with zero quantity is ignored`() = runTest {
        CartRepository.add(productA, 0)
        val items = CartRepository.items.first()
        assertTrue(items.isEmpty())
    }
}
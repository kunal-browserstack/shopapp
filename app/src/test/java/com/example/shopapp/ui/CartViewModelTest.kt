package com.example.shopapp.ui

import com.example.shopapp.data.repo.CartRepository
import com.example.shopapp.data.repo.ProductRepository
import com.example.shopapp.ui.cart.CartViewModel
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class CartViewModelTest {

    private val product = ProductRepository.products[0]
    private val viewModel = CartViewModel()

    @Before fun setUp() = CartRepository.clear()
    @After fun tearDown() = CartRepository.clear()

    @Test
    fun `items mirror repository`() {
        CartRepository.add(product, 1)
        assertEquals(1, viewModel.items.value.size)
    }

    @Test
    fun `increment raises quantity`() {
        CartRepository.add(product, 1)
        viewModel.increment(product.id, 1)
        assertEquals(2, viewModel.items.value[0].quantity)
    }

    @Test
    fun `decrement to zero removes item`() {
        CartRepository.add(product, 1)
        viewModel.decrement(product.id, 1)
        assertTrue(viewModel.items.value.isEmpty())
    }

    @Test
    fun `remove deletes item`() {
        CartRepository.add(product, 3)
        viewModel.remove(product.id)
        assertTrue(viewModel.items.value.isEmpty())
    }
}

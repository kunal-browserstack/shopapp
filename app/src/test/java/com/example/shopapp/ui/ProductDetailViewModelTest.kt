package com.example.shopapp.ui

import com.example.shopapp.data.repo.CartRepository
import com.example.shopapp.ui.detail.ProductDetailViewModel
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class ProductDetailViewModelTest {

    @Before fun setUp() = CartRepository.clear()
    @After fun tearDown() = CartRepository.clear()

    @Test
    fun `loads product by id`() {
        assertEquals("Aurora Headphones", ProductDetailViewModel(1).product?.name)
    }

    @Test
    fun `unknown id yields null product and addToCart is a no-op`() {
        val viewModel = ProductDetailViewModel(999)
        assertNull(viewModel.product)
        viewModel.addToCart()
        assertTrue(CartRepository.items.value.isEmpty())
    }

    @Test
    fun `quantity starts at 1 and never goes below 1`() {
        val viewModel = ProductDetailViewModel(1)
        assertEquals(1, viewModel.quantity.value)
        viewModel.decrement()
        assertEquals(1, viewModel.quantity.value)
    }

    @Test
    fun `increment and decrement adjust quantity`() {
        val viewModel = ProductDetailViewModel(1)
        viewModel.increment()
        viewModel.increment()
        assertEquals(3, viewModel.quantity.value)
        viewModel.decrement()
        assertEquals(2, viewModel.quantity.value)
    }

    @Test
    fun `addToCart adds selected quantity`() {
        val viewModel = ProductDetailViewModel(1)
        viewModel.increment()
        viewModel.addToCart()
        val items = CartRepository.items.value
        assertEquals(1, items.size)
        assertEquals(2, items[0].quantity)
    }
}

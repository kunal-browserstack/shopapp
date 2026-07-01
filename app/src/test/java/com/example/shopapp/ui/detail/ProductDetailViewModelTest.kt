package com.example.shopapp.ui.detail

import com.example.shopapp.data.repo.CartRepository
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

/** Unit test for [ProductDetailViewModel]. Covers PRD R2 (view detail, choose qty, add to cart). */
class ProductDetailViewModelTest {

    @Before
    fun setUp() = CartRepository.clear()

    @After
    fun tearDown() = CartRepository.clear()

    @Test
    fun product_isResolved_whenIdExists() {
        val viewModel = ProductDetailViewModel(productId = 1)
        assertEquals("Aurora Headphones", viewModel.product?.name)
    }

    @Test
    fun product_isNull_whenIdMissing() {
        assertNull(ProductDetailViewModel(productId = 9999).product)
    }

    @Test
    fun quantity_startsAtOne() {
        assertEquals(1, ProductDetailViewModel(productId = 1).quantity.value)
    }

    @Test
    fun increment_raisesQuantity() {
        val viewModel = ProductDetailViewModel(productId = 1)
        viewModel.increment()
        viewModel.increment()
        assertEquals(3, viewModel.quantity.value)
    }

    @Test
    fun decrement_floorsAtOne() {
        val viewModel = ProductDetailViewModel(productId = 1)
        viewModel.decrement()
        viewModel.decrement()
        assertEquals(1, viewModel.quantity.value)
    }

    @Test
    fun addToCart_addsProductWithChosenQuantity() {
        val viewModel = ProductDetailViewModel(productId = 1)
        viewModel.increment() // qty = 2
        viewModel.addToCart()
        val items = CartRepository.items.value
        assertEquals(1, items.size)
        assertEquals(1, items.first().product.id)
        assertEquals(2, items.first().quantity)
    }

    @Test
    fun addToCart_isNoOp_whenProductMissing() {
        ProductDetailViewModel(productId = 9999).addToCart()
        assertEquals(0, CartRepository.items.value.size)
    }
}

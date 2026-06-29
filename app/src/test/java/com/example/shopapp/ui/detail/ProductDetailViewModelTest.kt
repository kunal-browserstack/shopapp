package com.example.shopapp.ui.detail

import com.example.shopapp.data.repo.CartRepository
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

/**
 * Unit tests for [ProductDetailViewModel] — quantity stepper and add-to-cart (PRD R2).
 * Note the asymmetry vs the cart screen: detail decrement floors at 1, never reaching 0.
 */
class ProductDetailViewModelTest {

    @Before
    fun reset() = CartRepository.clear()

    @After
    fun tearDown() = CartRepository.clear()

    @Test
    fun product_resolvedFromId() {
        assertEquals("Aurora Headphones", ProductDetailViewModel(1).product?.name)
    }

    @Test
    fun product_unknownId_isNull() {
        assertNull(ProductDetailViewModel(9999).product)
    }

    @Test
    fun quantity_startsAtOne() {
        assertEquals(1, ProductDetailViewModel(1).quantity.value)
    }

    @Test
    fun increment_raisesQuantity() {
        val viewModel = ProductDetailViewModel(1)
        viewModel.increment()
        viewModel.increment()
        assertEquals(3, viewModel.quantity.value)
    }

    @Test
    fun decrement_floorsAtOne() {
        val viewModel = ProductDetailViewModel(1)
        viewModel.decrement()
        viewModel.decrement()
        assertEquals(1, viewModel.quantity.value)
    }

    @Test
    fun addToCart_addsSelectedQuantity() {
        val viewModel = ProductDetailViewModel(1)
        viewModel.increment() // qty 2

        viewModel.addToCart()

        val item = CartRepository.items.value.single()
        assertEquals(1, item.product.id)
        assertEquals(2, item.quantity)
    }

    @Test
    fun addToCart_unknownProduct_isNoOp() {
        ProductDetailViewModel(9999).addToCart()
        assertEquals(0, CartRepository.items.value.size)
    }
}

package com.example.shopapp.ui.cart

import com.example.shopapp.data.repo.CartRepository
import com.example.shopapp.data.repo.ProductRepository
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * Unit tests for [CartViewModel] — quantity controls and removal (PRD R4).
 * Decrementing to zero removes the item ("reducing quantity to zero removes the item").
 */
class CartViewModelTest {

    private val product = ProductRepository.getById(1)!!

    @Before
    fun reset() = CartRepository.clear()

    @After
    fun tearDown() = CartRepository.clear()

    @Test
    fun items_reflectsRepository() {
        val viewModel = CartViewModel()
        CartRepository.add(product, 1)
        assertEquals(1, viewModel.items.value.size)
    }

    @Test
    fun increment_raisesQuantity() {
        CartRepository.add(product, 1)
        val viewModel = CartViewModel()

        viewModel.increment(product.id, 1)

        assertEquals(2, viewModel.items.value.single().quantity)
    }

    @Test
    fun decrement_aboveOne_lowersQuantity() {
        CartRepository.add(product, 3)
        val viewModel = CartViewModel()

        viewModel.decrement(product.id, 3)

        assertEquals(2, viewModel.items.value.single().quantity)
    }

    @Test
    fun decrement_fromOne_removesItem() {
        CartRepository.add(product, 1)
        val viewModel = CartViewModel()

        viewModel.decrement(product.id, 1)

        assertTrue(viewModel.items.value.isEmpty())
    }

    @Test
    fun remove_dropsItem() {
        CartRepository.add(product, 5)
        val viewModel = CartViewModel()

        viewModel.remove(product.id)

        assertTrue(viewModel.items.value.isEmpty())
    }
}

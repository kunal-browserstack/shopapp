package com.example.shopapp.ui.cart

import com.example.shopapp.data.model.Product
import com.example.shopapp.data.repo.CartRepository
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/** Unit test for [CartViewModel]. Covers PRD R4 (manage cart via primary nav). */
class CartViewModelTest {

    private val headphones = Product(1, "Aurora Headphones", "Audio", 129.99, "desc", 0)

    @Before
    fun setUp() = CartRepository.clear()

    @After
    fun tearDown() = CartRepository.clear()

    @Test
    fun increment_raisesQuantity() {
        CartRepository.add(headphones, 1)
        val viewModel = CartViewModel()
        viewModel.increment(headphones.id, current = 1)
        assertEquals(2, viewModel.items.value.first().quantity)
    }

    @Test
    fun decrement_lowersQuantity() {
        CartRepository.add(headphones, 3)
        val viewModel = CartViewModel()
        viewModel.decrement(headphones.id, current = 3)
        assertEquals(2, viewModel.items.value.first().quantity)
    }

    @Test
    fun decrement_toZero_removesItem() {
        CartRepository.add(headphones, 1)
        val viewModel = CartViewModel()
        viewModel.decrement(headphones.id, current = 1)
        assertTrue(viewModel.items.value.isEmpty())
    }

    @Test
    fun remove_dropsItem() {
        CartRepository.add(headphones, 1)
        val viewModel = CartViewModel()
        viewModel.remove(headphones.id)
        assertTrue(viewModel.items.value.isEmpty())
    }
}

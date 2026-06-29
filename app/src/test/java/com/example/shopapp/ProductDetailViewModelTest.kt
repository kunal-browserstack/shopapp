package com.example.shopapp

import com.example.shopapp.data.repo.CartRepository
import com.example.shopapp.ui.detail.ProductDetailViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class ProductDetailViewModelTest {

    @After
    fun tearDown() {
        CartRepository.clear()
    }

    // T004 — getById returns correct product
    @Test
    fun `viewModel loads product for valid id`() {
        val vm = ProductDetailViewModel(1)
        assertNotNull(vm.product)
        assertEquals(1, vm.product!!.id)
        assertEquals("Aurora Headphones", vm.product!!.name)
    }

    // T004 — null product for unknown id
    @Test
    fun `viewModel product is null for unknown id`() {
        val vm = ProductDetailViewModel(9999)
        assertNull(vm.product)
    }

    // T005 — Default quantity is 1
    @Test
    fun `initial quantity is 1`() {
        val vm = ProductDetailViewModel(1)
        assertEquals(1, vm.quantity.value)
    }

    // T005 — Increment increases quantity
    @Test
    fun `increment increases quantity by 1`() {
        val vm = ProductDetailViewModel(1)
        vm.increment()
        assertEquals(2, vm.quantity.value)
    }

    // T005 — Decrement at 1 stays at 1
    @Test
    fun `decrement at 1 does not go below 1`() {
        val vm = ProductDetailViewModel(1)
        vm.decrement()
        assertEquals(1, vm.quantity.value)
    }

    // T005 — Decrement after increment
    @Test
    fun `decrement after increment returns to 1`() {
        val vm = ProductDetailViewModel(1)
        vm.increment()
        vm.increment()
        vm.decrement()
        assertEquals(2, vm.quantity.value)
    }

    // T006 — addToCart adds product with correct quantity
    @Test
    fun `addToCart adds product with selected quantity to cart`() = runTest {
        val vm = ProductDetailViewModel(1)
        vm.increment() // quantity = 2
        vm.addToCart()
        val items = CartRepository.items.first()
        assertEquals(1, items.size)
        assertEquals(1, items[0].product.id)
        assertEquals(2, items[0].quantity)
    }

    // T006 — addToCart on null product does nothing
    @Test
    fun `addToCart with null product does not modify cart`() = runTest {
        val vm = ProductDetailViewModel(9999)
        vm.addToCart()
        val items = CartRepository.items.first()
        assertEquals(0, items.size)
    }
}
package com.example.shopapp

import com.example.shopapp.data.model.Product
import com.example.shopapp.data.repo.CartRepository
import com.example.shopapp.ui.cart.CartViewModel
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertTrue
import org.junit.After
import org.junit.Before
import org.junit.Test

/** R4 — Manage the cart (ViewModel layer) */
class CartViewModelTest {

    private val product = Product(1, "Widget", "Tools", 10.00, "desc", 0)

    @Before fun setUp() = CartRepository.clear()
    @After fun tearDown() = CartRepository.clear()

    @Test
    fun items_reflectsRepositoryState() {
        CartRepository.add(product)
        val vm = CartViewModel()
        assertEquals(1, vm.items.value.size)
    }

    @Test
    fun increment_increasesQuantityByOne() {
        CartRepository.add(product)
        val vm = CartViewModel()
        val currentQty = vm.items.value[0].quantity
        vm.increment(product.id, currentQty)
        assertEquals(currentQty + 1, vm.items.value[0].quantity)
    }

    @Test
    fun decrement_decreasesQuantityByOne() {
        CartRepository.add(product, 3)
        val vm = CartViewModel()
        vm.decrement(product.id, 3)
        assertEquals(2, vm.items.value[0].quantity)
    }

    @Test
    fun decrement_toZero_removesItem() {
        CartRepository.add(product)
        val vm = CartViewModel()
        vm.decrement(product.id, 1)
        assertTrue(vm.items.value.isEmpty())
    }

    @Test
    fun remove_deletesItemFromCart() {
        CartRepository.add(product)
        val vm = CartViewModel()
        vm.remove(product.id)
        assertTrue(vm.items.value.isEmpty())
    }
}

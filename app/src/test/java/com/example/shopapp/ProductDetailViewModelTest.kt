package com.example.shopapp

import com.example.shopapp.data.repo.CartRepository
import com.example.shopapp.ui.detail.ProductDetailViewModel
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertNotNull
import junit.framework.TestCase.assertNull
import junit.framework.TestCase.assertTrue
import org.junit.After
import org.junit.Before
import org.junit.Test

/** R2 — View product detail */
class ProductDetailViewModelTest {

    @Before fun setUp() = CartRepository.clear()
    @After fun tearDown() = CartRepository.clear()

    @Test
    fun product_knownId_isNotNull() {
        val vm = ProductDetailViewModel(1)
        assertNotNull(vm.product)
        assertEquals(1, vm.product!!.id)
    }

    @Test
    fun product_unknownId_isNull() {
        val vm = ProductDetailViewModel(999)
        assertNull(vm.product)
    }

    @Test
    fun quantity_initialValue_isOne() {
        val vm = ProductDetailViewModel(1)
        assertEquals(1, vm.quantity.value)
    }

    @Test
    fun increment_increasesQuantity() {
        val vm = ProductDetailViewModel(1)
        vm.increment()
        assertEquals(2, vm.quantity.value)
    }

    @Test
    fun decrement_decreasesQuantity() {
        val vm = ProductDetailViewModel(1)
        vm.increment()
        vm.decrement()
        assertEquals(1, vm.quantity.value)
    }

    @Test
    fun decrement_atOne_doesNotGoBelowOne() {
        val vm = ProductDetailViewModel(1)
        vm.decrement()
        assertEquals(1, vm.quantity.value)
    }

    @Test
    fun addToCart_addsProductWithCurrentQuantity() {
        val vm = ProductDetailViewModel(1)
        vm.increment()
        vm.increment()
        vm.addToCart()
        val items = CartRepository.items.value
        assertEquals(1, items.size)
        assertEquals(1, items[0].product.id)
        assertEquals(3, items[0].quantity)
    }

    @Test
    fun addToCart_unknownProduct_doesNothing() {
        val vm = ProductDetailViewModel(999)
        vm.addToCart()
        assertTrue(CartRepository.items.value.isEmpty())
    }
}

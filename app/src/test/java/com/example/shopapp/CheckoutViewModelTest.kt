package com.example.shopapp

import com.example.shopapp.data.repo.CartRepository
import com.example.shopapp.data.repo.ProductRepository
import com.example.shopapp.ui.checkout.CheckoutViewModel
import org.junit.After
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class CheckoutViewModelTest {

    @Before fun setup() = CartRepository.clear()
    @After fun teardown() = CartRepository.clear()

    @Test
    fun placeOrder_blankFields_returnsNull() {
        val vm = CheckoutViewModel()
        assertNull(vm.placeOrder())
        assertNotNull(vm.uiState.value.nameError)
        assertNotNull(vm.uiState.value.addressError)
    }

    @Test
    fun placeOrder_validFields_returnsOrderAndClearsCart() {
        CartRepository.add(ProductRepository.getById(1)!!, 2)
        val vm = CheckoutViewModel()
        vm.onNameChange("Kunal")
        vm.onAddressChange("1 Test Street")
        val order = vm.placeOrder()
        assertNotNull(order)
        assertNotNull(vm.uiState.value.orderNumber)
        assertNull(vm.uiState.value.nameError)
        assertTrue(CartRepository.items.value.isEmpty())
    }
}

package com.example.shopapp

import com.example.shopapp.data.model.Product
import com.example.shopapp.data.repo.CartRepository
import com.example.shopapp.ui.checkout.CheckoutViewModel
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertNotNull
import junit.framework.TestCase.assertNull
import junit.framework.TestCase.assertTrue
import org.junit.After
import org.junit.Before
import org.junit.Test

/** R5 — Check out */
class CheckoutViewModelTest {

    @Before
    fun setUp() {
        CartRepository.clear()
        CartRepository.add(Product(1, "Widget", "Tools", 10.00, "desc", 0))
    }

    @After fun tearDown() = CartRepository.clear()

    @Test
    fun initialState_fieldsAndErrorsAreEmpty() {
        val vm = CheckoutViewModel()
        val state = vm.uiState.value
        assertEquals("", state.name)
        assertEquals("", state.address)
        assertNull(state.nameError)
        assertNull(state.addressError)
        assertNull(state.orderNumber)
    }

    @Test
    fun onNameChange_updatesNameAndClearsError() {
        val vm = CheckoutViewModel()
        vm.placeOrder()
        vm.onNameChange("Alice")
        assertNull(vm.uiState.value.nameError)
        assertEquals("Alice", vm.uiState.value.name)
    }

    @Test
    fun onAddressChange_updatesAddressAndClearsError() {
        val vm = CheckoutViewModel()
        vm.placeOrder()
        vm.onAddressChange("123 Main St")
        assertNull(vm.uiState.value.addressError)
        assertEquals("123 Main St", vm.uiState.value.address)
    }

    @Test
    fun placeOrder_blankName_setsNameError() {
        val vm = CheckoutViewModel()
        vm.onAddressChange("123 Main St")
        val result = vm.placeOrder()
        assertNull(result)
        assertNotNull(vm.uiState.value.nameError)
    }

    @Test
    fun placeOrder_blankAddress_setsAddressError() {
        val vm = CheckoutViewModel()
        vm.onNameChange("Alice")
        val result = vm.placeOrder()
        assertNull(result)
        assertNotNull(vm.uiState.value.addressError)
    }

    @Test
    fun placeOrder_bothBlank_setsBothErrors() {
        val vm = CheckoutViewModel()
        vm.placeOrder()
        assertNotNull(vm.uiState.value.nameError)
        assertNotNull(vm.uiState.value.addressError)
    }

    @Test
    fun placeOrder_validInput_returnsOrderNumber() {
        val vm = CheckoutViewModel()
        vm.onNameChange("Alice")
        vm.onAddressChange("123 Main St")
        val orderNumber = vm.placeOrder()
        assertNotNull(orderNumber)
        assertTrue(orderNumber!!.startsWith("ORD-"))
    }

    @Test
    fun placeOrder_success_setsOrderNumberInState() {
        val vm = CheckoutViewModel()
        vm.onNameChange("Alice")
        vm.onAddressChange("123 Main St")
        val orderNumber = vm.placeOrder()
        assertEquals(orderNumber, vm.uiState.value.orderNumber)
    }

    @Test
    fun placeOrder_success_clearsCart() {
        val vm = CheckoutViewModel()
        vm.onNameChange("Alice")
        vm.onAddressChange("123 Main St")
        vm.placeOrder()
        assertTrue(CartRepository.items.value.isEmpty())
    }

    @Test
    fun placeOrder_orderNumberMatchesPattern() {
        val vm = CheckoutViewModel()
        vm.onNameChange("Alice")
        vm.onAddressChange("123 Main St")
        val orderNumber = vm.placeOrder()!!
        assertTrue("Order number format", Regex("^ORD-\\d{6}$").matches(orderNumber))
    }
}

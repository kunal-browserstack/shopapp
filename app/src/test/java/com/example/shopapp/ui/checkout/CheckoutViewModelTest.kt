package com.example.shopapp.ui.checkout

import com.example.shopapp.data.repo.CartRepository
import com.example.shopapp.data.repo.ProductRepository
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * Unit tests for [CheckoutViewModel] — field validation, order placement, and the
 * cart-clears-on-success behavior (PRD R5 checkout, R6 confirmation).
 */
class CheckoutViewModelTest {

    @Before
    fun reset() = CartRepository.clear()

    @After
    fun tearDown() = CartRepository.clear()

    @Test
    fun placeOrder_blankFields_setsBothErrorsAndReturnsNull() {
        val viewModel = CheckoutViewModel()

        val result = viewModel.placeOrder()

        assertNull(result)
        val state = viewModel.uiState.value
        assertEquals("Name is required", state.nameError)
        assertEquals("Address is required", state.addressError)
        assertNull(state.orderNumber)
    }

    @Test
    fun placeOrder_blankName_onlyNameError() {
        val viewModel = CheckoutViewModel()
        viewModel.onAddressChange("221B Baker Street")

        assertNull(viewModel.placeOrder())
        assertEquals("Name is required", viewModel.uiState.value.nameError)
        assertNull(viewModel.uiState.value.addressError)
    }

    @Test
    fun placeOrder_whitespaceOnlyName_isInvalid() {
        val viewModel = CheckoutViewModel()
        viewModel.onNameChange("   ")
        viewModel.onAddressChange("221B Baker Street")

        assertNull(viewModel.placeOrder())
        assertEquals("Name is required", viewModel.uiState.value.nameError)
    }

    @Test
    fun onNameChange_clearsExistingNameError() {
        val viewModel = CheckoutViewModel()
        viewModel.placeOrder() // sets nameError

        viewModel.onNameChange("Ada")

        assertNull(viewModel.uiState.value.nameError)
    }

    @Test
    fun placeOrder_validFields_returnsOrderNumberInExpectedFormat() {
        val viewModel = CheckoutViewModel()
        viewModel.onNameChange("Ada Lovelace")
        viewModel.onAddressChange("221B Baker Street")

        val result = viewModel.placeOrder()

        assertNotNull(result)
        assertTrue("order number was $result", result!!.matches(Regex("ORD-\\d{6}")))
        assertEquals(result, viewModel.uiState.value.orderNumber)
        assertNull(viewModel.uiState.value.nameError)
        assertNull(viewModel.uiState.value.addressError)
    }

    @Test
    fun placeOrder_success_clearsCart() {
        CartRepository.add(ProductRepository.getById(1)!!, 2)
        val viewModel = CheckoutViewModel()
        viewModel.onNameChange("Ada Lovelace")
        viewModel.onAddressChange("221B Baker Street")

        viewModel.placeOrder()

        assertTrue(CartRepository.items.value.isEmpty())
    }

    @Test
    fun placeOrder_failure_doesNotClearCart() {
        CartRepository.add(ProductRepository.getById(1)!!, 1)
        val viewModel = CheckoutViewModel()

        viewModel.placeOrder() // invalid, blank fields

        assertEquals(1, CartRepository.items.value.size)
    }
}

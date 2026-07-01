package com.example.shopapp.ui.checkout

import com.example.shopapp.data.model.Product
import com.example.shopapp.data.repo.CartRepository
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/** Unit test for [CheckoutViewModel]. Covers PRD R5 (checkout + validation) and R6 (order placed). */
class CheckoutViewModelTest {

    @Before
    fun setUp() = CartRepository.clear()

    @After
    fun tearDown() = CartRepository.clear()

    @Test
    fun onNameChange_updatesNameAndClearsError() {
        val viewModel = CheckoutViewModel()
        viewModel.placeOrder() // triggers nameError
        viewModel.onNameChange("Ada")
        val state = viewModel.uiState.value
        assertEquals("Ada", state.name)
        assertNull(state.nameError)
    }

    @Test
    fun onAddressChange_updatesAddressAndClearsError() {
        val viewModel = CheckoutViewModel()
        viewModel.placeOrder() // triggers addressError
        viewModel.onAddressChange("1 Infinite Loop")
        val state = viewModel.uiState.value
        assertEquals("1 Infinite Loop", state.address)
        assertNull(state.addressError)
    }

    @Test
    fun placeOrder_blankName_returnsNullWithError() {
        val viewModel = CheckoutViewModel()
        viewModel.onAddressChange("1 Infinite Loop")
        val order = viewModel.placeOrder()
        assertNull(order)
        assertEquals("Name is required", viewModel.uiState.value.nameError)
        assertNull(viewModel.uiState.value.addressError)
    }

    @Test
    fun placeOrder_blankAddress_returnsNullWithError() {
        val viewModel = CheckoutViewModel()
        viewModel.onNameChange("Ada")
        val order = viewModel.placeOrder()
        assertNull(order)
        assertEquals("Address is required", viewModel.uiState.value.addressError)
        assertNull(viewModel.uiState.value.nameError)
    }

    @Test
    fun placeOrder_bothBlank_returnsNullWithBothErrors() {
        val viewModel = CheckoutViewModel()
        assertNull(viewModel.placeOrder())
        val state = viewModel.uiState.value
        assertEquals("Name is required", state.nameError)
        assertEquals("Address is required", state.addressError)
    }

    @Test
    fun placeOrder_valid_producesOrderNumber_clearsCart_andSetsState() {
        CartRepository.add(Product(1, "Aurora", "Audio", 129.99, "desc", 0), 1)
        val viewModel = CheckoutViewModel()
        viewModel.onNameChange("Ada")
        viewModel.onAddressChange("1 Infinite Loop")

        val order = viewModel.placeOrder()

        assertNotNull(order)
        assertTrue("order number format ORD-######", order!!.matches(Regex("ORD-\\d{6}")))
        assertEquals(order, viewModel.uiState.value.orderNumber)
        assertTrue("cart cleared on success", CartRepository.items.value.isEmpty())
    }
}

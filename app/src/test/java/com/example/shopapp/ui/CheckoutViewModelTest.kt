package com.example.shopapp.ui

import com.example.shopapp.data.repo.CartRepository
import com.example.shopapp.data.repo.ProductRepository
import com.example.shopapp.ui.checkout.CheckoutViewModel
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class CheckoutViewModelTest {

    private lateinit var viewModel: CheckoutViewModel

    @Before
    fun setUp() {
        CartRepository.clear()
        viewModel = CheckoutViewModel()
    }

    @After fun tearDown() = CartRepository.clear()

    @Test
    fun `placeOrder with blank fields returns null and sets both errors`() {
        assertNull(viewModel.placeOrder())
        val state = viewModel.uiState.value
        assertEquals("Name is required", state.nameError)
        assertEquals("Address is required", state.addressError)
    }

    @Test
    fun `placeOrder with blank address only sets address error`() {
        viewModel.onNameChange("Ada Lovelace")
        assertNull(viewModel.placeOrder())
        val state = viewModel.uiState.value
        assertNull(state.nameError)
        assertEquals("Address is required", state.addressError)
    }

    @Test
    fun `typing clears field error`() {
        viewModel.placeOrder()
        viewModel.onNameChange("A")
        assertNull(viewModel.uiState.value.nameError)
        viewModel.onAddressChange("B")
        assertNull(viewModel.uiState.value.addressError)
    }

    @Test
    fun `placeOrder success returns order number, sets state and clears cart`() {
        CartRepository.add(ProductRepository.products[0], 2)
        viewModel.onNameChange("Ada Lovelace")
        viewModel.onAddressChange("1 Analytical St")

        val orderNumber = viewModel.placeOrder()

        assertNotNull(orderNumber)
        assertTrue(orderNumber!!.matches(Regex("ORD-\\d{6}")))
        assertEquals(orderNumber, viewModel.uiState.value.orderNumber)
        assertTrue(CartRepository.items.value.isEmpty())
    }

    @Test
    fun `failed placeOrder does not clear cart`() {
        CartRepository.add(ProductRepository.products[0], 1)
        assertNull(viewModel.placeOrder())
        assertEquals(1, CartRepository.items.value.size)
    }
}

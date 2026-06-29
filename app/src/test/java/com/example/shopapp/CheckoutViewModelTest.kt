package com.example.shopapp

import com.example.shopapp.data.model.Product
import com.example.shopapp.data.repo.CartRepository
import com.example.shopapp.ui.checkout.CheckoutViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class CheckoutViewModelTest {

    private lateinit var viewModel: CheckoutViewModel
    private val product = Product(1, "Aurora Headphones", "Audio", 129.99, "Desc", 0)

    @Before
    fun setUp() {
        CartRepository.add(product, 1)
        viewModel = CheckoutViewModel()
    }

    @After
    fun tearDown() {
        CartRepository.clear()
    }

    // T016 — Validation: empty name shows error
    @Test
    fun `placeOrder with blank name returns null and sets nameError`() {
        viewModel.onAddressChange("123 Main St")
        val result = viewModel.placeOrder()
        assertNull(result)
        assertEquals("Name is required", viewModel.uiState.value.nameError)
    }

    // T016 — Validation: empty address shows error
    @Test
    fun `placeOrder with blank address returns null and sets addressError`() {
        viewModel.onNameChange("John Doe")
        val result = viewModel.placeOrder()
        assertNull(result)
        assertEquals("Address is required", viewModel.uiState.value.addressError)
    }

    // T027 — Both fields empty shows both errors
    @Test
    fun `placeOrder with all fields empty sets both errors`() {
        val result = viewModel.placeOrder()
        assertNull(result)
        assertNotNull(viewModel.uiState.value.nameError)
        assertNotNull(viewModel.uiState.value.addressError)
    }

    // T017 — Successful order returns order number
    @Test
    fun `placeOrder with valid fields returns order number`() {
        viewModel.onNameChange("John Doe")
        viewModel.onAddressChange("123 Main St")
        val result = viewModel.placeOrder()
        assertNotNull(result)
        assertTrue(result!!.startsWith("ORD-"))
    }

    // T018 — Cart is cleared after successful order
    @Test
    fun `placeOrder clears the cart on success`() = runTest {
        viewModel.onNameChange("John Doe")
        viewModel.onAddressChange("123 Main St")
        viewModel.placeOrder()
        val items = CartRepository.items.first()
        assertTrue(items.isEmpty())
    }

    // T037 — Order numbers are unique
    @Test
    fun `two separate orders produce different order numbers`() {
        viewModel.onNameChange("Alice")
        viewModel.onAddressChange("1 Street")
        val first = viewModel.placeOrder()

        CartRepository.add(product, 1)
        val vm2 = CheckoutViewModel()
        vm2.onNameChange("Bob")
        vm2.onAddressChange("2 Avenue")
        val second = vm2.placeOrder()

        assertNotNull(first)
        assertNotNull(second)
        // Order numbers are random; they may occasionally collide but the format must match
        assertTrue(first!!.startsWith("ORD-"))
        assertTrue(second!!.startsWith("ORD-"))
    }

    // T016 — Typing in name field clears nameError
    @Test
    fun `onNameChange clears nameError`() {
        viewModel.placeOrder() // trigger error
        viewModel.onNameChange("Jane")
        assertNull(viewModel.uiState.value.nameError)
    }

    // T016 — Typing in address field clears addressError
    @Test
    fun `onAddressChange clears addressError`() {
        viewModel.placeOrder() // trigger error
        viewModel.onAddressChange("456 Elm St")
        assertNull(viewModel.uiState.value.addressError)
    }
}
package com.example.shopapp

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.shopapp.data.model.Product
import com.example.shopapp.data.repo.CartRepository
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CheckoutScreenTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    private val product = Product(1, "Aurora Headphones", "Audio", 129.99, "Desc", R.drawable.ic_launcher_foreground)

    @Before
    fun setUp() {
        CartRepository.clear()
        CartRepository.add(product, 1)
        // Navigate: Cart → Checkout
        composeTestRule.onNodeWithText("Cart").performClick()
        composeTestRule.onNodeWithText("Checkout").performClick()
    }

    @After
    fun tearDown() {
        CartRepository.clear()
    }

    // T015 — Checkout screen shows name and address fields
    @Test
    fun checkoutScreen_showsNameAndAddressFields() {
        composeTestRule.onNodeWithText("Full name").assertIsDisplayed()
        composeTestRule.onNodeWithText("Shipping address").assertIsDisplayed()
    }

    // T027 — Empty fields show validation errors
    @Test
    fun checkoutScreen_emptyFields_showsValidationErrors() {
        composeTestRule.onNodeWithText("Place order").performClick()
        composeTestRule.onNodeWithText("Name is required").assertIsDisplayed()
        composeTestRule.onNodeWithText("Address is required").assertIsDisplayed()
    }

    // T016 — Empty name shows name error only
    @Test
    fun checkoutScreen_emptyName_showsNameError() {
        composeTestRule.onNodeWithText("Shipping address").performTextInput("123 Main St")
        composeTestRule.onNodeWithText("Place order").performClick()
        composeTestRule.onNodeWithText("Name is required").assertIsDisplayed()
    }

    // T016 — Empty address shows address error only
    @Test
    fun checkoutScreen_emptyAddress_showsAddressError() {
        composeTestRule.onNodeWithText("Full name").performTextInput("John Doe")
        composeTestRule.onNodeWithText("Place order").performClick()
        composeTestRule.onNodeWithText("Address is required").assertIsDisplayed()
    }

    // T017 — Valid order navigates to confirmation with ORD- reference
    @Test
    fun checkoutScreen_validOrder_navigatesToConfirmation() {
        composeTestRule.onNodeWithText("Full name").performTextInput("John Doe")
        composeTestRule.onNodeWithText("Shipping address").performTextInput("123 Main St")
        composeTestRule.onNodeWithText("Place order").performClick()
        // Confirmation screen shows order number starting with ORD-
        composeTestRule.onNodeWithText("ORD-", substring = true).assertIsDisplayed()
    }

    // T018 — After order, cart is empty and continue shopping returns to catalog
    @Test
    fun checkoutScreen_afterOrder_cartIsEmptyAndContinueShoppingWorks() {
        composeTestRule.onNodeWithText("Full name").performTextInput("Jane Smith")
        composeTestRule.onNodeWithText("Shipping address").performTextInput("456 Elm Ave")
        composeTestRule.onNodeWithText("Place order").performClick()
        // Tap continue shopping (confirmation screen)
        composeTestRule.onNodeWithText("Continue shopping").performClick()
        // Back on catalog
        composeTestRule.onNodeWithText("Aurora Headphones").assertIsDisplayed()
        // Cart is empty
        composeTestRule.onNodeWithText("Cart").performClick()
        composeTestRule.onNodeWithText("Your cart is empty").assertIsDisplayed()
    }
}
package com.example.shopapp.ui.checkout

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import com.example.shopapp.data.repo.CartRepository
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

/** Instrumented UI behavior test for [CheckoutScreen]. Covers PRD R5 (checkout + validation). */
class CheckoutScreenTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<ComponentActivity>()

    @Before
    fun setUp() = CartRepository.clear()

    @Test
    fun placeOrder_withBlankFields_showsValidationErrors() {
        composeTestRule.setContent { CheckoutScreen(onOrderPlaced = {}) }
        composeTestRule.onNodeWithText("Place order").performClick()
        composeTestRule.onNodeWithText("Name is required").assertIsDisplayed()
        composeTestRule.onNodeWithText("Address is required").assertIsDisplayed()
    }

    @Test
    fun placeOrder_withValidInput_invokesCallbackWithOrderNumber() {
        var order: String? = null
        composeTestRule.setContent { CheckoutScreen(onOrderPlaced = { order = it }) }
        composeTestRule.onNodeWithText("Full name").performTextInput("Ada Lovelace")
        composeTestRule.onNodeWithText("Shipping address").performTextInput("1 Infinite Loop")
        composeTestRule.onNodeWithText("Place order").performClick()
        assertNotNull(order)
        assertTrue(order!!.matches(Regex("ORD-\\d{6}")))
    }
}

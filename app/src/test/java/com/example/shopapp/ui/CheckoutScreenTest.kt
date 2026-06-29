package com.example.shopapp.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.shopapp.data.model.Product
import com.example.shopapp.data.repo.CartRepository
import com.example.shopapp.ui.checkout.CheckoutScreen
import com.example.shopapp.ui.checkout.CheckoutViewModel
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/** R5 — Check out */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [34])
class CheckoutScreenTest {

    @Before
    fun setUp() {
        CartRepository.clear()
        CartRepository.add(Product(1, "Widget", "Tools", 10.00, "desc", 0))
    }

    @After fun tearDown() = CartRepository.clear()

    @get:Rule
    val composeTestRule = createAndroidComposeRule<androidx.activity.ComponentActivity>()

    @Test
    fun placeOrderButton_renderedOnScreen() {
        composeTestRule.setContent {
            CheckoutScreen(viewModel = CheckoutViewModel(), onOrderPlaced = {})
        }
        composeTestRule.onNodeWithText("Place order").assertIsDisplayed()
    }

    @Test
    fun placeOrder_emptyFields_showsValidationErrors() {
        composeTestRule.setContent {
            CheckoutScreen(viewModel = CheckoutViewModel(), onOrderPlaced = {})
        }
        composeTestRule.onNodeWithText("Place order").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Name is required").assertIsDisplayed()
        composeTestRule.onNodeWithText("Address is required").assertIsDisplayed()
    }

    @Test
    fun placeOrder_validInput_invokesCallback() {
        var orderPlaced = false
        composeTestRule.setContent {
            CheckoutScreen(viewModel = CheckoutViewModel(), onOrderPlaced = { orderPlaced = true })
        }
        composeTestRule.onNodeWithText("Full name").performTextInput("Alice")
        composeTestRule.onNodeWithText("Shipping address").performTextInput("123 Main St")
        composeTestRule.onNodeWithText("Place order").performClick()
        composeTestRule.waitForIdle()
        assert(orderPlaced) { "onOrderPlaced callback was not invoked" }
    }
}

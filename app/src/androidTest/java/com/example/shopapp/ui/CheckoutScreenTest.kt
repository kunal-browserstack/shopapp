package com.example.shopapp.ui

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.shopapp.data.repo.CartRepository
import com.example.shopapp.theme.ShopAppTheme
import com.example.shopapp.ui.checkout.CheckoutScreen
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CheckoutScreenTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Before fun setUp() = CartRepository.clear()
    @After fun tearDown() = CartRepository.clear()

    private fun launch(onOrderPlaced: (String) -> Unit = {}) {
        composeRule.setContent { ShopAppTheme { CheckoutScreen(onOrderPlaced = onOrderPlaced) } }
    }

    @Test
    fun blankSubmitShowsFieldErrors() {
        launch()
        composeRule.onNodeWithText("Place order").performClick()
        composeRule.onNodeWithText("Name is required").assertIsDisplayed()
        composeRule.onNodeWithText("Address is required").assertIsDisplayed()
    }

    @Test
    fun typingClearsError() {
        launch()
        composeRule.onNodeWithText("Place order").performClick()
        composeRule.onNodeWithText("Full name").performTextInput("Ada")
        composeRule.onNodeWithText("Name is required").assertDoesNotExist()
        composeRule.onNodeWithText("Address is required").assertIsDisplayed()
    }

    @Test
    fun validSubmitReportsOrderNumber() {
        var orderNumber: String? = null
        launch(onOrderPlaced = { orderNumber = it })
        composeRule.onNodeWithText("Full name").performTextInput("Ada Lovelace")
        composeRule.onNodeWithText("Shipping address").performTextInput("1 Analytical St")
        composeRule.onNodeWithText("Place order").performClick()
        assertTrue(orderNumber != null && orderNumber!!.matches(Regex("ORD-\\d{6}")))
    }
}

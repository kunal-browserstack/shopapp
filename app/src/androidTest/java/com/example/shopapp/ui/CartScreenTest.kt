package com.example.shopapp.ui

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.shopapp.data.repo.CartRepository
import com.example.shopapp.data.repo.ProductRepository
import com.example.shopapp.theme.ShopAppTheme
import com.example.shopapp.ui.cart.CartScreen
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CartScreenTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    private val headphones = ProductRepository.products[0] // 129.99

    @Before fun setUp() = CartRepository.clear()
    @After fun tearDown() = CartRepository.clear()

    private fun launch(onCheckout: () -> Unit = {}) {
        composeRule.setContent { ShopAppTheme { CartScreen(onCheckout = onCheckout) } }
    }

    @Test
    fun emptyCartShowsEmptyStateWithoutCheckout() {
        launch()
        composeRule.onNodeWithText("Your cart is empty").assertIsDisplayed()
        composeRule.onNodeWithText("Checkout").assertDoesNotExist()
    }

    @Test
    fun showsItemQuantityAndRunningTotal() {
        CartRepository.add(headphones, 2)
        launch()
        composeRule.onNodeWithText("Aurora Headphones").assertIsDisplayed()
        composeRule.onNodeWithText("2").assertIsDisplayed()
        composeRule.onNodeWithText("Total: $259.98").assertIsDisplayed()
    }

    @Test
    fun incrementAndDecrementUpdateQuantityAndTotal() {
        CartRepository.add(headphones, 1)
        launch()
        composeRule.onNodeWithText("+").performClick()
        composeRule.onNodeWithText("Total: $259.98").assertIsDisplayed()
        composeRule.onNodeWithText("-").performClick()
        composeRule.onNodeWithText("Total: $129.99").assertIsDisplayed()
    }

    @Test
    fun decrementToZeroEmptiesCart() {
        CartRepository.add(headphones, 1)
        launch()
        composeRule.onNodeWithText("-").performClick()
        composeRule.onNodeWithText("Your cart is empty").assertIsDisplayed()
    }

    @Test
    fun removeDeletesItem() {
        CartRepository.add(headphones, 3)
        launch()
        composeRule.onNodeWithText("Remove").performClick()
        composeRule.onNodeWithText("Your cart is empty").assertIsDisplayed()
    }

    @Test
    fun checkoutButtonFiresCallback() {
        CartRepository.add(headphones, 1)
        var checkedOut = false
        launch(onCheckout = { checkedOut = true })
        composeRule.onNodeWithText("Checkout").performClick()
        assertTrue(checkedOut)
    }
}

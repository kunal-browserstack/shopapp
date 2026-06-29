package com.example.shopapp

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.shopapp.data.repo.CartRepository
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class EndToEndFunnelTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Before
    fun setUp() {
        CartRepository.clear()
    }

    @After
    fun tearDown() {
        CartRepository.clear()
    }

    // T023 — Full browse-to-confirmation funnel
    @Test
    fun fullFunnel_browseToOrderConfirmation() {
        // 1. Catalog is shown on launch
        composeTestRule.onNodeWithText("Aurora Headphones").assertIsDisplayed()

        // 2. Tap product → detail
        composeTestRule.onNodeWithText("Aurora Headphones").performClick()
        composeTestRule.onNodeWithText("Add to cart").assertIsDisplayed()

        // 3. Add to cart
        composeTestRule.onNodeWithText("Add to cart").performClick()
        composeTestRule.onNodeWithText("Added to cart").assertIsDisplayed()

        // 4. Navigate to cart
        composeTestRule.onNodeWithText("Cart").performClick()
        composeTestRule.onNodeWithText("Aurora Headphones").assertIsDisplayed()
        composeTestRule.onNodeWithText("Total: $129.99").assertIsDisplayed()

        // 5. Checkout
        composeTestRule.onNodeWithText("Checkout").performClick()
        composeTestRule.onNodeWithText("Full name").performTextInput("John Doe")
        composeTestRule.onNodeWithText("Shipping address").performTextInput("123 Main St")
        composeTestRule.onNodeWithText("Place order").performClick()

        // 6. Confirmation with order reference
        composeTestRule.onNodeWithText("ORD-", substring = true).assertIsDisplayed()

        // 7. Continue shopping → catalog, cart empty
        composeTestRule.onNodeWithText("Continue shopping").performClick()
        composeTestRule.onNodeWithText("Aurora Headphones").assertIsDisplayed()
        composeTestRule.onNodeWithText("Cart").performClick()
        composeTestRule.onNodeWithText("Your cart is empty").assertIsDisplayed()
    }

    // T024 — Search-to-purchase funnel
    @Test
    fun fullFunnel_searchToOrderConfirmation() {
        // 1. Navigate to search
        composeTestRule.onNodeWithText("Search").performClick()
        composeTestRule.onNodeWithText("Search products").performTextInput("Earbuds")

        // 2. Tap result
        composeTestRule.onNodeWithText("Pulse Earbuds").performClick()
        composeTestRule.onNodeWithText("Add to cart").performClick()

        // 3. Cart → Checkout → Confirm
        composeTestRule.onNodeWithText("Cart").performClick()
        composeTestRule.onNodeWithText("Checkout").performClick()
        composeTestRule.onNodeWithText("Full name").performTextInput("Alice")
        composeTestRule.onNodeWithText("Shipping address").performTextInput("789 Oak Rd")
        composeTestRule.onNodeWithText("Place order").performClick()
        composeTestRule.onNodeWithText("ORD-", substring = true).assertIsDisplayed()
    }

    // T025 — Multiple items in cart, all appear at checkout
    @Test
    fun fullFunnel_multipleItems_allAppearInCart() {
        // Add first product
        composeTestRule.onNodeWithText("Aurora Headphones").performClick()
        composeTestRule.onNodeWithText("Add to cart").performClick()
        composeTestRule.onNodeWithText("Cart").performClick()
        composeTestRule.onNodeWithText("Aurora Headphones").assertIsDisplayed()

        // Add second product
        composeTestRule.onNodeWithText("Home").performClick()
        composeTestRule.onNodeWithText("Pulse Earbuds").performClick()
        composeTestRule.onNodeWithText("Add to cart").performClick()
        composeTestRule.onNodeWithText("Cart").performClick()

        // Both items in cart
        composeTestRule.onNodeWithText("Aurora Headphones").assertIsDisplayed()
        composeTestRule.onNodeWithText("Pulse Earbuds").assertIsDisplayed()
    }

    // T026 — App does not crash through full funnel
    @Test
    fun fullFunnel_appRemainsStableThroughoutFlow() {
        composeTestRule.onNodeWithText("Aurora Headphones").assertIsDisplayed()
        composeTestRule.onNodeWithText("Aurora Headphones").performClick()
        composeTestRule.onNodeWithText("Add to cart").performClick()
        composeTestRule.onNodeWithText("Cart").performClick()
        composeTestRule.onNodeWithText("Checkout").performClick()
        composeTestRule.onNodeWithText("Full name").performTextInput("Test User")
        composeTestRule.onNodeWithText("Shipping address").performTextInput("1 Test Lane")
        composeTestRule.onNodeWithText("Place order").performClick()
        composeTestRule.onNodeWithText("ORD-", substring = true).assertIsDisplayed()
    }
}
package com.example.shopapp

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.shopapp.data.model.Product
import com.example.shopapp.data.repo.CartRepository
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CartScreenTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    private val productA = Product(1, "Aurora Headphones", "Audio", 129.99, "Desc A", R.drawable.ic_launcher_foreground)

    @Before
    fun setUp() {
        CartRepository.clear()
    }

    @After
    fun tearDown() {
        CartRepository.clear()
    }

    // T013 — Empty cart shows empty state text
    @Test
    fun cartScreen_emptyCart_showsEmptyState() {
        // Navigate to Cart tab
        composeTestRule.onNodeWithText("Cart").performClick()
        composeTestRule.onNodeWithText("Your cart is empty").assertIsDisplayed()
    }

    // T021 — Checkout button not shown when cart is empty
    @Test
    fun cartScreen_emptyCart_checkoutButtonNotVisible() {
        composeTestRule.onNodeWithText("Cart").performClick()
        composeTestRule.onNodeWithText("Checkout").assertDoesNotExist()
    }

    // T010 — Cart shows item name and quantity controls
    @Test
    fun cartScreen_withItem_showsProductNameAndControls() {
        CartRepository.add(productA, 2)
        composeTestRule.onNodeWithText("Cart").performClick()
        composeTestRule.onNodeWithText("Aurora Headphones").assertIsDisplayed()
        composeTestRule.onNodeWithText("2").assertIsDisplayed()
        composeTestRule.onNodeWithText("+").assertIsDisplayed()
        composeTestRule.onNodeWithText("-").assertIsDisplayed()
        composeTestRule.onNodeWithText("Remove").assertIsDisplayed()
    }

    // T012 — Running total is visible
    @Test
    fun cartScreen_withItem_showsRunningTotal() {
        CartRepository.add(productA, 1)
        composeTestRule.onNodeWithText("Cart").performClick()
        composeTestRule.onNodeWithText("Total: $129.99").assertIsDisplayed()
    }

    // T011 — Decrement to zero removes item and shows empty state
    @Test
    fun cartScreen_decrementToZero_removesItemAndShowsEmptyState() {
        CartRepository.add(productA, 1)
        composeTestRule.onNodeWithText("Cart").performClick()
        composeTestRule.onNodeWithText("-").performClick()
        composeTestRule.onNodeWithText("Your cart is empty").assertIsDisplayed()
    }

    // T034 — Remove button removes item
    @Test
    fun cartScreen_removeButton_removesItem() {
        CartRepository.add(productA, 2)
        composeTestRule.onNodeWithText("Cart").performClick()
        composeTestRule.onNodeWithText("Remove").performClick()
        composeTestRule.onNodeWithText("Your cart is empty").assertIsDisplayed()
    }

    // T014 — Cart tab accessible from home screen
    @Test
    fun bottomNav_cartTabNavigatesToCartScreen() {
        composeTestRule.onNodeWithText("Cart").performClick()
        // Cart screen is shown (empty state or items)
        composeTestRule.onNodeWithText("Your cart is empty").assertIsDisplayed()
    }
}
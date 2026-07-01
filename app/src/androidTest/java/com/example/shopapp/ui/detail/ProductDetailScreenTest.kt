package com.example.shopapp.ui.detail

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.example.shopapp.data.repo.CartRepository
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test

/** Instrumented UI behavior test for [ProductDetailScreen]. Covers PRD R2 (view detail, qty, add). */
class ProductDetailScreenTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<ComponentActivity>()

    @Before
    fun setUp() = CartRepository.clear()

    @Test
    fun showsProductDetails() {
        composeTestRule.setContent { ProductDetailScreen(productId = 1) }
        composeTestRule.onNodeWithText("Aurora Headphones").assertIsDisplayed()
        composeTestRule.onNodeWithText("$129.99").assertIsDisplayed()
        composeTestRule.onNodeWithText(
            "Over-ear wireless headphones with active noise cancelling.",
        ).assertIsDisplayed()
    }

    @Test
    fun quantitySelector_incrementsAndFloorsAtOne() {
        composeTestRule.setContent { ProductDetailScreen(productId = 1) }
        composeTestRule.onNodeWithText("1").assertIsDisplayed()
        composeTestRule.onNodeWithText("+").performClick()
        composeTestRule.onNodeWithText("2").assertIsDisplayed()
        // Decrement twice — must not drop below 1.
        composeTestRule.onNodeWithText("-").performClick()
        composeTestRule.onNodeWithText("-").performClick()
        composeTestRule.onNodeWithText("1").assertIsDisplayed()
    }

    @Test
    fun addToCart_showsSnackbarAndAddsItem() {
        composeTestRule.setContent { ProductDetailScreen(productId = 1) }
        composeTestRule.onNodeWithText("Add to cart").performClick()
        composeTestRule.waitUntil(timeoutMillis = 3_000) {
            composeTestRule.onAllNodesWithText("Added to cart").fetchSemanticsNodes().isNotEmpty()
        }
        assertEquals(1, CartRepository.items.value.size)
    }

    @Test
    fun unknownProduct_showsNotFound() {
        composeTestRule.setContent { ProductDetailScreen(productId = 9999) }
        composeTestRule.onNodeWithText("Product not found").assertIsDisplayed()
    }
}

package com.example.shopapp.ui

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.shopapp.data.repo.CartRepository
import com.example.shopapp.theme.ShopAppTheme
import com.example.shopapp.ui.detail.ProductDetailScreen
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ProductDetailScreenTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Before fun setUp() = CartRepository.clear()
    @After fun tearDown() = CartRepository.clear()

    private fun launch(productId: Int = 1) {
        composeRule.setContent { ShopAppTheme { ProductDetailScreen(productId = productId) } }
    }

    @Test
    fun showsNamePriceAndDescription() {
        launch()
        composeRule.onNodeWithText("Aurora Headphones").assertIsDisplayed()
        composeRule.onNodeWithText("$129.99").assertIsDisplayed()
        composeRule.onNodeWithText("Over-ear wireless headphones with active noise cancelling.")
            .assertIsDisplayed()
    }

    @Test
    fun unknownProductShowsNotFound() {
        launch(productId = 999)
        composeRule.onNodeWithText("Product not found").assertIsDisplayed()
        composeRule.onNodeWithText("Add to cart").assertDoesNotExist()
    }

    @Test
    fun quantityNeverDropsBelowOne() {
        launch()
        composeRule.onNodeWithText("-").performClick()
        composeRule.onNodeWithText("1").assertIsDisplayed()
    }

    @Test
    fun addToCartAddsSelectedQuantityAndShowsSnackbar() {
        launch()
        composeRule.onNodeWithText("+").performClick()
        composeRule.onNodeWithText("2").assertIsDisplayed()
        composeRule.onNodeWithText("Add to cart").performClick()
        composeRule.waitUntil(5_000) {
            composeRule.onAllNodesWithText("Added to cart").fetchSemanticsNodes().isNotEmpty()
        }
        val items = CartRepository.items.value
        assertEquals(1, items.size)
        assertEquals(2, items[0].quantity)
    }
}

package com.example.shopapp.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.shopapp.data.repo.CartRepository
import com.example.shopapp.data.repo.ProductRepository
import com.example.shopapp.ui.detail.ProductDetailScreen
import com.example.shopapp.ui.detail.ProductDetailViewModel
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/** R2 — View product detail */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [34])
class ProductDetailScreenTest {

    @Before fun setUp() = CartRepository.clear()
    @After fun tearDown() = CartRepository.clear()

    @get:Rule
    val composeTestRule = createAndroidComposeRule<androidx.activity.ComponentActivity>()

    private val product = ProductRepository.getById(1)!!

    @Test
    fun showsProductName() {
        composeTestRule.setContent {
            ProductDetailScreen(productId = product.id, viewModel = ProductDetailViewModel(product.id))
        }
        composeTestRule.onNodeWithText(product.name).assertIsDisplayed()
    }

    @Test
    fun showsProductPrice() {
        composeTestRule.setContent {
            ProductDetailScreen(productId = product.id, viewModel = ProductDetailViewModel(product.id))
        }
        composeTestRule.onNodeWithText("$%.2f".format(product.price), substring = true).assertIsDisplayed()
    }

    @Test
    fun showsProductDescription() {
        composeTestRule.setContent {
            ProductDetailScreen(productId = product.id, viewModel = ProductDetailViewModel(product.id))
        }
        composeTestRule.onNodeWithText(product.description, substring = true).assertIsDisplayed()
    }

    @Test
    fun incrementButton_increasesQuantityDisplay() {
        composeTestRule.setContent {
            ProductDetailScreen(productId = product.id, viewModel = ProductDetailViewModel(product.id))
        }
        composeTestRule.onNodeWithText("1").assertIsDisplayed()
        composeTestRule.onAllNodes(androidx.compose.ui.test.hasText("+")).onLast().performClick()
        composeTestRule.onNodeWithText("2").assertIsDisplayed()
    }

    @Test
    fun decrementButton_atOne_staysAtOne() {
        composeTestRule.setContent {
            ProductDetailScreen(productId = product.id, viewModel = ProductDetailViewModel(product.id))
        }
        composeTestRule.onAllNodes(androidx.compose.ui.test.hasText("-")).onLast().performClick()
        composeTestRule.onNodeWithText("1").assertIsDisplayed()
    }

    @Test
    fun addToCart_showsSnackbar() {
        composeTestRule.setContent {
            ProductDetailScreen(productId = product.id, viewModel = ProductDetailViewModel(product.id))
        }
        composeTestRule.onNodeWithText("Add to cart").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Added to cart", substring = true).assertIsDisplayed()
    }
}

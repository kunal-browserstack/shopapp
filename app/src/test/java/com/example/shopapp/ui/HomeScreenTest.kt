package com.example.shopapp.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollToNode
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.shopapp.data.repo.ProductRepository
import com.example.shopapp.ui.home.HomeScreen
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/** R1 — Browse catalog */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [34])
class HomeScreenTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<androidx.activity.ComponentActivity>()

    @Test
    fun grid_displaysFirstProduct() {
        val firstProduct = ProductRepository.products.first()
        composeTestRule.setContent {
            HomeScreen(onProductClick = {})
        }
        composeTestRule.onNodeWithText(firstProduct.name).assertIsDisplayed()
    }

    @Test
    fun grid_displaysAllProductNames() {
        composeTestRule.setContent {
            HomeScreen(onProductClick = {})
        }
        ProductRepository.products.forEach { product ->
            composeTestRule.onNodeWithTag("productGrid").performScrollToNode(hasText(product.name))
            composeTestRule.onNodeWithText(product.name).assertIsDisplayed()
        }
    }
}

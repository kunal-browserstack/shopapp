package com.example.shopapp.ui

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.shopapp.theme.ShopAppTheme
import com.example.shopapp.ui.home.HomeScreen
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class HomeScreenTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun showsProductsWithNameAndPrice() {
        composeRule.setContent { ShopAppTheme { HomeScreen(onProductClick = {}) } }
        composeRule.onNodeWithText("Aurora Headphones").assertIsDisplayed()
        composeRule.onNodeWithText("$129.99").assertIsDisplayed()
        composeRule.onNodeWithText("Pulse Earbuds").assertIsDisplayed()
    }

    @Test
    fun clickingProductReportsItsId() {
        var clickedId = -1
        composeRule.setContent { ShopAppTheme { HomeScreen(onProductClick = { clickedId = it }) } }
        composeRule.onNodeWithText("Aurora Headphones").performClick()
        assertEquals(1, clickedId)
    }
}

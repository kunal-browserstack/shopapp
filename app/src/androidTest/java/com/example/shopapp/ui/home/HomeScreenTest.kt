package com.example.shopapp.ui.home

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

/**
 * Instrumented UI behavior tests for HomeScreen — PRD R1 (browse the catalog).
 * Runs on an emulator/device.
 */
class HomeScreenTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun showsProductsFromCatalog() {
        composeRule.setContent { HomeScreen(onProductClick = {}) }

        composeRule.onNodeWithText("Aurora Headphones").assertIsDisplayed()
        composeRule.onNodeWithText("$129.99").assertIsDisplayed()
    }

    @Test
    fun tappingProduct_emitsProductId() {
        var clickedId = -1
        composeRule.setContent { HomeScreen(onProductClick = { clickedId = it }) }

        composeRule.onNodeWithText("Aurora Headphones").performClick()

        assertEquals(1, clickedId)
    }
}

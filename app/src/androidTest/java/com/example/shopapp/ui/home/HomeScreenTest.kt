package com.example.shopapp.ui.home

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

/** Instrumented UI behavior test for [HomeScreen]. Covers PRD R1 (browse the catalog). */
class HomeScreenTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun catalog_showsProducts() {
        composeTestRule.setContent { HomeScreen(onProductClick = {}) }
        composeTestRule.onNodeWithText("Aurora Headphones").assertIsDisplayed()
        composeTestRule.onNodeWithText("$129.99").assertIsDisplayed()
    }

    @Test
    fun tappingProduct_invokesCallbackWithId() {
        var clickedId = -1
        composeTestRule.setContent { HomeScreen(onProductClick = { clickedId = it }) }
        composeTestRule.onNodeWithText("Aurora Headphones").performClick()
        assertEquals(1, clickedId)
    }
}

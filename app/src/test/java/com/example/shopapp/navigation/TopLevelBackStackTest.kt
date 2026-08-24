package com.example.shopapp.navigation

import org.junit.Assert.assertEquals
import org.junit.Test

class TopLevelBackStackTest {

    @Test
    fun `starts with single root key`() {
        val stack = TopLevelBackStack("home")
        assertEquals(listOf("home"), stack.backStack.toList())
        assertEquals("home", stack.topLevelKey)
    }

    @Test
    fun `add pushes onto current tab`() {
        val stack = TopLevelBackStack("home")
        stack.add("detail")
        assertEquals(listOf("home", "detail"), stack.backStack.toList())
    }

    @Test
    fun `addTopLevel switches tab and appends its stack`() {
        val stack = TopLevelBackStack("home")
        stack.addTopLevel("cart")
        assertEquals("cart", stack.topLevelKey)
        assertEquals(listOf("home", "cart"), stack.backStack.toList())
    }

    @Test
    fun `revisiting a tab moves it to the top preserving its stack`() {
        val stack = TopLevelBackStack("home")
        stack.add("detail")
        stack.addTopLevel("cart")
        stack.addTopLevel("home")
        assertEquals("home", stack.topLevelKey)
        assertEquals(listOf("cart", "home", "detail"), stack.backStack.toList())
    }

    @Test
    fun `removeLast pops within current tab`() {
        val stack = TopLevelBackStack("home")
        stack.add("detail")
        stack.removeLast()
        assertEquals(listOf("home"), stack.backStack.toList())
        assertEquals("home", stack.topLevelKey)
    }

    @Test
    fun `removeLast at tab root pops whole tab and returns to previous tab`() {
        val stack = TopLevelBackStack("home")
        stack.addTopLevel("cart")
        stack.removeLast()
        assertEquals("home", stack.topLevelKey)
        assertEquals(listOf("home"), stack.backStack.toList())
    }

    @Test
    fun `removeLast at absolute root does not crash or empty the stack`() {
        val stack = TopLevelBackStack("home")
        stack.removeLast()
        stack.removeLast()
        assertEquals("home", stack.topLevelKey)
    }

    @Test
    fun `resetTo collapses everything to a single root`() {
        val stack = TopLevelBackStack("home")
        stack.add("detail")
        stack.addTopLevel("cart")
        stack.add("checkout")
        stack.resetTo("home")
        assertEquals(listOf("home"), stack.backStack.toList())
        assertEquals("home", stack.topLevelKey)
    }
}

package com.example.shopapp.navigation

import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Unit tests for [TopLevelBackStack] — the multi-tab back-stack that drives navigation.
 * Covers PRD R8 (predictable back handling, no dead ends) and the "continue shopping"
 * reset used after R6 (confirmation). Uses simple String keys instead of NavKeys.
 *
 * [TopLevelBackStack] uses Compose snapshot state, which runs on the plain JVM, so these
 * are local unit tests.
 */
class TopLevelBackStackTest {

    @Test
    fun initialState_containsOnlyStartKey() {
        val stack = TopLevelBackStack("home")
        assertEquals(listOf("home"), stack.backStack.toList())
        assertEquals("home", stack.topLevelKey)
    }

    @Test
    fun add_pushesOntoCurrentTab() {
        val stack = TopLevelBackStack("home")
        stack.add("detail")
        assertEquals(listOf("home", "detail"), stack.backStack.toList())
        assertEquals("home", stack.topLevelKey) // tab unchanged by a nested push
    }

    // NOTE: popping a *nested* destination exercises SnapshotStateList.removeLast(), which the
    // local JVM resolves to JDK 21 SequencedCollection.removeLast() (absent at runtime →
    // NoSuchMethodError). That path works on-device via core-library desugaring, so nested-back
    // popping is verified in the instrumented NavigationTest, not here.

    @Test
    fun addTopLevel_switchesTab() {
        val stack = TopLevelBackStack("home")
        stack.addTopLevel("search")
        assertEquals("search", stack.topLevelKey)
        assertEquals(listOf("home", "search"), stack.backStack.toList())
    }

    @Test
    fun addTopLevel_existingTab_reordersToEndAndPreservesItsStack() {
        val stack = TopLevelBackStack("home")
        stack.add("detail")        // home tab: [home, detail]
        stack.addTopLevel("search") // [home, detail, search]
        stack.addTopLevel("home")   // re-select home; home stack moves to end

        assertEquals("home", stack.topLevelKey)
        assertEquals(listOf("search", "home", "detail"), stack.backStack.toList())
    }

    @Test
    fun removeLast_atTabRoot_popsWholeTab_andSelectsPrevious() {
        val stack = TopLevelBackStack("home")
        stack.addTopLevel("search") // topLevelKey = search, stack [search] size 1
        stack.removeLast()          // pop the whole search tab

        assertEquals("home", stack.topLevelKey)
        assertEquals(listOf("home"), stack.backStack.toList())
    }

    @Test
    fun removeLast_atAbsoluteRoot_isSafeNoCrash() {
        val stack = TopLevelBackStack("home")
        // Only the root tab with a single entry — must not throw (R8: back never traps/crashes).
        stack.removeLast()
        assertEquals("home", stack.topLevelKey)
    }

    @Test
    fun resetTo_clearsAllStacksToSingleDestination() {
        val stack = TopLevelBackStack("home")
        stack.add("detail")
        stack.addTopLevel("search")
        stack.add("detail2")

        stack.resetTo("home")

        assertEquals("home", stack.topLevelKey)
        assertEquals(listOf("home"), stack.backStack.toList())
    }
}

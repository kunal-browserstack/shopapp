package com.example.shopapp

import com.example.shopapp.navigation.TopLevelBackStack
import junit.framework.TestCase.assertEquals
import org.junit.Test

/** R8 — Reliable navigation / no dead ends */
class TopLevelBackStackTest {

    private fun stack() = TopLevelBackStack("home")

    @Test
    fun initialState_singleItemOnBackStack() {
        val bs = stack()
        assertEquals(listOf("home"), bs.backStack.toList())
        assertEquals("home", bs.topLevelKey)
    }

    @Test
    fun addTopLevel_newTab_appendsToBackStack() {
        val bs = stack()
        bs.addTopLevel("search")
        assertEquals(listOf("home", "search"), bs.backStack.toList())
        assertEquals("search", bs.topLevelKey)
    }

    @Test
    fun addTopLevel_existingTab_movesToEnd() {
        val bs = stack()
        bs.addTopLevel("search")
        bs.addTopLevel("cart")
        bs.addTopLevel("search")
        val keys = bs.backStack.toList()
        assertEquals("search", keys.last())
        assertEquals("search", bs.topLevelKey)
    }

    @Test
    fun add_deepKey_pushedOntoActiveTabStack() {
        val bs = stack()
        bs.add("detail-1")
        assertEquals(listOf("home", "detail-1"), bs.backStack.toList())
    }

    @Test
    fun removeLast_fromDeepKey_returnsToTabRoot() {
        val bs = stack()
        bs.add("detail-1")
        bs.removeLast()
        assertEquals(listOf("home"), bs.backStack.toList())
        assertEquals("home", bs.topLevelKey)
    }

    @Test
    fun removeLast_atTabRoot_removesTab() {
        val bs = stack()
        bs.addTopLevel("search")
        bs.removeLast()
        assertEquals(listOf("home"), bs.backStack.toList())
        assertEquals("home", bs.topLevelKey)
    }

    @Test
    fun removeLast_atAbsoluteRoot_isNoOp() {
        val bs = stack()
        bs.removeLast()
        assertEquals(listOf("home"), bs.backStack.toList())
    }

    @Test
    fun resetTo_clearsAllTabsAndSetsNewRoot() {
        val bs = stack()
        bs.addTopLevel("search")
        bs.addTopLevel("cart")
        bs.add("detail-1")
        bs.resetTo("home")
        assertEquals(listOf("home"), bs.backStack.toList())
        assertEquals("home", bs.topLevelKey)
    }

    @Test
    fun addDeepThenSwitchTab_tabContextIsolated() {
        val bs = stack()
        bs.add("detail-1")
        bs.addTopLevel("search")
        assertEquals(listOf("home", "detail-1", "search"), bs.backStack.toList())
        assertEquals("search", bs.topLevelKey)
    }
}

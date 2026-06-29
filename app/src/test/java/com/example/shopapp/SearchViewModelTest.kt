package com.example.shopapp

import com.example.shopapp.ui.search.SearchViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SearchViewModelTest {

    @Test
    fun emptyQuery_hasNoResults() {
        val vm = SearchViewModel()
        vm.onQueryChange("")
        assertTrue(vm.uiState.value.results.isEmpty())
    }

    @Test
    fun categoryQuery_returnsMatches() {
        val vm = SearchViewModel()
        vm.onQueryChange("audio")
        assertEquals(3, vm.uiState.value.results.size)
        assertEquals("audio", vm.uiState.value.query)
    }

    @Test
    fun noMatch_returnsEmpty() {
        val vm = SearchViewModel()
        vm.onQueryChange("zzz")
        assertTrue(vm.uiState.value.results.isEmpty())
    }
}

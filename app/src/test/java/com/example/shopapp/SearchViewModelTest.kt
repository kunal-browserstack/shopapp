package com.example.shopapp

import com.example.shopapp.ui.search.SearchViewModel
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertTrue
import org.junit.Test

/** R3 — Search catalog */
class SearchViewModelTest {

    @Test
    fun initialState_emptyQueryAndResults() {
        val vm = SearchViewModel()
        assertEquals("", vm.uiState.value.query)
        assertTrue(vm.uiState.value.results.isEmpty())
    }

    @Test
    fun onQueryChange_updatesQuery() {
        val vm = SearchViewModel()
        vm.onQueryChange("Headphones")
        assertEquals("Headphones", vm.uiState.value.query)
    }

    @Test
    fun onQueryChange_matchingTerm_populatesResults() {
        val vm = SearchViewModel()
        vm.onQueryChange("Audio")
        assertTrue(vm.uiState.value.results.isNotEmpty())
    }

    @Test
    fun onQueryChange_noMatch_resultsEmpty() {
        val vm = SearchViewModel()
        vm.onQueryChange("xyznonexistent")
        assertTrue(vm.uiState.value.results.isEmpty())
    }

    @Test
    fun onQueryChange_emptyQuery_clearsResults() {
        val vm = SearchViewModel()
        vm.onQueryChange("Audio")
        vm.onQueryChange("")
        assertTrue(vm.uiState.value.results.isEmpty())
    }

    @Test
    fun onQueryChange_filtersByCategory() {
        val vm = SearchViewModel()
        vm.onQueryChange("Bags")
        assertTrue(vm.uiState.value.results.isNotEmpty())
        assertTrue(vm.uiState.value.results.all { it.category == "Bags" })
    }
}

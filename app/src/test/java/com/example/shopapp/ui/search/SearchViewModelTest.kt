package com.example.shopapp.ui.search

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Unit test for [SearchViewModel]. Covers PRD R3 (search the catalog). */
class SearchViewModelTest {

    @Test
    fun onQueryChange_updatesQueryAndResults() {
        val viewModel = SearchViewModel()
        viewModel.onQueryChange("aurora")
        val state = viewModel.uiState.value
        assertEquals("aurora", state.query)
        assertEquals(1, state.results.size)
        assertEquals("Aurora Headphones", state.results.first().name)
    }

    @Test
    fun onQueryChange_blankQuery_keepsResultsEmpty() {
        val viewModel = SearchViewModel()
        viewModel.onQueryChange("aurora")
        viewModel.onQueryChange("")
        val state = viewModel.uiState.value
        assertEquals("", state.query)
        assertTrue(state.results.isEmpty())
    }

    @Test
    fun onQueryChange_noMatch_producesEmptyResults() {
        val viewModel = SearchViewModel()
        viewModel.onQueryChange("nonexistent-xyz")
        assertTrue(viewModel.uiState.value.results.isEmpty())
    }
}

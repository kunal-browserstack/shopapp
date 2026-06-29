package com.example.shopapp.ui.search

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Unit tests for [SearchViewModel] — live filtering state for PRD R3 (search the catalog). */
class SearchViewModelTest {

    @Test
    fun initialState_isEmptyQueryWithNoResults() {
        val viewModel = SearchViewModel()
        assertEquals("", viewModel.uiState.value.query)
        assertTrue(viewModel.uiState.value.results.isEmpty())
    }

    @Test
    fun onQueryChange_storesQueryAndMatchingResults() {
        val viewModel = SearchViewModel()

        viewModel.onQueryChange("Audio")

        val state = viewModel.uiState.value
        assertEquals("Audio", state.query)
        assertEquals(3, state.results.size)
        assertTrue(state.results.all { it.category == "Audio" })
    }

    @Test
    fun onQueryChange_noMatch_keepsQueryButEmptiesResults() {
        val viewModel = SearchViewModel()

        viewModel.onQueryChange("zzz-nonexistent")

        assertEquals("zzz-nonexistent", viewModel.uiState.value.query)
        assertTrue(viewModel.uiState.value.results.isEmpty())
    }

    @Test
    fun onQueryChange_clearingQuery_resetsResults() {
        val viewModel = SearchViewModel()
        viewModel.onQueryChange("Audio")

        viewModel.onQueryChange("")

        assertEquals("", viewModel.uiState.value.query)
        assertTrue(viewModel.uiState.value.results.isEmpty())
    }
}

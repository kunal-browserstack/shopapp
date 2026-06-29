package com.example.shopapp

import com.example.shopapp.ui.search.SearchViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class SearchViewModelTest {

    private lateinit var viewModel: SearchViewModel

    @Before
    fun setUp() {
        viewModel = SearchViewModel()
    }

    // T009 — Initial state: blank query, empty results
    @Test
    fun `initial state has blank query and empty results`() {
        val state = viewModel.uiState.value
        assertTrue(state.query.isBlank())
        assertTrue(state.results.isEmpty())
    }

    // T007 — Results filter as user types
    @Test
    fun `onQueryChange with product name returns matching results`() {
        viewModel.onQueryChange("Headphones")
        val state = viewModel.uiState.value
        assertEquals("Headphones", state.query)
        assertTrue(state.results.isNotEmpty())
        assertTrue(state.results.all { it.name.contains("Headphones", ignoreCase = true) })
    }

    // T008 — Search by category
    @Test
    fun `onQueryChange with category name returns products in that category`() {
        viewModel.onQueryChange("Audio")
        val state = viewModel.uiState.value
        assertTrue(state.results.isNotEmpty())
        assertTrue(state.results.all { it.category.equals("Audio", ignoreCase = true) })
    }

    // T009 — No-results state
    @Test
    fun `onQueryChange with unmatched query returns empty results`() {
        viewModel.onQueryChange("xyznotaproduct")
        val state = viewModel.uiState.value
        assertTrue(state.results.isEmpty())
    }

    // T032 — Clearing query resets results
    @Test
    fun `onQueryChange with blank string resets to empty results`() {
        viewModel.onQueryChange("Audio")
        viewModel.onQueryChange("")
        val state = viewModel.uiState.value
        assertTrue(state.query.isBlank())
        assertTrue(state.results.isEmpty())
    }
}
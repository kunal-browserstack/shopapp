package com.example.shopapp.ui

import com.example.shopapp.ui.search.SearchViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SearchViewModelTest {

    private val viewModel = SearchViewModel()

    @Test
    fun `initial state is empty`() {
        val state = viewModel.uiState.value
        assertEquals("", state.query)
        assertTrue(state.results.isEmpty())
    }

    @Test
    fun `query change updates query and results`() {
        viewModel.onQueryChange("aurora")
        val state = viewModel.uiState.value
        assertEquals("aurora", state.query)
        assertEquals(listOf("Aurora Headphones"), state.results.map { it.name })
    }

    @Test
    fun `no-match query keeps query with empty results`() {
        viewModel.onQueryChange("zzzzz")
        val state = viewModel.uiState.value
        assertEquals("zzzzz", state.query)
        assertTrue(state.results.isEmpty())
    }

    @Test
    fun `clearing query clears results`() {
        viewModel.onQueryChange("aurora")
        viewModel.onQueryChange("")
        assertTrue(viewModel.uiState.value.results.isEmpty())
    }
}

package com.android.seriesfinder.presentation

import com.android.seriesfinder.domain.usecase.SearchShowsUseCase
import com.android.seriesfinder.presentation.search.SearchIntent
import com.android.seriesfinder.presentation.search.SearchViewModel
import com.android.seriesfinder.util.MainDispatcherRule
import com.android.seriesfinder.util.testShow
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SearchViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val searchShows = mockk<SearchShowsUseCase>()

    @Test
    fun `query emits results after debounce`() = runTest {
        val expected = listOf(testShow(id = 1, name = "Lost"))
        coEvery { searchShows("lost") } returns expected

        val viewModel = SearchViewModel(searchShows)
        viewModel.onIntent(SearchIntent.QueryChanged("lost"))
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(expected, state.shows)
        assertFalse(state.isLoading)
        coVerify(exactly = 1) { searchShows("lost") }
    }

    @Test
    fun `rapid typing cancels previous searches and only runs the last query`() = runTest {
        coEvery { searchShows(any()) } answers { listOf(testShow(name = firstArg())) }

        val viewModel = SearchViewModel(searchShows)
        viewModel.onIntent(SearchIntent.QueryChanged("l"))
        viewModel.onIntent(SearchIntent.QueryChanged("lo"))
        viewModel.onIntent(SearchIntent.QueryChanged("lost"))
        advanceUntilIdle()

        coVerify(exactly = 1) { searchShows("lost") }
        coVerify(exactly = 0) { searchShows("l") }
        coVerify(exactly = 0) { searchShows("lo") }
    }
}

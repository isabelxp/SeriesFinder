package com.android.seriesfinder.domain

import com.android.seriesfinder.domain.repository.ShowRepository
import com.android.seriesfinder.domain.usecase.SearchShowsUseCase
import com.android.seriesfinder.util.testShow
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SearchShowsUseCaseTest {

    private val repository = mockk<ShowRepository>()
    private val useCase = SearchShowsUseCase(repository)

    @Test
    fun `blank query returns empty and does not call repository`() = runTest {
        val result = useCase("   ")

        assertTrue(result.isEmpty())
        coVerify(exactly = 0) { repository.searchShows(any()) }
    }

    @Test
    fun `delegates trimmed query to repository and returns its result`() = runTest {
        val expected = listOf(testShow(id = 1, name = "Lost"))
        coEvery { repository.searchShows("lost") } returns expected

        val result = useCase("  lost  ")

        assertEquals(expected, result)
        coVerify(exactly = 1) { repository.searchShows("lost") }
    }
}

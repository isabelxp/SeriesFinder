package com.android.seriesfinder.data

import com.android.seriesfinder.data.cache.InMemorySearchCache
import com.android.seriesfinder.data.remote.TvMazeApi
import com.android.seriesfinder.data.remote.dto.SearchResultDto
import com.android.seriesfinder.data.remote.dto.ShowDto
import com.android.seriesfinder.data.repository.ShowRepositoryImpl
import com.android.seriesfinder.util.TestClock
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ShowRepositoryImplTest {

    private val api = mockk<TvMazeApi>()
    private lateinit var clock: TestClock
    private lateinit var cache: InMemorySearchCache
    private lateinit var repository: ShowRepositoryImpl

    @Before
    fun setUp() {
        clock = TestClock(0)
        cache = InMemorySearchCache(clock, ttlMillis = 1_000)
        repository = ShowRepositoryImpl(api, cache, UnconfinedTestDispatcher())
    }

    @Test
    fun `second call within ttl is served from cache without hitting network`() = runTest {
        coEvery { api.searchShows("lost") } returns listOf(
            SearchResultDto(show = ShowDto(id = 1, name = "Lost")),
        )

        val first = repository.searchShows("lost")
        val second = repository.searchShows("lost")

        assertEquals(1, first.size)
        assertEquals(first, second)
        coVerify(exactly = 1) { api.searchShows("lost") }
    }

    @Test
    fun `call after ttl expiry fetches from network again`() = runTest {
        coEvery { api.searchShows("lost") } returns listOf(
            SearchResultDto(show = ShowDto(id = 1, name = "Lost")),
        )

        repository.searchShows("lost")
        clock.current = 2_000 // supera el ttl
        repository.searchShows("lost")

        coVerify(exactly = 2) { api.searchShows("lost") }
    }

    @Test
    fun `cache key is normalized so Lost and lost share the same entry`() = runTest {
        coEvery { api.searchShows(any()) } returns listOf(
            SearchResultDto(show = ShowDto(id = 1, name = "Lost")),
        )

        repository.searchShows("Lost")
        repository.searchShows("  lost ")

        coVerify(exactly = 1) { api.searchShows(any()) }
    }
}

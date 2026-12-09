package com.android.seriesfinder.data

import com.android.seriesfinder.data.cache.InMemorySearchCache
import com.android.seriesfinder.util.TestClock
import com.android.seriesfinder.util.testShow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class InMemorySearchCacheTest {

    @Test
    fun `returns cached value before ttl expires`() = runTest {
        val clock = TestClock(0)
        val cache = InMemorySearchCache(clock, ttlMillis = 1_000)
        cache.put("lost", listOf(testShow()))

        clock.current = 999

        assertEquals(1, cache.get("lost")?.size)
    }

    @Test
    fun `returns null after ttl expires`() = runTest {
        val clock = TestClock(0)
        val cache = InMemorySearchCache(clock, ttlMillis = 1_000)
        cache.put("lost", listOf(testShow()))

        clock.current = 1_001

        assertNull(cache.get("lost"))
    }

    @Test
    fun `returns null for unknown key`() = runTest {
        val cache = InMemorySearchCache(TestClock(0), ttlMillis = 1_000)

        assertNull(cache.get("unknown"))
    }
}

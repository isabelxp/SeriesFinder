package com.android.seriesfinder.data.cache

import com.android.seriesfinder.domain.model.Show
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * Cache en memoria de resultados de búsqueda, indexada por query.
 * Cada entrada expira pasado [ttlMillis]. Es thread-safe mediante un Mutex.
 */
class InMemorySearchCache(
    private val clock: Clock,
    private val ttlMillis: Long,
) {
    private val mutex = Mutex()
    private val entries = HashMap<String, CacheEntry<List<Show>>>()

    /** Devuelve la lista cacheada si existe y no ha expirado; si no, null. */
    suspend fun get(key: String): List<Show>? = mutex.withLock {
        val entry = entries[key] ?: return null
        val expired = clock.now() - entry.savedAtMillis > ttlMillis
        if (expired) {
            entries.remove(key)
            return null
        }
        entry.value
    }

    suspend fun put(key: String, value: List<Show>) = mutex.withLock {
        entries[key] = CacheEntry(value, clock.now())
    }

    suspend fun clear() = mutex.withLock { entries.clear() }
}

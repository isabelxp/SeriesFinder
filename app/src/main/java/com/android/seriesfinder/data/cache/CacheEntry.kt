package com.android.seriesfinder.data.cache

/** Valor cacheado junto con el instante en que se guardó. */
data class CacheEntry<T>(
    val value: T,
    val savedAtMillis: Long,
)

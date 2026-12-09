package com.android.seriesfinder.di

import com.android.seriesfinder.data.cache.Clock
import com.android.seriesfinder.data.cache.InMemorySearchCache
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object CacheModule {

    /** TTL de la cache de búsqueda: 5 minutos. */
    private const val DEFAULT_TTL_MILLIS = 5 * 60 * 1000L

    @Provides
    @Singleton
    fun provideClock(): Clock = Clock { System.currentTimeMillis() }

    @Provides
    @CacheTtlMillis
    fun provideCacheTtl(): Long = DEFAULT_TTL_MILLIS

    @Provides
    @Singleton
    fun provideSearchCache(
        clock: Clock,
        @CacheTtlMillis ttlMillis: Long,
    ): InMemorySearchCache = InMemorySearchCache(clock, ttlMillis)
}

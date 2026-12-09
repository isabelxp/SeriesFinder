package com.android.seriesfinder.data.repository

import com.android.seriesfinder.data.cache.InMemorySearchCache
import com.android.seriesfinder.data.mapper.toDomain
import com.android.seriesfinder.data.remote.TvMazeApi
import com.android.seriesfinder.di.IoDispatcher
import com.android.seriesfinder.domain.model.Show
import com.android.seriesfinder.domain.repository.ShowRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import javax.inject.Inject

/**
 * Implementación del repositorio.
 *
 * Búsqueda con cache:
 *  - Si hay un resultado cacheado vigente para la query, se devuelve sin red.
 *  - Si no existe o ha expirado, se pide a la red y se actualiza la cache.
 */
class ShowRepositoryImpl @Inject constructor(
    private val api: TvMazeApi,
    private val cache: InMemorySearchCache,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : ShowRepository {

    override suspend fun searchShows(query: String): List<Show> = withContext(ioDispatcher) {
        val key = query.trim().lowercase()

        cache.get(key)?.let { cached -> return@withContext cached }

        val shows = api.searchShows(query).mapNotNull { it.show?.toDomain() }
        cache.put(key, shows)
        shows
    }

    override suspend fun getShowDetail(id: Int): Show = withContext(ioDispatcher) {
        api.getShow(id).toDomain()
            ?: throw IllegalStateException("No se encontró la serie con id $id")
    }
}

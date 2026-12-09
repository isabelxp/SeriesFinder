package com.android.seriesfinder.domain.repository

import com.android.seriesfinder.domain.model.Show

/**
 * Contrato de la capa de datos visto desde el dominio.
 * La implementación concreta vive en la capa data (ShowRepositoryImpl).
 */
interface ShowRepository {

    /** Busca series por texto. Puede devolverse desde cache si sigue vigente. */
    suspend fun searchShows(query: String): List<Show>

    /** Obtiene el detalle de una serie por id. */
    suspend fun getShowDetail(id: Int): Show
}

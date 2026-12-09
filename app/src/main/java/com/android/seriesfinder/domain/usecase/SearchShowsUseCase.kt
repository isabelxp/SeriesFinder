package com.android.seriesfinder.domain.usecase

import com.android.seriesfinder.domain.model.Show
import com.android.seriesfinder.domain.repository.ShowRepository
import javax.inject.Inject

/**
 * Caso de uso de búsqueda. Contiene la regla de negocio de que una
 * consulta vacía no genera llamada alguna y devuelve lista vacía.
 */
class SearchShowsUseCase @Inject constructor(
    private val repository: ShowRepository,
) {
    suspend operator fun invoke(query: String): List<Show> {
        val trimmed = query.trim()
        if (trimmed.isBlank()) return emptyList()
        return repository.searchShows(trimmed)
    }
}

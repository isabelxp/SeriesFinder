package com.android.seriesfinder.presentation.search

import com.android.seriesfinder.domain.model.Show

/** Estado de la pantalla de búsqueda (la "vista" en MVI). */
data class SearchUiState(
    val query: String = "",
    val isLoading: Boolean = false,
    val shows: List<Show> = emptyList(),
    val error: String? = null,
    val hasSearched: Boolean = false,
)

/** Intenciones del usuario (los "intents" en MVI). */
sealed interface SearchIntent {
    data class QueryChanged(val query: String) : SearchIntent
    data object ClearQuery : SearchIntent
    data class ShowClicked(val showId: Int) : SearchIntent
    data object Retry : SearchIntent
}

/** Efectos de una sola vez (navegación). */
sealed interface SearchEffect {
    data class NavigateToDetail(val showId: Int) : SearchEffect
}

/**
 * Resultado parcial del flujo de búsqueda. El reducer lo aplica al estado.
 * Mantener esto separado hace la lógica fácil de testear.
 */
sealed interface SearchPartial {
    data object Idle : SearchPartial
    data object Loading : SearchPartial
    data class Success(val shows: List<Show>) : SearchPartial
    data class Error(val message: String) : SearchPartial
}

fun SearchPartial.reduce(state: SearchUiState): SearchUiState = when (this) {
    SearchPartial.Idle -> state.copy(
        isLoading = false,
        shows = emptyList(),
        error = null,
        hasSearched = false,
    )
    SearchPartial.Loading -> state.copy(
        isLoading = true,
        error = null,
        hasSearched = true,
    )
    is SearchPartial.Success -> state.copy(
        isLoading = false,
        shows = shows,
        error = null,
        hasSearched = true,
    )
    is SearchPartial.Error -> state.copy(
        isLoading = false,
        shows = emptyList(),
        error = message,
        hasSearched = true,
    )
}

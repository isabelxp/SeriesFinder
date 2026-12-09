package com.android.seriesfinder.presentation.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.android.seriesfinder.domain.usecase.SearchShowsUseCase
import com.android.seriesfinder.presentation.common.toUserMessage
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
@HiltViewModel
class SearchViewModel @Inject constructor(
    private val searchShows: SearchShowsUseCase,
) : ViewModel() {

    // Texto actual de búsqueda que alimenta el pipeline reactivo.
    private val query = MutableStateFlow("")

    // Permite reintentar la última búsqueda sin cambiar el texto.
    private val retryTrigger = MutableStateFlow(0)

    private val _uiState = MutableStateFlow(SearchUiState())
    val uiState: StateFlow<SearchUiState> = _uiState.asStateFlow()

    private val _effects = Channel<SearchEffect>(Channel.BUFFERED)
    val effects: Flow<SearchEffect> = _effects.receiveAsFlow()

    init {
        observeQuery()
    }

    /**
     * Pipeline de búsqueda con cancelación automática:
     * - debounce evita una petición por tecla.
     * - distinctUntilChanged ignora textos repetidos.
     * - flatMapLatest CANCELA la búsqueda anterior (y su llamada de red)
     *   en cuanto llega una nueva query, por lo que nunca se muestran
     *   resultados de búsquedas previas.
     */
    private fun observeQuery() {
        combine(
            query
                .debounce(DEBOUNCE_MILLIS)
                .map { it.trim() }
                .distinctUntilChanged(),
            retryTrigger,
        ) { text, _ -> text }
            .flatMapLatest { text -> searchFlow(text) }
            .onEach { partial -> _uiState.update { partial.reduce(it) } }
            .launchIn(viewModelScope)
    }

    private fun searchFlow(text: String): Flow<SearchPartial> =
        if (text.isBlank()) {
            flowOf(SearchPartial.Idle)
        } else {
            flow {
                emit(SearchPartial.Loading)
                emit(SearchPartial.Success(searchShows(text)))
            }.catch { throwable ->
                if (throwable is CancellationException) throw throwable
                emit(SearchPartial.Error(throwable.toUserMessage()))
            }
        }

    fun onIntent(intent: SearchIntent) {
        when (intent) {
            is SearchIntent.QueryChanged -> {
                _uiState.update { it.copy(query = intent.query) }
                query.value = intent.query
            }

            SearchIntent.ClearQuery -> {
                _uiState.update { it.copy(query = "") }
                query.value = ""
            }

            is SearchIntent.ShowClicked -> viewModelScope.launch {
                _effects.send(SearchEffect.NavigateToDetail(intent.showId))
            }

            SearchIntent.Retry -> retryTrigger.update { it + 1 }
        }
    }

    private companion object {
        const val DEBOUNCE_MILLIS = 350L
    }
}

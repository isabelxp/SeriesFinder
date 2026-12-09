package com.android.seriesfinder.presentation.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.android.seriesfinder.domain.usecase.GetShowDetailUseCase
import com.android.seriesfinder.presentation.common.toUserMessage
import com.android.seriesfinder.presentation.navigation.Screen
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DetailViewModel @Inject constructor(
    private val getShowDetail: GetShowDetailUseCase,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val showId: Int = savedStateHandle[Screen.Detail.ARG_SHOW_ID] ?: INVALID_ID

    private val _uiState = MutableStateFlow(DetailUiState())
    val uiState: StateFlow<DetailUiState> = _uiState.asStateFlow()

    init {
        load()
    }

    fun onIntent(intent: DetailIntent) {
        when (intent) {
            DetailIntent.Retry -> load()
        }
    }

    private fun load() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                val show = getShowDetail(showId)
                _uiState.update { it.copy(isLoading = false, show = show, error = null) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Throwable) {
                _uiState.update { it.copy(isLoading = false, error = e.toUserMessage()) }
            }
        }
    }

    private companion object {
        const val INVALID_ID = -1
    }
}

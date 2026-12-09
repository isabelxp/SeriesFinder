package com.android.seriesfinder.presentation.detail

import com.android.seriesfinder.domain.model.Show

data class DetailUiState(
    val isLoading: Boolean = true,
    val show: Show? = null,
    val error: String? = null,
)

sealed interface DetailIntent {
    data object Retry : DetailIntent
}

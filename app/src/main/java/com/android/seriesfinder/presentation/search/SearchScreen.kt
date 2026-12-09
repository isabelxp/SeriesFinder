package com.android.seriesfinder.presentation.search

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.android.seriesfinder.presentation.search.components.LoadingState
import com.android.seriesfinder.presentation.search.components.MessageState
import com.android.seriesfinder.presentation.search.components.SearchField
import com.android.seriesfinder.presentation.search.components.ShowList

@Composable
fun SearchScreen(
    onShowClick: (Int) -> Unit,
    viewModel: SearchViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is SearchEffect.NavigateToDetail -> onShowClick(effect.showId)
            }
        }
    }

    SearchContent(state = state, onIntent = viewModel::onIntent)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SearchContent(
    state: SearchUiState,
    onIntent: (SearchIntent) -> Unit,
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Buscar series") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground,
                ),
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
        ) {
            SearchField(
                query = state.query,
                onQueryChange = { onIntent(SearchIntent.QueryChanged(it)) },
                onClear = { onIntent(SearchIntent.ClearQuery) },
            )

            when {
                state.isLoading -> LoadingState()

                state.error != null -> MessageState(
                    title = "Algo salió mal",
                    subtitle = state.error,
                    actionLabel = "Reintentar",
                    onAction = { onIntent(SearchIntent.Retry) },
                )

                !state.hasSearched -> MessageState(
                    title = "Busca tu serie favorita",
                    subtitle = "Por ejemplo: Lost o Breaking Bad",
                )

                state.shows.isEmpty() -> MessageState(
                    title = "Sin resultados",
                    subtitle = "No encontramos series con ese nombre. Revisa la ortografía.",
                )

                else -> ShowList(
                    shows = state.shows,
                    onShowClick = { onIntent(SearchIntent.ShowClicked(it)) },
                )
            }
        }
    }
}

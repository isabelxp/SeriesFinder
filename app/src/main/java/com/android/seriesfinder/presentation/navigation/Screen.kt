package com.android.seriesfinder.presentation.navigation

/** Rutas de navegación de la app. */
sealed class Screen(val route: String) {
    data object Splash : Screen("splash")
    data object Search : Screen("search")
    data object Detail : Screen("detail/{showId}") {
        const val ARG_SHOW_ID = "showId"
        fun createRoute(showId: Int): String = "detail/$showId"
    }
}

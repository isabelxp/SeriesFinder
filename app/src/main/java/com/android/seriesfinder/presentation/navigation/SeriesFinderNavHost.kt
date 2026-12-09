package com.android.seriesfinder.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.android.seriesfinder.presentation.detail.DetailScreen
import com.android.seriesfinder.presentation.search.SearchScreen
import com.android.seriesfinder.presentation.splash.SplashScreen

@Composable
fun SeriesFinderNavHost(
    navController: NavHostController = rememberNavController(),
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Splash.route,
    ) {
        composable(Screen.Splash.route) {
            SplashScreen(
                onFinished = {
                    navController.navigate(Screen.Search.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                },
            )
        }

        composable(Screen.Search.route) {
            SearchScreen(
                onShowClick = { showId ->
                    navController.navigate(Screen.Detail.createRoute(showId))
                },
            )
        }

        composable(
            route = Screen.Detail.route,
            arguments = listOf(
                navArgument(Screen.Detail.ARG_SHOW_ID) { type = NavType.IntType },
            ),
        ) {
            DetailScreen(onBack = { navController.popBackStack() })
        }
    }
}

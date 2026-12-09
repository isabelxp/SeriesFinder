package com.android.seriesfinder

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.android.seriesfinder.presentation.navigation.SeriesFinderNavHost
import com.android.seriesfinder.ui.theme.SeriesFinderTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SeriesFinderTheme {
                SeriesFinderNavHost()
            }
        }
    }
}

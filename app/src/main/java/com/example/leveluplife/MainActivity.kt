package com.example.leveluplife

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.leveluplife.ui.screens.MainScreen
import com.example.leveluplife.ui.screens.StatisticsScreen
import com.example.leveluplife.ui.theme.LevelUPLifeTheme
import com.example.leveluplife.viewmodel.MainViewModel
import com.example.leveluplife.viewmodel.StatisticsViewModel

enum class AppScreen { MAIN, STATISTICS }

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()
    private val statsViewModel: StatisticsViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LevelUPLifeTheme {
                var currentScreen by remember { mutableStateOf(AppScreen.MAIN) }

                when (currentScreen) {
                    AppScreen.MAIN -> MainScreen(
                        viewModel    = viewModel,
                        onOpenStats  = { currentScreen = AppScreen.STATISTICS }
                    )
                    AppScreen.STATISTICS -> StatisticsScreen(
                        viewModel = statsViewModel,
                        onBack    = { currentScreen = AppScreen.MAIN }
                    )
                }
            }
        }
    }
}

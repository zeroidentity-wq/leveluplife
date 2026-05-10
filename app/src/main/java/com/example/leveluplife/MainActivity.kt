package com.example.leveluplife

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import com.example.leveluplife.notifications.NotificationHelper
import com.example.leveluplife.ui.screens.MainScreen
import com.example.leveluplife.ui.screens.StatisticsScreen
import com.example.leveluplife.ui.theme.LevelUPLifeTheme
import com.example.leveluplife.viewmodel.MainViewModel
import com.example.leveluplife.viewmodel.StatisticsViewModel

enum class AppScreen { MAIN, STATISTICS }

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()
    private val statsViewModel: StatisticsViewModel by viewModels()

    private val requestNotifPermission = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { /* granted or denied — proceed either way */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        NotificationHelper.createChannels(this)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED
            ) {
                requestNotifPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }

        setContent {
            LevelUPLifeTheme {
                var currentScreen by remember { mutableStateOf(AppScreen.MAIN) }

                when (currentScreen) {
                    AppScreen.MAIN -> MainScreen(
                        viewModel   = viewModel,
                        onOpenStats = { currentScreen = AppScreen.STATISTICS }
                    )
                    AppScreen.STATISTICS -> StatisticsScreen(
                        viewModel     = statsViewModel,
                        mainViewModel = viewModel,
                        onBack        = { currentScreen = AppScreen.MAIN }
                    )
                }
            }
        }
    }
}

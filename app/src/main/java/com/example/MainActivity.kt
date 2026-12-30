package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.example.ui.MainApp
import com.example.ui.MainViewModel
import com.example.ui.theme.AppTheme

/**
 * Single entry point of the app:
 * 1. Enable edge-to-edge dark system bars
 * 2. Build AppContainer (Room DB + Repository)
 * 3. Create MainViewModel
 * 4. Render AppTheme -> MainApp
 */
class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels {
        MainViewModel.Factory(AppContainer(applicationContext).repository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )

        setContent {
            AppTheme {
                MainApp(viewModel = viewModel)
            }
        }
    }
}

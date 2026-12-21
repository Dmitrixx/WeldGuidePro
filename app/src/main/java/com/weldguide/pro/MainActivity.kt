package com.weldguide.pro

import android.content.pm.ActivityInfo
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.weldguide.pro.ui.screens.AppNavigation
import com.weldguide.pro.ui.theme.WeldGuideTheme
import com.weldguide.pro.viewmodel.SettingsViewModel
import com.weldguide.pro.viewmodel.SettingsViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val settingsVm: SettingsViewModel = viewModel(
                factory = SettingsViewModelFactory(applicationContext)
            )
            val settings by settingsVm.settings.collectAsStateWithLifecycle()

            SideEffect {
                val orientation = when (settings.orientationMode) {
                    "portrait" -> ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
                    "landscape" -> ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
                    else -> ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                }
                if (requestedOrientation != orientation) requestedOrientation = orientation
            }

            WeldGuideTheme(highContrast = settings.highContrast) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    AppNavigation(settingsVm = settingsVm)
                }
            }
        }
    }
}

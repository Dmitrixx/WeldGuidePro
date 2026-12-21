package com.weldguide.pro.ui.screens

import android.content.Intent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.width
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.weldguide.pro.SimulatorActivity
import com.weldguide.pro.ui.theme.Border
import com.weldguide.pro.viewmodel.SettingsViewModel

@Composable
fun AppNavigation(settingsVm: SettingsViewModel) {
    val settings by settingsVm.settings.collectAsStateWithLifecycle()
    val config = LocalConfiguration.current
    val context = LocalContext.current
    val launchSimulator = {
        context.startActivity(Intent(context, SimulatorActivity::class.java))
    }
    val isTablet = config.smallestScreenWidthDp >= 600

    if (!settings.disclaimerAccepted) {
        DisclaimerScreen(onAccept = { settingsVm.acceptDisclaimer() })
        return
    }

    if (isTablet) {
        TabletLayout(settingsVm, settings, onSimulatorClick = launchSimulator)
    } else {
        PhoneLayout(settingsVm, settings, onSimulatorClick = launchSimulator)
    }
}

@Composable
private fun PhoneLayout(
    settingsVm: SettingsViewModel,
    settings: com.weldguide.pro.data.AppSettings,
    onSimulatorClick: () -> Unit
) {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = "home") {
        composable("home") {
            HomeScreen(
                settings = settings,
                onProcedureClick = { id -> navController.navigate("procedure/$id") },
                onSettingsClick = { navController.navigate("settings") },
                onCalculatorClick = { navController.navigate("calculator") },
                onSimulatorClick = onSimulatorClick,
            )
        }
        composable(
            route = "procedure/{id}",
            arguments = listOf(navArgument("id") { type = NavType.StringType })
        ) { entry ->
            val id = entry.arguments?.getString("id") ?: return@composable
            ProcedureScreen(
                procedureId = id,
                settings = settings,
                onBack = { navController.popBackStack() },
                onRelatedClick = { relId -> navController.navigate("procedure/$relId") }
            )
        }
        composable("settings") {
            SettingsScreen(
                settings = settings,
                settingsVm = settingsVm,
                onBack = { navController.popBackStack() }
            )
        }
        composable("calculator") {
            CalculatorScreen(onBack = { navController.popBackStack() })
        }
    }
}

@Composable
private fun TabletLayout(
    settingsVm: SettingsViewModel,
    settings: com.weldguide.pro.data.AppSettings,
    onSimulatorClick: () -> Unit
) {
    var selectedId by rememberSaveable { mutableStateOf<String?>(null) }
    var showSettings by rememberSaveable { mutableStateOf(false) }
    var showCalculator by rememberSaveable { mutableStateOf(false) }

    if (showSettings) {
        SettingsScreen(
            settings = settings,
            settingsVm = settingsVm,
            onBack = { showSettings = false }
        )
        return
    }
    if (showCalculator) {
        CalculatorScreen(onBack = { showCalculator = false })
        return
    }

    Row(Modifier.fillMaxSize()) {
        Box(Modifier.width(360.dp)) {
            HomeScreen(
                settings = settings,
                onProcedureClick = { id -> selectedId = id },
                onSettingsClick = { showSettings = true },
                onCalculatorClick = { showCalculator = true },
                onSimulatorClick = onSimulatorClick,
            )
        }
        VerticalDivider(color = Border, thickness = 1.dp)
        Box(Modifier.weight(1f)) {
            if (selectedId != null) {
                ProcedureScreen(
                    procedureId = selectedId!!,
                    settings = settings,
                    onBack = { selectedId = null },
                    onRelatedClick = { relId -> selectedId = relId }
                )
            } else {
                Box(Modifier.fillMaxSize(), contentAlignment = androidx.compose.ui.Alignment.Center) {
                    androidx.compose.material3.Text(
                        "Выберите раздел справочника",
                        color = com.weldguide.pro.ui.theme.TextSecondary
                    )
                }
            }
        }
    }
}

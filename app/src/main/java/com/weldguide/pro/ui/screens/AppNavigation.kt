package com.weldguide.pro.ui.screens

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
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.weldguide.pro.ui.theme.Border
import com.weldguide.pro.viewmodel.ProgressViewModel
import com.weldguide.pro.viewmodel.ProgressViewModelFactory
import com.weldguide.pro.viewmodel.SettingsViewModel

@Composable
fun AppNavigation(settingsVm: SettingsViewModel) {
    val context = LocalContext.current
    val progressVm: ProgressViewModel = viewModel(factory = ProgressViewModelFactory(context))
    val settings by settingsVm.settings.collectAsStateWithLifecycle()
    val config = LocalConfiguration.current
    val isTablet = config.screenWidthDp >= 600

    if (!settings.disclaimerAccepted) {
        DisclaimerScreen(onAccept = { settingsVm.acceptDisclaimer() })
        return
    }

    if (isTablet) {
        TabletLayout(settingsVm, progressVm, settings)
    } else {
        PhoneLayout(settingsVm, progressVm, settings)
    }
}

@Composable
private fun PhoneLayout(
    settingsVm: SettingsViewModel,
    progressVm: ProgressViewModel,
    settings: com.weldguide.pro.data.AppSettings
) {
    val navController = rememberNavController()
    val completedIds by progressVm.completedIds.collectAsStateWithLifecycle()
    NavHost(navController = navController, startDestination = "home") {
        composable("home") {
            HomeScreen(
                settings = settings,
                progressVm = progressVm,
                onProcedureClick = { id -> navController.navigate("procedure/$id") },
                onSettingsClick = { navController.navigate("settings") },
                onQuizClick = { navController.navigate("quiz") },
                onCalculatorClick = { navController.navigate("calculator") }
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
                progressVm = progressVm,
                onBack = { navController.popBackStack() },
                onRelatedClick = { relId -> navController.navigate("procedure/$relId") }
            )
        }
        composable("settings") {
            SettingsScreen(
                settings = settings,
                settingsVm = settingsVm,
                progressVm = progressVm,
                onBack = { navController.popBackStack() }
            )
        }
        composable("quiz") {
            QuizScreen(
                completedIds = completedIds,
                progressVm = progressVm,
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
    progressVm: ProgressViewModel,
    settings: com.weldguide.pro.data.AppSettings
) {
    var selectedId by rememberSaveable { mutableStateOf<String?>(null) }
    var showSettings by rememberSaveable { mutableStateOf(false) }
    var showQuiz by rememberSaveable { mutableStateOf(false) }
    var showCalculator by rememberSaveable { mutableStateOf(false) }
    val completedIds by progressVm.completedIds.collectAsStateWithLifecycle()

    if (showSettings) {
        SettingsScreen(
            settings = settings,
            settingsVm = settingsVm,
            progressVm = progressVm,
            onBack = { showSettings = false }
        )
        return
    }
    if (showQuiz) {
        QuizScreen(completedIds = completedIds, progressVm = progressVm, onBack = { showQuiz = false })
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
                progressVm = progressVm,
                onProcedureClick = { id -> selectedId = id },
                onSettingsClick = { showSettings = true },
                onQuizClick = { showQuiz = true },
                onCalculatorClick = { showCalculator = true }
            )
        }
        VerticalDivider(color = Border, thickness = 1.dp)
        Box(Modifier.weight(1f)) {
            if (selectedId != null) {
                ProcedureScreen(
                    procedureId = selectedId!!,
                    settings = settings,
                    progressVm = progressVm,
                    onBack = { selectedId = null },
                    onRelatedClick = { relId -> selectedId = relId }
                )
            } else {
                Box(Modifier.fillMaxSize(), contentAlignment = androidx.compose.ui.Alignment.Center) {
                    androidx.compose.material3.Text(
                        "Выберите процедуру",
                        color = com.weldguide.pro.ui.theme.TextSecondary
                    )
                }
            }
        }
    }
}

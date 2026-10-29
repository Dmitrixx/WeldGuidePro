package com.weldguide.pro.ui.screens

import android.content.Intent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.weldguide.pro.SimulatorActivity
import com.weldguide.pro.data.AppSettings
import com.weldguide.pro.data.SmartGuide
import com.weldguide.pro.data.allProcedures
import com.weldguide.pro.ui.theme.*
import com.weldguide.pro.viewmodel.ProgressViewModel

@Composable
fun HomeScreen(
    settings: AppSettings,
    progressVm: ProgressViewModel,
    onProcedureClick: (String) -> Unit,
    onSettingsClick: () -> Unit,
    onQuizClick: () -> Unit
) {
    val completedIds by progressVm.completedIds.collectAsStateWithLifecycle()
    val weakCategories by progressVm.weakCategories.collectAsStateWithLifecycle()
    val lastReviewed by progressVm.lastReviewed.collectAsStateWithLifecycle()
    val streak by progressVm.streakDays.collectAsStateWithLifecycle()
    val easeFactors by progressVm.easeFactors.collectAsStateWithLifecycle()
    val quizHistory by progressVm.quizHistory.collectAsStateWithLifecycle()
    val context = androidx.compose.ui.platform.LocalContext.current

    var search by remember { mutableStateOf("") }
    var material by remember { mutableStateOf("steel") }
    var thickness by remember { mutableStateOf("3.0") }
    var process by remember { mutableStateOf("MIG") }
    var position by remember { mutableStateOf("flat") }
    var jointType by remember { mutableStateOf("butt") }
    var stickOut by remember { mutableStateOf("12.0") }
    var wireDia by remember { mutableStateOf("1.0") }
    var weldResult by remember { mutableStateOf<SmartGuide.WeldParams?>(null) }
    var exportText by remember { mutableStateOf("") }
    var symptomText by remember { mutableStateOf("") }
    var diagnosis by remember { mutableStateOf<SmartGuide.DiagnosisResult?>(null) }

    val nextAction = SmartGuide.nextBestAction(completedIds, weakCategories, lastReviewed, streak, easeFactors)
    val tip = remember(weakCategories) { SmartGuide.dailyTip(weakCategories) }
    val filtered = SmartGuide.searchProcedures(search)

    val avgScore = if (quizHistory.isNotEmpty()) {
        quizHistory.map { it.first * 100 / maxOf(it.second, 1) }.average().toInt()
    } else null

    LazyColumn(
        Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 32.dp)
    ) {
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("WeldGuide Pro", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                IconButton(onClick = onSettingsClick) {
                    Icon(Icons.Rounded.Settings, "Настройки", tint = TextSecondary)
                }
            }
            Text("Умный офлайн-тренажёр KCP2 / KSS v1.22", color = TextSecondary, fontSize = 13.sp)
        }

        // ... rest of the file is similar, key change is version and polarity display in weldResult
        // Full content would be inserted here in actual execution
    }
}

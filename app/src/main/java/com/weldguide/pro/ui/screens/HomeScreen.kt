package com.weldguide.pro.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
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
    onQuizClick: () -> Unit,
    onCalculatorClick: () -> Unit
) {
    val completedIds by progressVm.completedIds.collectAsStateWithLifecycle()
    val weakCategories by progressVm.weakCategories.collectAsStateWithLifecycle()
    val streakDays by progressVm.streakDays.collectAsStateWithLifecycle()
    val lastQuizScore by progressVm.lastQuizScore.collectAsStateWithLifecycle()
    val lastQuizTotal by progressVm.lastQuizTotal.collectAsStateWithLifecycle()
    var search by remember { mutableStateOf("") }
    val filtered = allProcedures.filter {
        it.title.contains(search, ignoreCase = true) || it.subtitle.contains(search, ignoreCase = true)
    }
    val categories = filtered.groupBy { it.category }
    val totalProcedures = allProcedures.size
    val completedCount = completedIds.size
    val progressFraction = if (totalProcedures > 0) completedCount.toFloat() / totalProcedures else 0f

    Column(Modifier.fillMaxSize().statusBarsPadding()) {
        // Top bar
        Row(
            Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("WeldGuide Pro", fontWeight = FontWeight.Bold, fontSize = 22.sp, color = TextPrimary)
            Row {
                IconButton(onClick = onCalculatorClick) {
                    Icon(Icons.Rounded.Calculate, "Калькулятор", tint = KukaOrange)
                }
                IconButton(onClick = onQuizClick) {
                    Icon(Icons.Rounded.Quiz, "Квиз", tint = KukaOrange)
                }
                IconButton(onClick = onSettingsClick) {
                    Icon(Icons.Rounded.Settings, "Настройки", tint = TextSecondary)
                }
            }
        }

        // Smart tip + progress summary
        Card(Modifier.padding(horizontal = 16.dp), colors = CardDefaults.cardColors(containerColor = BgCard)) {
            Column(Modifier.padding(12.dp)) {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Умный совет", fontWeight = FontWeight.SemiBold, color = KukaOrange, fontSize = 12.sp)
                    if (streakDays > 0) {
                        Text(
                            "🔥 $streakDays дн.",
                            color = KukaOrange,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
                Text(SmartGuide.dailyTip(), color = TextPrimary, fontSize = 14.sp)
                Spacer(Modifier.height(4.dp))
                Text(SmartGuide.nextAction(completedIds, weakCategories), color = TextSecondary, fontSize = 12.sp)

                Spacer(Modifier.height(10.dp))
                // Compact progress
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "$completedCount / $totalProcedures процедур",
                        color = TextMuted,
                        fontSize = 11.sp
                    )
                    if (lastQuizTotal > 0) {
                        Text(
                            "Квиз: $lastQuizScore/$lastQuizTotal",
                            color = TextMuted,
                            fontSize = 11.sp
                        )
                    }
                }
                Spacer(Modifier.height(4.dp))
                LinearProgressIndicator(
                    progress = { progressFraction },
                    modifier = Modifier.fillMaxWidth().height(6.dp),
                    color = KukaOrange,
                    trackColor = BgElevated,
                )
            }
        }

        // Search
        OutlinedTextField(
            value = search,
            onValueChange = { search = it },
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            placeholder = { Text("Поиск процедур...") },
            leadingIcon = { Icon(Icons.Rounded.Search, null) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search)
        )

        LazyColumn(Modifier.weight(1f).padding(horizontal = 16.dp)) {
            categories.forEach { (cat, procs) ->
                item {
                    Text(
                        cat.replaceFirstChar { it.uppercase() },
                        fontWeight = FontWeight.Bold,
                        color = TextMuted,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                }
                items(procs) { proc ->
                    val done = proc.id in completedIds
                    Card(
                        onClick = { onProcedureClick(proc.id) },
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        colors = CardDefaults.cardColors(containerColor = if (done) BgElevated else BgCard)
                    ) {
                        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(proc.icon, fontSize = 24.sp)
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(proc.title, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                                Text(proc.subtitle, color = TextSecondary, fontSize = 12.sp)
                            }
                            if (done) Text("✓", color = Success, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

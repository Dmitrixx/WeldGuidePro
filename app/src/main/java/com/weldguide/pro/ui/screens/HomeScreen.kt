package com.weldguide.pro.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Calculate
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
import com.weldguide.pro.data.SmartGuide
import com.weldguide.pro.data.allProcedures
import com.weldguide.pro.ui.theme.*
import com.weldguide.pro.viewmodel.ProgressViewModel

@Composable
fun HomeScreen(
    settings: com.weldguide.pro.data.AppSettings,
    progressVm: ProgressViewModel,
    onProcedureClick: (String) -> Unit,
    onSettingsClick: () -> Unit,
    onQuizClick: () -> Unit
) {
    val completedIds by progressVm.completedIds.collectAsStateWithLifecycle(emptySet())
    var searchQuery by remember { mutableStateOf("") }
    var showCalculator by remember { mutableStateOf(false) }
    var showDiagnostics by remember { mutableStateOf(false) }

    // Simple next action suggestion
    val nextAction = remember(completedIds) {
        val unfinished = allProcedures.firstOrNull { it.id !in completedIds }
        unfinished?.title ?: "Все процедуры пройдены! Повторите квиз."
    }

    val dailyTip = remember { SmartGuide.dailyTip() }

    Column(Modifier.fillMaxSize()) {
        // Top bar
        Surface(color = BgPanel) {
            Row(
                Modifier.statusBarsPadding().padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("WeldGuide Pro", fontWeight = FontWeight.Bold, fontSize = 20.sp, color = TextPrimary, modifier = Modifier.weight(1f))
                IconButton(onClick = onSettingsClick) {
                    Icon(Icons.Rounded.Settings, "Settings", tint = TextPrimary)
                }
            }
        }

        LazyColumn(Modifier.weight(1f).padding(horizontal = 16.dp)) {
            item {
                // Next action card
                Card(Modifier.fillMaxWidth().padding(vertical = 8.dp), colors = CardDefaults.cardColors(containerColor = BgCard)) {
                    Column(Modifier.padding(12.dp)) {
                        Text("Следующее действие", fontWeight = FontWeight.SemiBold, color = KukaOrange)
                        Text(nextAction, color = TextPrimary)
                        Spacer(Modifier.height(8.dp))
                        Text("Совет дня: $dailyTip", fontSize = 12.sp, color = TextSecondary)
                    }
                }
            }

            item {
                // Quick actions
                Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = { showCalculator = !showCalculator }, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Rounded.Calculate, null)
                        Spacer(Modifier.width(4.dp))
                        Text("Калькулятор")
                    }
                    Button(onClick = { showDiagnostics = !showDiagnostics }, modifier = Modifier.weight(1f)) {
                        Text("Диагностика")
                    }
                    Button(onClick = onQuizClick, modifier = Modifier.weight(1f)) {
                        Text("Квиз")
                    }
                }
            }

            if (showCalculator) {
                item {
                    CalculatorSection()
                }
            }

            if (showDiagnostics) {
                item {
                    DiagnosticsSection()
                }
            }

            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    label = { Text("Поиск процедур") },
                    leadingIcon = { Icon(Icons.Rounded.Search, null) },
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
                )
            }

            val filtered = allProcedures.filter {
                it.title.contains(searchQuery, ignoreCase = true) ||
                it.subtitle.contains(searchQuery, ignoreCase = true) ||
                it.category.contains(searchQuery, ignoreCase = true)
            }
            items(filtered) { proc ->
                val isDone = proc.id in completedIds
                Card(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    onClick = { onProcedureClick(proc.id) },
                    colors = CardDefaults.cardColors(containerColor = if (isDone) BgElevated else BgCard)
                ) {
                    Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(proc.icon, fontSize = 24.sp)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(proc.title, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                            Text(proc.subtitle, fontSize = 12.sp, color = TextSecondary)
                        }
                        if (isDone) Text("✓", color = Success)
                    }
                }
            }
        }
    }
}

@Composable
private fun CalculatorSection() {
    var process by remember { mutableStateOf("MIG") }
    var material by remember { mutableStateOf("mild_steel") }
    var thickness by remember { mutableStateOf("5.0") }
    var position by remember { mutableStateOf("1G") }
    var goal by remember { mutableStateOf("balanced") }
    var result by remember { mutableStateOf<SmartGuide.Recommendation?>(null) }

    Card(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
        Column(Modifier.padding(12.dp)) {
            Text("Калькулятор параметров сварки", fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            // Simplified inputs
            OutlinedTextField(value = thickness, onValueChange = { thickness = it }, label = { Text("Толщина, мм") }, modifier = Modifier.fillMaxWidth())
            // Process chips
            Text("Процесс: $process")
            Row {
                listOf("MIG", "TIG", "FCAW", "SMAW", "SAW").forEach { p ->
                    FilterChip(selected = process == p, onClick = { process = p }, label = { Text(p) }, modifier = Modifier.padding(2.dp))
                }
            }
            Text("Материал: $material")
            // Add more materials as chips if needed
            Button(onClick = {
                val t = thickness.toDoubleOrNull() ?: 5.0
                result = SmartGuide.calculate(
                    SmartGuide.WeldParams(process, material, t, position, goal = goal)
                )
            }) { Text("Рассчитать") }

            result?.let { r ->
                Spacer(Modifier.height(8.dp))
                Text("Ток: ${r.currentA} A", color = KukaOrange)
                Text("Напряжение: ${r.voltageV} V")
                Text("Тепловложение: ${r.heatInput} kJ/mm")
                Text("Скорость: ${r.travelSpeed} мм/мин")
                Text("Риск: ${r.riskScore}/100")
                r.tips.forEach { tip -> Text("• $tip", fontSize = 12.sp, color = TextSecondary) }
                r.preheatNote?.let { Text(it, color = Warning) }
                Text("Только учебная оценка. Не заменяет WPS.", fontSize = 10.sp, color = TextMuted)
            }
        }
    }
}

@Composable
private fun DiagnosticsSection() {
    var issue by remember { mutableStateOf("") }
    var tips by remember { mutableStateOf(emptyList<String>()) }

    Card(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
        Column(Modifier.padding(12.dp)) {
            Text("Диагностика дефектов", fontWeight = FontWeight.Bold)
            OutlinedTextField(value = issue, onValueChange = { issue = it }, label = { Text("Опишите проблему (porosity, cracks, spatter...)") }, modifier = Modifier.fillMaxWidth())
            Button(onClick = { tips = SmartGuide.diagnose(issue) }) { Text("Диагностировать") }
            tips.forEach { tip -> Text("• $tip", color = TextPrimary) }
        }
    }
}

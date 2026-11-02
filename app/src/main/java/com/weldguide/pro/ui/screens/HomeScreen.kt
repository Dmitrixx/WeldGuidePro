package com.weldguide.pro.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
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
    val completedIds by progressVm.completedIds.collectAsStateWithLifecycle()
    val weakCategories by progressVm.weakCategories.collectAsStateWithLifecycle()
    val streak by progressVm.streakDays.collectAsStateWithLifecycle()
    val lastReviewed by progressVm.lastReviewed.collectAsStateWithLifecycle()
    val easeFactors by progressVm.easeFactors.collectAsStateWithLifecycle()
    val quizHistory by progressVm.quizHistory.collectAsStateWithLifecycle()
    val lastScore by progressVm.lastQuizScore.collectAsStateWithLifecycle()
    val lastTotal by progressVm.lastQuizTotal.collectAsStateWithLifecycle()

    var searchQuery by remember { mutableStateOf("") }
    val searchResults = remember(searchQuery) { SmartGuide.search(searchQuery) }
    val nextAction = remember(completedIds, weakCategories, lastReviewed, streak, easeFactors, quizHistory) {
        SmartGuide.nextBestAction(completedIds, weakCategories, lastReviewed, streak, easeFactors, quizHistory)
    }
    val dailyTip = remember(streak, weakCategories) { SmartGuide.dailyTip(streak, weakCategories) }

    var showCalc by remember { mutableStateOf(false) }
    var showDiag by remember { mutableStateOf(false) }
    var calcResult by remember { mutableStateOf<SmartGuide.WeldParams?>(null) }
    var diagResult by remember { mutableStateOf<SmartGuide.DiagnosisResult?>(null) }
    var material by remember { mutableStateOf("steel") }
    var process by remember { mutableStateOf("MIG") }
    var thickness by remember { mutableStateOf("3.0") }
    var wireDia by remember { mutableStateOf("1.0") }
    var position by remember { mutableStateOf("flat") }
    var jointType by remember { mutableStateOf("butt") }
    var goal by remember { mutableStateOf("none") }
    var symptom by remember { mutableStateOf("") }

    Column(Modifier.fillMaxSize()) {
        Surface(color = BgPanel, shadowElevation = 2.dp) {
            Column(Modifier.statusBarsPadding().padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("WeldGuide Pro", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 20.sp, modifier = Modifier.weight(1f))
                    TextButton(onClick = onQuizClick) { Text("Квиз", color = KukaOrange) }
                    TextButton(onClick = onSettingsClick) { Text("Настройки", color = TextSecondary) }
                }
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Поиск процедур, шагов, дефектов...") },
                    leadingIcon = { Icon(Icons.Rounded.Search, null) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search)
                )
            }
        }

        LazyColumn(Modifier.weight(1f).padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = BgCard)) {
                    Column(Modifier.padding(12.dp)) {
                        Text("Умная рекомендация", fontWeight = FontWeight.Bold, color = KukaOrange)
                        Text(nextAction, color = TextPrimary, fontSize = 14.sp)
                        Text("Серия: $streak дней | Квиз: $lastScore/$lastTotal", color = TextSecondary, fontSize = 12.sp)
                    }
                }
            }
            item {
                Card(colors = CardDefaults.cardColors(containerColor = BgCard)) {
                    Column(Modifier.padding(12.dp)) {
                        Text("Совет дня", fontWeight = FontWeight.SemiBold, color = TextPrimary)
                        Text(dailyTip, color = TextSecondary, fontSize = 13.sp)
                    }
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = { showCalc = true }, modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = KukaOrange)) {
                        Text("Калькулятор")
                    }
                    Button(onClick = { showDiag = true }, modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = BgElevated, contentColor = TextPrimary)) {
                        Text("Диагностика")
                    }
                }
            }
            if (searchQuery.isNotBlank()) {
                item { Text("Результаты поиска (${searchResults.size})", fontWeight = FontWeight.SemiBold, color = TextPrimary) }
                items(searchResults) { proc ->
                    ProcedureItem(proc, completedIds, onProcedureClick)
                }
            } else {
                item { Text("Процедуры (${allProcedures.size})", fontWeight = FontWeight.SemiBold, color = TextPrimary) }
                items(allProcedures) { proc ->
                    ProcedureItem(proc, completedIds, onProcedureClick)
                }
            }
            item { Spacer(Modifier.height(24.dp)) }
        }
    }

    if (showCalc) {
        AlertDialog(
            onDismissRequest = { showCalc = false },
            title = { Text("Калькулятор параметров") },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    Text("Материал: $material")
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
                        listOf("steel", "stainless", "duplex", "aluminum", "hsla", "galvanized", "cast", "copper", "titanium", "nickel", "magnesium", "inconel", "brass", "monel", "hastelloy", "carbon", "tool", "zircon", "tantalum", "cobalt", "bronze", "invar", "maraging", "superalloy", "austenitic", "ferritic").forEach { m ->
                            FilterChip(selected = material == m, onClick = { material = m }, label = { Text(m) })
                        }
                    }
                    Text("Процесс: $process")
                    Row { listOf("MIG", "TIG", "FCAW", "SAW").forEach { p ->
                        FilterChip(selected = process == p, onClick = { process = p }, label = { Text(p) })
                    } }
                    Text("Позиция: $position")
                    Row { listOf("flat", "horizontal", "vertical", "overhead").forEach { p ->
                        FilterChip(selected = position == p, onClick = { position = p }, label = { Text(p) })
                    } }
                    Text("Тип соединения: $jointType")
                    Row { listOf("butt", "fillet", "lap").forEach { j ->
                        FilterChip(selected = jointType == j, onClick = { jointType = j }, label = { Text(j) })
                    } }
                    Text("Цель оптимизации: $goal")
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState())) { listOf("none", "min_HI", "max_speed", "min_spatter", "root_pass", "min_distortion", "min_porosity", "min_crack", "max_penetration", "min_hydrogen", "min_undercut", "max_quality", "pulse_optimized", "min_burnthrough", "max_efficiency", "adaptive_risk", "clean_weld").forEach { g ->
                        FilterChip(selected = goal == g, onClick = { goal = g }, label = { Text(g) })
                    } }
                    OutlinedTextField(value = thickness, onValueChange = { thickness = it }, label = { Text("Толщина мм") })
                    OutlinedTextField(value = wireDia, onValueChange = { wireDia = it }, label = { Text("Диаметр проволоки мм") })
                    calcResult?.let { r ->
                        Spacer(Modifier.height(8.dp))
                        Text("${r.process}: ${r.currentA}, ${r.voltageV}", fontWeight = FontWeight.Bold)
                        if (r.goalApplied.isNotBlank()) Text("Цель: ${r.goalApplied}", fontSize = 12.sp, color = KukaOrange)
                        Text("Газ: ${r.gas}", fontSize = 12.sp)
                        Text("WFS: ${r.wireSpeed}", fontSize = 12.sp)
                        Text(r.notes, fontSize = 12.sp)
                        Text(r.heatInputNote, fontSize = 12.sp)
                        Text(r.travelSpeedNote, fontSize = 12.sp)
                        Text(r.stickOutNote, fontSize = 12.sp)
                        Text(r.gasFlowNote, fontSize = 12.sp)
                        Text(r.polarityNote, fontSize = 12.sp)
                        Text(r.adjustmentHint, fontSize = 12.sp, color = KukaOrange)
                        Text(r.pulseNote, fontSize = 12.sp, color = KukaOrange)
                        if (r.multiPassNote.isNotBlank()) Text(r.multiPassNote, fontSize = 12.sp, color = KukaOrange)
                        if (r.optimizationTips.isNotBlank()) Text("Советы: ${r.optimizationTips}", fontSize = 12.sp, color = Success)
                        if (r.preheatNote.isNotBlank()) Text(r.preheatNote, fontSize = 12.sp, color = KukaOrange)
                        if (r.predictiveTips.isNotBlank()) Text("Предиктивно: ${r.predictiveTips}", fontSize = 12.sp, color = KukaOrange)
                        if (r.riskScore > 0) Text("Risk score: ${r.riskScore}/100", fontSize = 12.sp, color = if (r.riskScore > 50) KukaOrange else Success)
                        Text("Уверенность: ${r.confidence}", fontSize = 11.sp, color = TextSecondary)
                        if (r.efficiencyNote.isNotBlank()) Text(r.efficiencyNote, fontSize = 11.sp, color = TextSecondary)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val th = thickness.toDoubleOrNull() ?: 3.0
                    val wd = wireDia.toDoubleOrNull() ?: 1.0
                    calcResult = SmartGuide.optimizeForGoal(material, process, th, wd, position, jointType, goal)
                }) { Text("Рассчитать") }
            },
            dismissButton = { TextButton(onClick = { showCalc = false }) { Text("Закрыть") } }
        )
    }

    if (showDiag) {
        AlertDialog(
            onDismissRequest = { showDiag = false },
            title = { Text("Диагностика по симптомам / коду") },
            text = {
                Column {
                    OutlinedTextField(value = symptom, onValueChange = { symptom = it }, label = { Text("Код или симптом (напр. 310, 106, 284, пористость, undercut, crack, TCP, wire feed, lack of fusion, collision)") })
                    diagResult?.let { d ->
                        Spacer(Modifier.height(8.dp))
                        Text("Серьёзность: ${d.severity} (${d.confidence}%)", fontWeight = FontWeight.Bold)
                        Text("Причины: ${d.likelyCauses.joinToString()}")
                        Text("Проверки: ${d.checks.joinToString()}")
                        Text(d.recommendedFix, color = KukaOrange)
                        if (d.relatedProcedures.isNotEmpty()) Text("Связанные процедуры: ${d.relatedProcedures.joinToString()}", fontSize = 12.sp, color = TextSecondary)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { diagResult = SmartGuide.diagnose(symptom) }) { Text("Диагностировать") }
            },
            dismissButton = { TextButton(onClick = { showDiag = false }) { Text("Закрыть") } }
        )
    }
}

@Composable
private fun ProcedureItem(proc: com.weldguide.pro.data.Procedure, completed: Set<String>, onClick: (String) -> Unit) {
    Card(
        onClick = { onClick(proc.id) },
        colors = CardDefaults.cardColors(containerColor = if (proc.id in completed) Success.copy(0.1f) else BgCard)
    ) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(proc.icon, fontSize = 24.sp)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(proc.title, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                Text(proc.subtitle, color = TextSecondary, fontSize = 12.sp)
            }
            if (proc.id in completed) Text("✓", color = Success)
        }
    }
}

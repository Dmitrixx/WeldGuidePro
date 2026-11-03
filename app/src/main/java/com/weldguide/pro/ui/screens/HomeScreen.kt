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

    val nextAction = remember(completedIds) {
        val unfinished = allProcedures.firstOrNull { it.id !in completedIds }
        unfinished?.title ?: "Все процедуры пройдены! Повторите квиз или изучите симулятор."
    }

    val dailyTip = remember { SmartGuide.dailyTip() }

    Column(Modifier.fillMaxSize()) {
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
                Card(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp), colors = CardDefaults.cardColors(containerColor = BgCard)) {
                    Column(Modifier.padding(12.dp)) {
                        Text("Следующее действие", fontWeight = FontWeight.SemiBold, color = KukaOrange)
                        Text(nextAction, color = TextPrimary)
                        Spacer(Modifier.height(8.dp))
                        Text("Совет дня: $dailyTip", fontSize = 12.sp, color = TextSecondary)
                    }
                }
            }

            item {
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
    var joint by remember { mutableStateOf("butt") }
    var wireDiam by remember { mutableStateOf("1.2") }
    var goal by remember { mutableStateOf("balanced") }
    var result by remember { mutableStateOf<SmartGuide.Recommendation?>(null) }

    val materials = SmartGuide.materialKeys()

    Card(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
        Column(Modifier.padding(12.dp)) {
            Text("Калькулятор параметров сварки", fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))

            OutlinedTextField(
                value = thickness,
                onValueChange = { thickness = it },
                label = { Text("Толщина, мм") },
                modifier = Modifier.fillMaxWidth()
            )

            Text("Процесс: $process", fontSize = 14.sp, modifier = Modifier.padding(top = 8.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                listOf("MIG", "TIG", "FCAW", "SMAW", "SAW", "PLASMA", "LASER").forEach { p ->
                    FilterChip(
                        selected = process == p,
                        onClick = { process = p },
                        label = { Text(p) },
                        modifier = Modifier.padding(2.dp)
                    )
                }
            }

            Text("Материал: $material", fontSize = 14.sp, modifier = Modifier.padding(top = 4.dp))
            var matExpanded by remember { mutableStateOf(false) }
            ExposedDropdownMenuBox(expanded = matExpanded, onExpandedChange = { matExpanded = it }) {
                OutlinedTextField(
                    value = material,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Материал") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = matExpanded) },
                    modifier = Modifier.menuAnchor().fillMaxWidth()
                )
                ExposedDropdownMenu(expanded = matExpanded, onDismissRequest = { matExpanded = false }) {
                    materials.forEach { mat ->
                        DropdownMenuItem(
                            text = { Text(mat) },
                            onClick = {
                                material = mat
                                matExpanded = false
                            }
                        )
                    }
                }
            }
            Text(SmartGuide.materialNote(material), fontSize = 11.sp, color = TextSecondary, modifier = Modifier.padding(top = 2.dp))

            Text("Позиция: $position", fontSize = 14.sp, modifier = Modifier.padding(top = 8.dp))
            Row {
                listOf("1G", "2G", "3G", "4G", "5G", "6G").forEach { p ->
                    FilterChip(
                        selected = position == p,
                        onClick = { position = p },
                        label = { Text(p) },
                        modifier = Modifier.padding(2.dp)
                    )
                }
            }

            Text("Соединение: $joint", fontSize = 14.sp)
            Row {
                listOf("butt", "fillet", "lap").forEach { j ->
                    FilterChip(
                        selected = joint == j,
                        onClick = { joint = j },
                        label = { Text(j) },
                        modifier = Modifier.padding(2.dp)
                    )
                }
            }

            OutlinedTextField(
                value = wireDiam,
                onValueChange = { wireDiam = it },
                label = { Text("Диаметр проволоки/электрода, мм") },
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
            )

            Text("Цель: $goal", fontSize = 14.sp, modifier = Modifier.padding(top = 4.dp))
            Row {
                listOf("balanced", "max_speed", "min_HI", "root_pass", "max_penetration", "low_spatter", "high_quality", "low_distortion", "pulsed").forEach { g ->
                    FilterChip(
                        selected = goal == g,
                        onClick = { goal = g },
                        label = { Text(g.replace("_", " ")) },
                        modifier = Modifier.padding(2.dp)
                    )
                }
            }

            Button(
                onClick = {
                    val t = thickness.toDoubleOrNull() ?: 5.0
                    val wd = wireDiam.toDoubleOrNull() ?: 1.2
                    result = SmartGuide.calculate(
                        SmartGuide.WeldParams(process, material, t, position, joint, wd, goal)
                    )
                },
                modifier = Modifier.padding(top = 12.dp)
            ) { Text("Рассчитать") }

            result?.let { r ->
                Spacer(Modifier.height(12.dp))
                Text("Ток: ${r.currentA} A", color = KukaOrange, fontWeight = FontWeight.SemiBold)
                Text("Напряжение: ${r.voltageV} V")
                Text("Тепловложение: ${r.heatInput} kJ/mm (с КПД)")
                Text("Скорость перемещения: ${r.travelSpeed} мм/мин")
                if (r.wfs > 0) Text("WFS: ${r.wfs} м/мин")
                r.depositionRate?.let { Text("Скорость наплавки: ~$it кг/ч", fontSize = 12.sp) }
                r.recommendedStickoutMm?.let { Text("Рекоменд. stickout: ~$it мм", fontSize = 12.sp) }
                r.polarity?.let { Text("Полярность: $it", fontSize = 12.sp) }
                r.interpassMaxC?.let { Text("Межпроходная t max: ~$it °C", fontSize = 12.sp, color = Warning) }
                r.fillerSuggestion?.let { Text("Присадка/электрод: $it", fontSize = 12.sp) }
                Text("Риск: ${r.riskScore}/100 | Уверенность: ${r.confidence}%")
                r.gasNote?.let { Text(it, fontSize = 12.sp, color = TextSecondary) }
                r.passesSuggestion?.let { Text(it, fontSize = 12.sp, color = Warning) }
                r.preheatNote?.let { Text(it, color = Warning) }
                Spacer(Modifier.height(4.dp))
                r.tips.forEach { tip -> Text("• $tip", fontSize = 12.sp, color = TextSecondary) }
                Text("Только учебная оценка. Не заменяет WPS.", fontSize = 10.sp, color = TextMuted, modifier = Modifier.padding(top = 4.dp))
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
            OutlinedTextField(
                value = issue,
                onValueChange = { issue = it },
                label = { Text("Опишите проблему (porosity, cracks, undercut, lack of fusion, overlap...)") },
                modifier = Modifier.fillMaxWidth()
            )
            Button(onClick = { tips = SmartGuide.diagnose(issue) }, modifier = Modifier.padding(top = 8.dp)) {
                Text("Диагностицировать")
            }
            tips.forEach { tip ->
                Text("• $tip", color = TextPrimary, modifier = Modifier.padding(vertical = 2.dp))
            }
        }
    }
}

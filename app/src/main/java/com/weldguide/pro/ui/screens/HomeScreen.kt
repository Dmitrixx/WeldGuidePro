package com.weldguide.pro.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.weldguide.pro.data.*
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
    val completedIds by progressVm.completedIds.collectAsStateWithLifecycle(emptySet())
    val lastOpened by progressVm.lastOpenedId.collectAsStateWithLifecycle(null)
    val streak by progressVm.streakDays.collectAsStateWithLifecycle(0)
    val lastReviewed by progressVm.lastReviewed.collectAsStateWithLifecycle(emptyMap())
    val easeFactors by progressVm.easeFactors.collectAsStateWithLifecycle(emptyMap())
    val weakCategories by progressVm.weakCategories.collectAsStateWithLifecycle(emptySet())
    var searchQuery by remember { mutableStateOf("") }
    var showCalculator by remember { mutableStateOf(false) }
    var showDiagnostics by remember { mutableStateOf(false) }

    val filtered = allProcedures.filter {
        SmartGuide.fuzzyMatch(searchQuery, "${it.title} ${it.subtitle} ${it.id}")
    }
    val due = remember(completedIds, lastReviewed, easeFactors) {
        SmartGuide.dueReviews(completedIds, lastReviewed, easeFactors)
    }
    val recommendations = remember(completedIds, weakCategories, due) {
        SmartGuide.smartRecommendations(completedIds, weakCategories, due)
    }

    Column(Modifier.fillMaxSize()) {
        Surface(color = BgPanel) {
            Row(
                Modifier.statusBarsPadding().padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("WeldGuide Pro", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 20.sp, modifier = Modifier.weight(1f))
                IconButton(onClick = onQuizClick) { Icon(Icons.Rounded.Quiz, "Квиз", tint = KukaOrange) }
                IconButton(onClick = onSettingsClick) { Icon(Icons.Rounded.Settings, "Настройки", tint = TextSecondary) }
            }
        }

        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(12.dp)) {
            Card(colors = CardDefaults.cardColors(containerColor = BgCard)) {
                Row(
                    Modifier.fillMaxWidth().padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("Прогресс", color = TextMuted, fontSize = 11.sp)
                        Text("${completedIds.size}/${allProcedures.size}", color = TextPrimary, fontWeight = FontWeight.Bold)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Серия", color = TextMuted, fontSize = 11.sp)
                        Text("$streak дн.", color = KukaOrange, fontWeight = FontWeight.Bold)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("Повторить", color = TextMuted, fontSize = 11.sp)
                        Text("${due.size}", color = if (due.isNotEmpty()) Warning else Success, fontWeight = FontWeight.Bold)
                    }
                }
            }
            Spacer(Modifier.height(8.dp))

            Card(colors = CardDefaults.cardColors(containerColor = BgCard)) {
                Text("Совет дня: ${SmartGuide.dailyTip()}", modifier = Modifier.padding(12.dp), color = TextSecondary, fontSize = 13.sp)
            }
            Spacer(Modifier.height(8.dp))

            if (recommendations.isNotEmpty()) {
                Card(colors = CardDefaults.cardColors(containerColor = BgElevated)) {
                    Column(Modifier.padding(12.dp)) {
                        Text("Умные рекомендации", fontWeight = FontWeight.Bold, color = TextPrimary, fontSize = 13.sp)
                        recommendations.forEach { rec ->
                            Text("• $rec", color = TextSecondary, fontSize = 12.sp)
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
            }

            if (due.isNotEmpty()) {
                val dueProc = allProcedures.find { it.id == due.first() }
                if (dueProc != null) {
                    OutlinedButton(
                        onClick = { onProcedureClick(due.first()) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Warning)
                    ) {
                        Text("Повторить: ${dueProc.title}")
                    }
                    Spacer(Modifier.height(8.dp))
                }
            }

            val nextId = SmartGuide.nextAction(completedIds, lastOpened)
            if (nextId != null) {
                val next = allProcedures.find { it.id == nextId }
                if (next != null) {
                    Button(onClick = { onProcedureClick(nextId) }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = KukaOrange)) {
                        Text("Продолжить: ${next.title}")
                    }
                }
            }
            if (weakCategories.isNotEmpty()) {
                Spacer(Modifier.height(4.dp))
                Text("Слабые темы: ${weakCategories.joinToString()}", color = TextMuted, fontSize = 12.sp)
            }
            Spacer(Modifier.height(8.dp))

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                label = { Text("Поиск процедур / коды (310, 106…)") },
                leadingIcon = { Icon(Icons.Rounded.Search, null) },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { showCalculator = !showCalculator }, modifier = Modifier.weight(1f)) { Text("Калькулятор") }
                Button(onClick = { showDiagnostics = !showDiagnostics }, modifier = Modifier.weight(1f)) { Text("Диагностика") }
            }

            if (showCalculator) {
                Spacer(Modifier.height(8.dp))
                CalculatorCard()
            }
            if (showDiagnostics) {
                Spacer(Modifier.height(8.dp))
                DiagnosticsCard()
            }

            Spacer(Modifier.height(12.dp))
            Text("Процедуры (${filtered.size})", color = TextPrimary, fontWeight = FontWeight.SemiBold)
            filtered.forEach { proc ->
                val done = proc.id in completedIds
                val isDue = proc.id in due
                Card(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    colors = CardDefaults.cardColors(containerColor = when {
                        isDue -> Warning.copy(alpha = 0.12f)
                        done -> BgElevated
                        else -> BgCard
                    }),
                    onClick = { onProcedureClick(proc.id) }
                ) {
                    Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(proc.icon, fontSize = 24.sp)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(proc.title, color = TextPrimary, fontWeight = FontWeight.SemiBold)
                            Text(proc.subtitle, color = TextSecondary, fontSize = 12.sp)
                        }
                        when {
                            isDue -> Text("↻", color = Warning)
                            done -> Text("✓", color = Success)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CalculatorCard() {
    var material by remember { mutableStateOf("mild_steel") }
    var thickness by remember { mutableStateOf("5.0") }
    var goal by remember { mutableStateOf("balanced") }
    var joint by remember { mutableStateOf(SmartGuide.JointType.BUTT) }
    var position by remember { mutableStateOf(SmartGuide.WeldPosition.PA) }
    var processOverride by remember { mutableStateOf<String?>(null) }
    val params = remember(material, thickness, goal, joint, position, processOverride) {
        val t = thickness.toDoubleOrNull() ?: 5.0
        SmartGuide.calculate(material, t, processOverride, goal, joint, position)
    }
    val matList = SmartGuide.materials.values.sortedBy { it.name }
    val riskColor = when {
        params.riskScore < 35 -> Success
        params.riskScore < 60 -> Warning
        else -> Danger
    }

    Card(colors = CardDefaults.cardColors(containerColor = BgCard)) {
        Column(Modifier.padding(12.dp)) {
            Text("Калькулятор сварки", fontWeight = FontWeight.Bold, color = TextPrimary)
            Text("Материал: ${SmartGuide.materials[material]?.name ?: material}", color = TextSecondary, fontSize = 12.sp)
            Column {
                matList.chunked(3).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.fillMaxWidth()) {
                        row.forEach { m ->
                            FilterChip(
                                selected = material == m.id,
                                onClick = { material = m.id },
                                label = { Text(m.name.take(14), fontSize = 9.sp) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
                    }
                }
            }
            OutlinedTextField(
                value = thickness,
                onValueChange = { thickness = it },
                label = { Text("Толщина мм") },
                modifier = Modifier.fillMaxWidth()
            )
            Text("Соединение", color = TextSecondary, fontSize = 12.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.fillMaxWidth()) {
                listOf(SmartGuide.JointType.BUTT, SmartGuide.JointType.FILLET, SmartGuide.JointType.LAP, SmartGuide.JointType.EDGE, SmartGuide.JointType.CORNER).forEach { j ->
                    FilterChip(selected = joint == j, onClick = { joint = j }, label = { Text(j.name, fontSize = 9.sp) })
                }
            }
            Text("Позиция ISO", color = TextSecondary, fontSize = 12.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.fillMaxWidth()) {
                SmartGuide.WeldPosition.values().forEach { p ->
                    FilterChip(selected = position == p, onClick = { position = p }, label = { Text(p.name, fontSize = 9.sp) })
                }
            }
            Text("Цель", color = TextSecondary, fontSize = 12.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.fillMaxWidth()) {
                listOf("balanced", "max_speed", "min_hi", "penetration", "low_spatter", "pulsed").forEach { g ->
                    FilterChip(selected = goal == g, onClick = { goal = g }, label = { Text(g, fontSize = 9.sp) })
                }
            }
            Text("Процесс (авто или вручную)", color = TextSecondary, fontSize = 12.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.fillMaxWidth()) {
                FilterChip(selected = processOverride == null, onClick = { processOverride = null }, label = { Text("Авто", fontSize = 9.sp) })
                listOf("MIG", "TIG", "FCAW", "MMA").forEach { p ->
                    FilterChip(selected = processOverride == p, onClick = { processOverride = p }, label = { Text(p, fontSize = 9.sp) })
                }
            }
            Spacer(Modifier.height(6.dp))
            HorizontalDivider(color = Border.copy(alpha = 0.3f))
            Spacer(Modifier.height(6.dp))
            Text("Процесс: ${params.process}${if (params.pulsed) " (pulsed)" else ""}", color = KukaOrange, fontWeight = FontWeight.SemiBold)
            Text("Ток: ${params.current} A | U: ${params.voltage} V | WFS: ${params.wfs}", color = TextSecondary)
            Text("Скорость: ${params.travelSpeed} мм/с | Arc energy: ${params.arcEnergy} кДж/мм", color = TextSecondary)
            Text("Heat Input (с η): ${params.heatInput} кДж/мм | Наплавка: ${params.depositionRate} кг/ч", color = TextSecondary)
            Text("Проволока: ${params.wireDiameter} мм | Проходов: ${params.passesEstimate}", color = TextSecondary)
            Text("Risk: ${params.riskScore}/100 | CE ≈ ${params.carbonEquivalent}", color = riskColor, fontWeight = FontWeight.SemiBold)
            Text("Cooling rate: ${params.coolingRate} | Hardness risk: ${params.hardnessRisk}", color = TextSecondary, fontSize = 12.sp)
            Text("Полярность: ${params.polarity} | Газ: ${params.gas} (${params.gasFlow})", color = TextSecondary)
            Text("Присадка: ${params.filler} | Stickout: ${params.stickout} мм", color = TextSecondary)
            params.preheatTemp?.let { Text("Preheat ориентир: ${it}°C", color = Warning, fontSize = 12.sp) }
            params.interpassTemp?.let { Text("Interpass ориентир: ${it}°C", color = Warning, fontSize = 12.sp) }
            Text("Углы: work ${params.workAngle}, travel ${params.travelAngle}", color = TextSecondary, fontSize = 12.sp)
            params.sequenceTip?.let { Text("Последовательность: $it", color = TextSecondary, fontSize = 12.sp) }
            if (params.multiPass) Text("Рекомендуется multi-pass", color = Warning, fontSize = 12.sp)
            Text("Ориентир времени (100 мм): ${params.estimatedTimeMin} мин | Стоимость ≈ ${params.estimatedCostEur} €", color = TextSecondary, fontSize = 12.sp)
            params.tips.forEach { tip -> Text("• $tip", fontSize = 12.sp, color = TextMuted) }
        }
    }
}

@Composable
private fun DiagnosticsCard() {
    var symptoms by remember { mutableStateOf("") }
    val diagnoses = remember(symptoms) { if (symptoms.isNotBlank()) SmartGuide.diagnose(symptoms) else emptyList() }
    val quickSymptoms = listOf(
        "поры", "подрез", "брызги", "непровар", "шлак",
        "прожог", "трещины", "underfill", "overlap", "кратер",
        "деформ", "arc blow", "wire stick", "310", "106",
        "314", "100", "150", "200", "320", "1", "10"
    )

    Card(colors = CardDefaults.cardColors(containerColor = BgCard)) {
        Column(Modifier.padding(12.dp)) {
            Text("Диагностика дефектов и кодов KUKA", fontWeight = FontWeight.Bold, color = TextPrimary)
            Text("Быстрый выбор:", color = TextSecondary, fontSize = 12.sp)
            Column {
                quickSymptoms.chunked(5).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.fillMaxWidth()) {
                        row.forEach { s ->
                            FilterChip(
                                selected = symptoms.contains(s, ignoreCase = true),
                                onClick = {
                                    symptoms = if (symptoms.contains(s, ignoreCase = true)) {
                                        symptoms.replace(s, "", ignoreCase = true).trim()
                                    } else {
                                        (symptoms + " " + s).trim()
                                    }
                                },
                                label = { Text(s, fontSize = 9.sp) }
                            )
                        }
                    }
                }
            }
            OutlinedTextField(
                value = symptoms,
                onValueChange = { symptoms = it },
                label = { Text("Симптом или код (310, 106, поры…)" ) },
                modifier = Modifier.fillMaxWidth()
            )
            if (diagnoses.isEmpty() && symptoms.isNotBlank()) {
                Text("Не найдено. Попробуйте: поры, 310, underfill, кратер, 320…", color = TextMuted, fontSize = 12.sp)
            }
            diagnoses.forEach { d ->
                Spacer(Modifier.height(6.dp))
                Text("${d.defect} (${d.probability}%)", color = KukaOrange, fontWeight = FontWeight.SemiBold)
                Text("Причины: ${d.causes.joinToString()}", fontSize = 12.sp, color = TextSecondary)
                Text("Исправления: ${d.fixes.joinToString()}", fontSize = 12.sp, color = TextSecondary)
            }
        }
    }
}

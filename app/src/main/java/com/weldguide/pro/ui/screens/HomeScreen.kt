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
    var searchQuery by remember { mutableStateOf("") }
    var showCalculator by remember { mutableStateOf(false) }
    var showDiagnostics by remember { mutableStateOf(false) }

    val filtered = allProcedures.filter {
        SmartGuide.fuzzyMatch(searchQuery, "${it.title} ${it.subtitle} ${it.id}")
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
                Text("Совет дня: ${SmartGuide.dailyTip()}", modifier = Modifier.padding(12.dp), color = TextSecondary, fontSize = 13.sp)
            }
            Spacer(Modifier.height(8.dp))

            val nextId = SmartGuide.nextAction(completedIds, lastOpened)
            if (nextId != null) {
                val next = allProcedures.find { it.id == nextId }
                if (next != null) {
                    Button(onClick = { onProcedureClick(nextId) }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = KukaOrange)) {
                        Text("Продолжить: ${next.title}")
                    }
                }
            }
            Spacer(Modifier.height(8.dp))

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                label = { Text("Поиск процедур") },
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
                Card(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    colors = CardDefaults.cardColors(containerColor = if (done) BgElevated else BgCard),
                    onClick = { onProcedureClick(proc.id) }
                ) {
                    Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(proc.icon, fontSize = 24.sp)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(proc.title, color = TextPrimary, fontWeight = FontWeight.SemiBold)
                            Text(proc.subtitle, color = TextSecondary, fontSize = 12.sp)
                        }
                        if (done) Text("✓", color = Success)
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
    val params = remember(material, thickness, goal, joint, position) {
        val t = thickness.toDoubleOrNull() ?: 5.0
        SmartGuide.calculate(material, t, null, goal, joint, position)
    }
    val matList = SmartGuide.materials.values.sortedBy { it.name }

    Card(colors = CardDefaults.cardColors(containerColor = BgCard)) {
        Column(Modifier.padding(12.dp)) {
            Text("Калькулятор сварки", fontWeight = FontWeight.Bold, color = TextPrimary)
            Text("Материал: ${SmartGuide.materials[material]?.name ?: material}", color = TextSecondary, fontSize = 12.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.fillMaxWidth()) {
                matList.take(6).forEach { m ->
                    FilterChip(
                        selected = material == m.id,
                        onClick = { material = m.id },
                        label = { Text(m.name.take(12), fontSize = 9.sp) }
                    )
                }
            }
            OutlinedTextField(value = thickness, onValueChange = { thickness = it }, label = { Text("Толщина мм") })
            Text("Соединение: $joint", color = TextSecondary, fontSize = 12.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.fillMaxWidth()) {
                listOf(SmartGuide.JointType.BUTT, SmartGuide.JointType.FILLET, SmartGuide.JointType.LAP, SmartGuide.JointType.EDGE, SmartGuide.JointType.CORNER).forEach { j ->
                    FilterChip(selected = joint == j, onClick = { joint = j }, label = { Text(j.name, fontSize = 9.sp) })
                }
            }
            Text("Позиция: $position", color = TextSecondary, fontSize = 12.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.fillMaxWidth()) {
                SmartGuide.WeldPosition.values().forEach { p ->
                    FilterChip(selected = position == p, onClick = { position = p }, label = { Text(p.name, fontSize = 9.sp) })
                }
            }
            Text("Цель: $goal", color = TextSecondary, fontSize = 12.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                listOf("balanced", "max_speed", "min_hi", "penetration", "low_spatter", "pulsed").forEach { g ->
                    FilterChip(selected = goal == g, onClick = { goal = g }, label = { Text(g, fontSize = 9.sp) })
                }
            }
            Spacer(Modifier.height(4.dp))
            Text("Процесс: ${params.process}${if (params.pulsed) " (pulsed)" else ""}", color = KukaOrange, fontWeight = FontWeight.SemiBold)
            Text("Ток: ${params.current} A | U: ${params.voltage} V | WFS: ${params.wfs}", color = TextSecondary)
            Text("Скорость: ${params.travelSpeed} мм/с | Arc energy: ${params.arcEnergy} кДж/мм", color = TextSecondary)
            Text("Heat Input (с η): ${params.heatInput} кДж/мм | Наплавка: ${params.depositionRate} кг/ч", color = TextSecondary)
            Text("Проволока: ${params.wireDiameter} мм | Risk: ${params.riskScore}/100 | Проходов: ${params.passesEstimate}", color = TextSecondary)
            Text("Полярность: ${params.polarity} | Газ: ${params.gas}", color = TextSecondary)
            Text("Присадка: ${params.filler} | Stickout: ${params.stickout} мм", color = TextSecondary)
            if (params.multiPass) Text("Рекомендуется multi-pass", color = Warning, fontSize = 12.sp)
            params.tips.forEach { tip -> Text("• $tip", fontSize = 12.sp, color = TextMuted) }
        }
    }
}

@Composable
private fun DiagnosticsCard() {
    var symptoms by remember { mutableStateOf("") }
    val diagnoses = remember(symptoms) { if (symptoms.isNotBlank()) SmartGuide.diagnose(symptoms) else emptyList() }
    Card(colors = CardDefaults.cardColors(containerColor = BgCard)) {
        Column(Modifier.padding(12.dp)) {
            Text("Диагностика дефектов", fontWeight = FontWeight.Bold, color = TextPrimary)
            OutlinedTextField(value = symptoms, onValueChange = { symptoms = it }, label = { Text("Опишите дефект (поры, трещины, подрез, шлак, прожог, недозаполнение...)") }, modifier = Modifier.fillMaxWidth())
            diagnoses.forEach { d ->
                Text("${d.defect} (${d.probability}%)", color = KukaOrange, fontWeight = FontWeight.SemiBold)
                Text("Причины: ${d.causes.joinToString()}", fontSize = 12.sp, color = TextSecondary)
                Text("Исправления: ${d.fixes.joinToString()}", fontSize = 12.sp, color = TextSecondary)
                Spacer(Modifier.height(4.dp))
            }
        }
    }
}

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
            Text("Умный офлайн-тренажёр KCP2 / KSS v1.21", color = TextSecondary, fontSize = 13.sp)
        }

        item {
            Card(shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = BgCard)) {
                Column(Modifier.padding(14.dp)) {
                    Text("Умный обзор", fontWeight = FontWeight.SemiBold, color = KukaOrange)
                    Spacer(Modifier.height(6.dp))
                    Text(nextAction, color = TextPrimary, fontSize = 14.sp)
                    Spacer(Modifier.height(8.dp))
                    Text("Совет дня: $tip", color = TextSecondary, fontSize = 12.sp)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Прогресс: ${completedIds.size}/${allProcedures.size} · Серия $streak дн." +
                            (avgScore?.let { " · Средний квиз $it%" } ?: ""),
                        color = TextMuted,
                        fontSize = 12.sp
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedButton(onClick = {
                        exportText = SmartGuide.exportProgressSummary(completedIds, streak, quizHistory, easeFactors)
                    }) { Text("Экспорт прогресса") }
                    if (exportText.isNotBlank()) {
                        Text(exportText, color = TextSecondary, fontSize = 11.sp, modifier = Modifier.padding(top = 6.dp))
                    }
                }
            }
        }

        item {
            Button(
                onClick = {
                    context.startActivity(Intent(context, SimulatorActivity::class.java))
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = KukaOrange)
            ) {
                Icon(Icons.Rounded.PlayArrow, null)
                Spacer(Modifier.width(8.dp))
                Text("Интерактивный пульт KCP2")
            }
        }

        item {
            OutlinedButton(onClick = onQuizClick, modifier = Modifier.fillMaxWidth()) {
                Text("Учебный квиз")
            }
        }

        // Diagnosis card
        item {
            Card(shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = BgCard)) {
                Column(Modifier.padding(14.dp)) {
                    Text("Диагностика по симптомам", fontWeight = FontWeight.SemiBold, color = TextPrimary)
                    Text("(эвристика, не заменяет сервис)", color = TextMuted, fontSize = 11.sp)
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = symptomText,
                        onValueChange = { symptomText = it },
                        label = { Text("Симптом / код / сообщение (напр. 314, encoder, E-STOP, porosity, spatter, crack, burn)") },
                        modifier = Modifier.fillMaxWidth(),
                        maxLines = 2
                    )
                    Button(onClick = {
                        diagnosis = SmartGuide.diagnose(symptomText)
                    }, enabled = symptomText.isNotBlank()) { Text("Диагностировать") }
                    diagnosis?.let { d ->
                        Spacer(Modifier.height(8.dp))
                        Text("Severity: ${d.severity.uppercase()}", color = if (d.severity == "high") Danger else TextPrimary, fontWeight = FontWeight.Medium)
                        Text("Вероятные причины:", fontWeight = FontWeight.SemiBold, color = TextPrimary)
                        d.likelyCauses.forEach { Text("• $it", color = TextSecondary, fontSize = 12.sp) }
                        Text("Проверки:", fontWeight = FontWeight.SemiBold, color = TextPrimary)
                        d.checks.forEach { Text("• $it", color = TextSecondary, fontSize = 12.sp) }
                        if (d.relatedProcedureIds.isNotEmpty()) {
                            Text("Связанные уроки:", fontWeight = FontWeight.SemiBold, color = TextPrimary)
                            d.relatedProcedureIds.forEach { id ->
                                val title = allProcedures.find { it.id == id }?.title ?: id
                                TextButton(onClick = { onProcedureClick(id) }) { Text(title) }
                            }
                        }
                    }
                }
            }
        }

        item {
            Card(shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = BgCard)) {
                Column(Modifier.padding(14.dp)) {
                    Text("Калькулятор стартовых параметров сварки", fontWeight = FontWeight.SemiBold, color = TextPrimary)
                    Text("(учебно, всегда сверяйтесь с WPS)", color = TextMuted, fontSize = 11.sp)
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("steel" to "Сталь", "stainless" to "Нерж", "aluminum" to "Алюм").forEach { (id, label) ->
                            FilterChip(
                                selected = material == id,
                                onClick = { material = id },
                                label = { Text(label) }
                            )
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("MIG", "TIG", "FCAW").forEach { p ->
                            FilterChip(
                                selected = process == p,
                                onClick = { process = p },
                                label = { Text(p) }
                            )
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("flat" to "Flat/1G", "horiz" to "Horiz", "vert" to "Vert", "over" to "Over").forEach { (id, label) ->
                            FilterChip(
                                selected = position == id,
                                onClick = { position = id },
                                label = { Text(label) }
                            )
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("butt" to "Стык", "fillet" to "Угол", "lap" to "Нахлёст").forEach { (id, label) ->
                            FilterChip(
                                selected = jointType == id,
                                onClick = { jointType = id },
                                label = { Text(label) }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = thickness,
                        onValueChange = { thickness = it },
                        label = { Text("Толщина, мм") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = stickOut,
                        onValueChange = { stickOut = it },
                        label = { Text("Вылет (stick-out), мм") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = wireDia,
                        onValueChange = { wireDia = it },
                        label = { Text("Диаметр проволоки, мм") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(onClick = {
                        val t = thickness.toDoubleOrNull() ?: 3.0
                        val so = stickOut.toDoubleOrNull() ?: 12.0
                        val wd = wireDia.toDoubleOrNull() ?: 1.0
                        weldResult = SmartGuide.recommendWeldParams(material, t, process, position, jointType, so, wd)
                    }) { Text("Рассчитать") }
                    weldResult?.let { r ->
                        Spacer(Modifier.height(8.dp))
                        Text("Процесс: ${r.process}", color = TextPrimary, fontWeight = FontWeight.Medium)
                        Text("Ток: ${r.currentA}", color = TextPrimary)
                        Text("Напряжение: ${r.voltageV}", color = TextPrimary)
                        Text("Скорость проволоки: ${r.wireSpeed}", color = TextPrimary)
                        Text("Газ: ${r.gas}", color = TextPrimary)
                        Text(r.notes, color = TextSecondary, fontSize = 12.sp)
                        if (r.heatInputNote.isNotBlank()) {
                            Text(r.heatInputNote, color = TextMuted, fontSize = 11.sp)
                        }
                        if (r.travelSpeedNote.isNotBlank()) {
                            Text(r.travelSpeedNote, color = TextMuted, fontSize = 11.sp)
                        }
                        if (r.stickOutNote.isNotBlank()) {
                            Text(r.stickOutNote, color = TextMuted, fontSize = 11.sp)
                        }
                        if (r.gasFlowNote.isNotBlank()) {
                            Text(r.gasFlowNote, color = TextMuted, fontSize = 11.sp)
                        }
                    }
                }
            }
        }

        item {
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                leadingIcon = { Icon(Icons.Rounded.Search, null) },
                placeholder = { Text("Поиск процедур...") },
                modifier = Modifier.fillMaxWidth()
            )
        }

        items(filtered) { proc ->
            val done = proc.id in completedIds
            Card(
                onClick = { onProcedureClick(proc.id) },
                shape = RoundedCornerShape(10.dp),
                colors = CardDefaults.cardColors(containerColor = if (done) BgElevated else BgCard)
            ) {
                Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(proc.icon, fontSize = 20.sp)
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

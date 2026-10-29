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
    val lastQuiz = quizHistory.lastOrNull()
    val lastQuizPct = if (lastQuiz != null && lastQuiz.second > 0) {
        lastQuiz.first * 100 / lastQuiz.second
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
            Text("Умный офлайн-тренажёр KCP2 / KSS v1.26", color = TextSecondary, fontSize = 13.sp)
        }

        item {
            Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = BgCard)) {
                Column(Modifier.padding(12.dp)) {
                    Text("Следующее действие", fontWeight = FontWeight.SemiBold, color = KukaOrange)
                    Text(nextAction, color = TextPrimary, fontSize = 14.sp)
                    val statsLine = buildString {
                        append("Серия: $streak дней")
                        append(" • Пройдено: ${completedIds.size}/${allProcedures.size}")
                        if (avgScore != null) append(" • Средний квиз: $avgScore%")
                        if (lastQuizPct != null) append(" • Последний: $lastQuizPct%")
                    }
                    Text(statsLine, color = TextSecondary, fontSize = 12.sp)
                    if (weakCategories.isNotEmpty()) {
                        Text(
                            "Слабые темы: ${weakCategories.joinToString(", ")}",
                            color = KukaOrange,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }
                    Text(tip, color = TextSecondary, fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp))
                }
            }
        }

        item {
            Button(
                onClick = {
                    context.startActivity(Intent(context, SimulatorActivity::class.java))
                },
                Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = KukaOrange)
            ) {
                Icon(Icons.Rounded.PlayArrow, null)
                Spacer(Modifier.width(8.dp))
                Text("Интерактивный пульт KCP2")
            }
        }

        item {
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                label = { Text("Поиск процедур") },
                leadingIcon = { Icon(Icons.Rounded.Search, null) },
                modifier = Modifier.fillMaxWidth()
            )
        }

        items(filtered.take(20)) { proc ->
            Card(
                onClick = { onProcedureClick(proc.id) },
                Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = BgCard)
            ) {
                Column(Modifier.padding(12.dp)) {
                    Text("${proc.icon} ${proc.title}", fontWeight = FontWeight.Medium, color = TextPrimary)
                    Text(proc.subtitle, color = TextSecondary, fontSize = 12.sp)
                    if (proc.id in completedIds) Text("✓ Пройдено", color = KukaOrange, fontSize = 11.sp)
                }
            }
        }

        item {
            Text("Калькулятор стартовых параметров", fontWeight = FontWeight.SemiBold, color = TextPrimary, modifier = Modifier.padding(top = 8.dp))
        }

        item {
            OutlinedTextField(value = material, onValueChange = { material = it }, label = { Text("Материал (steel/stainless/aluminum)") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = thickness, onValueChange = { thickness = it }, label = { Text("Толщина, мм") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = process, onValueChange = { process = it }, label = { Text("Процесс (MIG/TIG/FCAW)") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = position, onValueChange = { position = it }, label = { Text("Позиция (flat/vertical/overhead)") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = jointType, onValueChange = { jointType = it }, label = { Text("Соединение (butt/fillet/lap)") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = stickOut, onValueChange = { stickOut = it }, label = { Text("Stick-out, мм") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = wireDia, onValueChange = { wireDia = it }, label = { Text("Диаметр проволоки, мм") }, modifier = Modifier.fillMaxWidth())
            Button(onClick = {
                val t = thickness.toDoubleOrNull() ?: 3.0
                val so = stickOut.toDoubleOrNull() ?: 12.0
                val wd = wireDia.toDoubleOrNull() ?: 1.0
                weldResult = SmartGuide.recommendWeldParams(material, t, process, position, jointType, so, wd)
            }, Modifier.fillMaxWidth()) {
                Text("Рассчитать")
            }
        }

        weldResult?.let { r ->
            item {
                Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = BgCard)) {
                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Результат: ${r.process}", fontWeight = FontWeight.SemiBold, color = KukaOrange)
                        Text("Ток: ${r.currentA} • Напряжение: ${r.voltageV}")
                        Text("Проволока: ${r.wireSpeed} • Газ: ${r.gas}")
                        Text(r.polarityNote)
                        Text(r.heatInputNote)
                        Text(r.travelSpeedNote)
                        Text(r.stickOutNote)
                        Text(r.gasFlowNote)
                        if (r.depositionRateNote.isNotBlank()) Text(r.depositionRateNote)
                        if (r.preheatNote.isNotBlank()) Text(r.preheatNote, color = TextSecondary, fontSize = 12.sp)
                        if (r.interpassNote.isNotBlank()) Text(r.interpassNote, color = TextSecondary, fontSize = 12.sp)
                        if (r.adjustmentHint.isNotBlank()) Text("Подсказка: ${r.adjustmentHint}", color = KukaOrange)
                        Text(r.notes, fontSize = 12.sp, color = TextSecondary)
                    }
                }
            }
        }

        item {
            Text("Диагностика по симптомам / коду", fontWeight = FontWeight.SemiBold, color = TextPrimary, modifier = Modifier.padding(top = 8.dp))
        }

        item {
            OutlinedTextField(
                value = symptomText,
                onValueChange = { symptomText = it },
                label = { Text("Симптом или код (напр. 314, пористость, safety, непровар, брызги)") },
                modifier = Modifier.fillMaxWidth()
            )
            Button(onClick = { diagnosis = SmartGuide.diagnose(symptomText) }, Modifier.fillMaxWidth()) {
                Text("Диагностировать")
            }
        }

        diagnosis?.let { d ->
            item {
                Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = BgCard)) {
                    Column(Modifier.padding(12.dp)) {
                        Text("Severity: ${d.severity.uppercase()}", fontWeight = FontWeight.SemiBold, color = if (d.severity == "high") MaterialTheme.colorScheme.error else KukaOrange)
                        Text("Возможные причины:", fontWeight = FontWeight.Medium)
                        d.likelyCauses.forEach { Text("• $it") }
                        Text("Проверки:", fontWeight = FontWeight.Medium, modifier = Modifier.padding(top = 4.dp))
                        d.checks.forEach { Text("• $it") }
                        if (d.recommendedFix.isNotBlank()) {
                            Text("Рекомендация: ${d.recommendedFix}", fontWeight = FontWeight.Medium, color = KukaOrange, modifier = Modifier.padding(top = 4.dp))
                        }
                    }
                }
            }
        }

        item {
            Button(onClick = onQuizClick, Modifier.fillMaxWidth()) {
                Text("Учебный квиз")
            }
        }
    }
}

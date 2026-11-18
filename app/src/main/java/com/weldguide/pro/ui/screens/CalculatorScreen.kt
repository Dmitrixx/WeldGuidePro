package com.weldguide.pro.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.weldguide.pro.data.CalcHistoryRepository
import com.weldguide.pro.data.SmartGuide
import com.weldguide.pro.ui.theme.*
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalculatorScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val historyRepo = remember { CalcHistoryRepository(context) }
    val history by historyRepo.historyFlow.collectAsStateWithLifecycle(initialValue = emptyList())
    val scope = rememberCoroutineScope()

    var thickness by remember { mutableStateOf("8") }
    var materialId by remember { mutableStateOf("s235") }
    var processId by remember { mutableStateOf("mig") }
    var position by remember { mutableStateOf("PA") }
    var joint by remember { mutableStateOf("butt") }
    var wireDia by remember { mutableStateOf("1.2") }
    var multiPass by remember { mutableStateOf(false) }
    var diagnoseQuery by remember { mutableStateOf("") }
    var showHistory by remember { mutableStateOf(false) }

    var result by remember { mutableStateOf<SmartGuide.WeldRecommendation?>(null) }
    var diagnoses by remember { mutableStateOf<List<SmartGuide.DiagnosisResult>>(emptyList()) }

    val matExpanded = remember { mutableStateOf(false) }
    val procExpanded = remember { mutableStateOf(false) }
    val posExpanded = remember { mutableStateOf(false) }
    val jointExpanded = remember { mutableStateOf(false) }

    fun saveHistory(rec: SmartGuide.WeldRecommendation, t: Double) {
        scope.launch {
            historyRepo.addEntry(
                SmartGuide.CalcEntry(
                    timestamp = LocalDateTime.now(), materialId = materialId, thickness = t,
                    process = processId, hi = rec.heatInputKjMm, risk = rec.riskScore,
                    note = "${rec.currentA}A / ${rec.voltageV}V · ${rec.suggestedPasses} прох. · t8/5≈${rec.estimatedT85s}с" +
                        if (rec.optimized) " · opt" else ""
                )
            )
        }
    }

    fun runRecommend() {
        val t = thickness.toDoubleOrNull() ?: return
        val wd = wireDia.toDoubleOrNull() ?: 1.2
        val rec = SmartGuide.recommendParameters(
            thicknessMm = t, processId = processId, materialId = materialId,
            position = position, jointType = joint, wireDiaMm = wd, multiPass = multiPass
        )
        result = rec
        diagnoses = emptyList()
        saveHistory(rec, t)
    }

    fun runOptimize() {
        val t = thickness.toDoubleOrNull() ?: return
        val wd = wireDia.toDoubleOrNull() ?: 1.2
        val rec = SmartGuide.optimizeRecommendation(
            thicknessMm = t, processId = processId, materialId = materialId,
            position = position, jointType = joint, wireDiaMm = wd, multiPass = multiPass
        )
        result = rec
        diagnoses = emptyList()
        saveHistory(rec, t)
    }

    fun runDiagnose() {
        diagnoses = SmartGuide.diagnose(diagnoseQuery)
        result = null
    }

    Column(Modifier.fillMaxSize()) {
        Surface(color = BgPanel) {
            Row(Modifier.statusBarsPadding().padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Назад", tint = TextPrimary)
                }
                Text("Умный калькулятор", color = TextPrimary, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                IconButton(onClick = { showHistory = !showHistory }) {
                    Icon(Icons.Rounded.History, "История", tint = KukaOrange)
                }
            }
        }

        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(16.dp)) {
            Text("Параметры шва", fontWeight = FontWeight.SemiBold, color = KukaOrange, fontSize = 14.sp)
            Spacer(Modifier.height(8.dp))

            OutlinedTextField(
                value = thickness, onValueChange = { thickness = it.filter { c -> c.isDigit() || c == '.' } },
                label = { Text("Толщина, мм") }, singleLine = true, modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))

            ExposedDropdownMenuBox(expanded = matExpanded.value, onExpandedChange = { matExpanded.value = it }) {
                OutlinedTextField(
                    value = SmartGuide.materials.find { it.id == materialId }?.nameRu ?: materialId,
                    onValueChange = {}, readOnly = true, label = { Text("Материал") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(matExpanded.value) },
                    modifier = Modifier.menuAnchor().fillMaxWidth()
                )
                ExposedDropdownMenu(expanded = matExpanded.value, onDismissRequest = { matExpanded.value = false }) {
                    SmartGuide.materials.forEach { m ->
                        DropdownMenuItem(text = { Text(m.nameRu) }, onClick = { materialId = m.id; matExpanded.value = false })
                    }
                }
            }
            Spacer(Modifier.height(8.dp))

            ExposedDropdownMenuBox(expanded = procExpanded.value, onExpandedChange = { procExpanded.value = it }) {
                OutlinedTextField(
                    value = SmartGuide.processes.find { it.id == processId }?.name ?: processId,
                    onValueChange = {}, readOnly = true, label = { Text("Процесс") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(procExpanded.value) },
                    modifier = Modifier.menuAnchor().fillMaxWidth()
                )
                ExposedDropdownMenu(expanded = procExpanded.value, onDismissRequest = { procExpanded.value = false }) {
                    SmartGuide.processes.forEach { p ->
                        DropdownMenuItem(text = { Text(p.name) }, onClick = { processId = p.id; procExpanded.value = false })
                    }
                }
            }
            Spacer(Modifier.height(8.dp))

            ExposedDropdownMenuBox(expanded = posExpanded.value, onExpandedChange = { posExpanded.value = it }) {
                OutlinedTextField(
                    value = SmartGuide.positionNames().find { it.first == position }?.second ?: position,
                    onValueChange = {}, readOnly = true, label = { Text("Положение") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(posExpanded.value) },
                    modifier = Modifier.menuAnchor().fillMaxWidth()
                )
                ExposedDropdownMenu(expanded = posExpanded.value, onDismissRequest = { posExpanded.value = false }) {
                    SmartGuide.positionNames().forEach { (id, name) ->
                        DropdownMenuItem(text = { Text(name) }, onClick = { position = id; posExpanded.value = false })
                    }
                }
            }
            Spacer(Modifier.height(8.dp))

            ExposedDropdownMenuBox(expanded = jointExpanded.value, onExpandedChange = { jointExpanded.value = it }) {
                OutlinedTextField(
                    value = SmartGuide.jointNames().find { it.first == joint }?.second ?: joint,
                    onValueChange = {}, readOnly = true, label = { Text("Тип соединения") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(jointExpanded.value) },
                    modifier = Modifier.menuAnchor().fillMaxWidth()
                )
                ExposedDropdownMenu(expanded = jointExpanded.value, onDismissRequest = { jointExpanded.value = false }) {
                    SmartGuide.jointNames().forEach { (id, name) ->
                        DropdownMenuItem(text = { Text(name) }, onClick = { joint = id; jointExpanded.value = false })
                    }
                }
            }
            Spacer(Modifier.height(8.dp))

            OutlinedTextField(
                value = wireDia, onValueChange = { wireDia = it.filter { c -> c.isDigit() || c == '.' } },
                label = { Text("Диаметр проволоки/электрода, мм") }, singleLine = true, modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = multiPass, onCheckedChange = { multiPass = it })
                Text("Многопроходная сварка", color = TextPrimary)
            }

            Spacer(Modifier.height(12.dp))
            Button(
                onClick = { runRecommend() }, modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = KukaOrange)
            ) {
                Icon(Icons.Rounded.Science, null)
                Spacer(Modifier.width(8.dp))
                Text("Рассчитать параметры")
            }
            Spacer(Modifier.height(8.dp))
            OutlinedButton(
                onClick = { runOptimize() }, modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Rounded.AutoFixHigh, null, tint = KukaOrange)
                Spacer(Modifier.width(8.dp))
                Text("Оптимизировать (ниже риск / HI)")
            }

            result?.let { r ->
                Spacer(Modifier.height(16.dp))
                Card(colors = CardDefaults.cardColors(containerColor = BgCard)) {
                    Column(Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Рекомендация", fontWeight = FontWeight.Bold, color = KukaOrange, modifier = Modifier.weight(1f))
                            if (r.optimized) Text("OPT", color = Success, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                        Spacer(Modifier.height(8.dp))
                        Text("Ток: ${r.currentA} А", color = TextPrimary, fontWeight = FontWeight.SemiBold)
                        Text("Напряжение: ${r.voltageV} В", color = TextPrimary)
                        r.wireFeedMpm?.let { Text("Скорость подачи: $it м/мин", color = TextPrimary) }
                        Text("Скорость перемещения: ~${r.travelSpeedCmMin} см/мин", color = TextPrimary)
                        Text("Тепловой ввод (HI): ${r.heatInputKjMm} кДж/мм", color = TextPrimary)
                        Text("Оценка t8/5: ≈${r.estimatedT85s} с", color = Info, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                        if (r.depositionKgH > 0) Text("Наплавка ≈ ${r.depositionKgH} кг/ч", color = TextSecondary, fontSize = 13.sp)
                        Text("Газ: ${r.gasFlowLpm} л/мин · Stick-out: ${r.stickOutMm}", color = TextSecondary, fontSize = 13.sp)
                        Text("Полярность: ${r.polarity}", color = TextSecondary, fontSize = 13.sp)
                        Text("Реком. диаметр: ${r.suggestedWireDiameter} мм", color = Info, fontSize = 13.sp)
                        if (r.suggestedFiller.isNotBlank()) Text("Присадочный: ${r.suggestedFiller}", color = Info, fontSize = 13.sp)
                        Spacer(Modifier.height(6.dp))
                        Text("Оптимальный HI: ${r.optimalHiRange}", color = Info, fontSize = 13.sp)
                        if (r.preheatTempC > 0) Text("Подогрев ≈ ${r.preheatTempC} °C", color = Warning, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                        Text("Подогрев: ${r.preheatNote}", color = Warning, fontSize = 13.sp)
                        Text("Макс. межслой: ${r.interpassMaxC} °C", color = Warning, fontSize = 13.sp)
                        Text("Проходов: ${r.suggestedPasses}", color = Info, fontSize = 13.sp)
                        Text("Риск: ${r.riskScore}/100 · Уверенность: ${r.confidence}%", color = if (r.riskScore > 50) Danger else Success, fontSize = 13.sp)
                        Spacer(Modifier.height(6.dp))
                        Text(r.multiPassAdvice, color = TextSecondary, fontSize = 12.sp)
                        Spacer(Modifier.height(4.dp))
                        r.notes.forEach { Text("• $it", color = TextMuted, fontSize = 12.sp) }
                    }
                }
            }

            Spacer(Modifier.height(24.dp))
            Text("Диагностика дефектов / кодов", fontWeight = FontWeight.SemiBold, color = KukaOrange, fontSize = 14.sp)
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = diagnoseQuery, onValueChange = { diagnoseQuery = it },
                label = { Text("Симптом или код (пористость, 310, undercut, трещина…)") },
                modifier = Modifier.fillMaxWidth(), singleLine = true
            )
            Spacer(Modifier.height(8.dp))
            OutlinedButton(onClick = { runDiagnose() }, modifier = Modifier.fillMaxWidth()) {
                Text("Диагностировать")
            }

            diagnoses.forEach { d ->
                Spacer(Modifier.height(10.dp))
                Card(colors = CardDefaults.cardColors(containerColor = BgCard)) {
                    Column(Modifier.padding(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(d.defect, fontWeight = FontWeight.Bold, color = TextPrimary, modifier = Modifier.weight(1f))
                            val sevColor = when (d.severity) { "critical", "high" -> Danger; "medium" -> Warning; else -> Success }
                            Text(d.severity.uppercase(), color = sevColor, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                        Spacer(Modifier.height(6.dp))
                        Text("Возможные причины:", color = TextSecondary, fontSize = 12.sp)
                        d.probableCauses.forEach { Text("• $it", color = TextPrimary, fontSize = 13.sp) }
                        Spacer(Modifier.height(4.dp))
                        Text("Чек-лист:", color = TextSecondary, fontSize = 12.sp)
                        d.checklist.forEach { Text("☐ $it", color = TextPrimary, fontSize = 13.sp) }
                        Spacer(Modifier.height(4.dp))
                        Text(d.tip, color = Info, fontSize = 12.sp)
                    }
                }
            }

            if (showHistory && history.isNotEmpty()) {
                Spacer(Modifier.height(24.dp))
                Text("История расчётов", fontWeight = FontWeight.SemiBold, color = KukaOrange, fontSize = 14.sp)
                Spacer(Modifier.height(8.dp))
                history.take(15).forEach { e ->
                    Card(colors = CardDefaults.cardColors(containerColor = BgElevated), modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp)) {
                        Column(Modifier.padding(10.dp)) {
                            Text(e.timestamp.format(DateTimeFormatter.ofPattern("dd.MM HH:mm")), color = TextMuted, fontSize = 11.sp)
                            Text("${e.materialId} · ${e.thickness} мм · ${e.process} · HI ${e.hi} · риск ${e.risk}", color = TextPrimary, fontSize = 13.sp)
                            if (e.note.isNotBlank()) Text(e.note, color = TextSecondary, fontSize = 12.sp)
                        }
                    }
                }
                TextButton(onClick = { scope.launch { historyRepo.clear() } }) {
                    Text("Очистить историю", color = Danger)
                }
            }

            Spacer(Modifier.height(24.dp))
            Text(
                "Все значения ориентировочные и учебные. Обязательно сверяйте с WPS, AWS D1.1 / ISO / EN 1011 и паспортом материала. Приложение не заменяет оценку рисков.",
                color = TextMuted, fontSize = 11.sp
            )
            Spacer(Modifier.height(32.dp))
        }
    }
}

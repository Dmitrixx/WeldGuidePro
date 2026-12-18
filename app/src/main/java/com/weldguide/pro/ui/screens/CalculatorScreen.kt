package com.weldguide.pro.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.weldguide.pro.data.SmartGuide
import com.weldguide.pro.ui.theme.KukaOrange
import com.weldguide.pro.ui.theme.TextPrimary
import com.weldguide.pro.ui.theme.TextSecondary
import java.time.LocalDateTime

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalculatorScreen(
    onBack: () -> Unit = {},
    history: List<SmartGuide.CalcEntry> = emptyList(),
    onAddHistory: (SmartGuide.CalcEntry) -> Unit = {}
) {
    var materialId by remember { mutableStateOf("s355") }
    var thickness by remember { mutableStateOf("8") }
    var process by remember { mutableStateOf("MIG") }
    var position by remember { mutableStateOf("PA") }
    var joint by remember { mutableStateOf("butt") }
    var wireDia by remember { mutableStateOf("1.2") }
    var result by remember { mutableStateOf<SmartGuide.Recommendation?>(null) }
    var diagnoseInput by remember { mutableStateOf("") }
    var diagnoseResult by remember { mutableStateOf("") }
    var calculatorInputError by remember { mutableStateOf("") }

    var matExpanded by remember { mutableStateOf(false) }
    var procExpanded by remember { mutableStateOf(false) }
    var posExpanded by remember { mutableStateOf(false) }
    var jointExpanded by remember { mutableStateOf(false) }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
        Text("Умный калькулятор", fontWeight = FontWeight.Bold, fontSize = 22.sp, color = TextPrimary)
        Spacer(Modifier.height(8.dp))
        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)) {
            Column(Modifier.padding(12.dp)) {
                Text("Только ориентировочная оценка — не WPS", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onErrorContainer)
                Spacer(Modifier.height(4.dp))
                Text(
                    "Ток, напряжение, скорость, газ, подогрев и t8/5 рассчитываются упрощёнными эвристиками. Их нельзя переносить на реальный пост как готовый режим. Настройки выбирают по действующей квалифицированной WPS, материалу/проволоке/газу и документации источника; индикатор риска не является вероятностью дефекта.",
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    fontSize = 12.sp
                )
            }
        }
        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = thickness,
            onValueChange = { thickness = it },
            label = { Text("Толщина, мм") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))

        // Material dropdown
        ExposedDropdownMenuBox(expanded = matExpanded, onExpandedChange = { matExpanded = it }) {
            OutlinedTextField(
                value = SmartGuide.materials.find { it.id == materialId }?.name ?: materialId,
                onValueChange = {},
                readOnly = true,
                label = { Text("Материал") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = matExpanded) },
                modifier = Modifier.menuAnchor().fillMaxWidth()
            )
            ExposedDropdownMenu(expanded = matExpanded, onDismissRequest = { matExpanded = false }) {
                SmartGuide.materials.forEach { mat ->
                    DropdownMenuItem(
                        text = { Text(mat.name) },
                        onClick = {
                            materialId = mat.id
                            matExpanded = false
                        }
                    )
                }
            }
        }
        Spacer(Modifier.height(8.dp))

        // Process
        ExposedDropdownMenuBox(expanded = procExpanded, onExpandedChange = { procExpanded = it }) {
            OutlinedTextField(
                value = process,
                onValueChange = {},
                readOnly = true,
                label = { Text("Процесс") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = procExpanded) },
                modifier = Modifier.menuAnchor().fillMaxWidth()
            )
            ExposedDropdownMenu(expanded = procExpanded, onDismissRequest = { procExpanded = false }) {
                SmartGuide.processes.forEach { p ->
                    DropdownMenuItem(text = { Text(p) }, onClick = { process = p; procExpanded = false })
                }
            }
        }
        Spacer(Modifier.height(8.dp))

        // Position
        ExposedDropdownMenuBox(expanded = posExpanded, onExpandedChange = { posExpanded = it }) {
            OutlinedTextField(
                value = position,
                onValueChange = {},
                readOnly = true,
                label = { Text("Позиция") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = posExpanded) },
                modifier = Modifier.menuAnchor().fillMaxWidth()
            )
            ExposedDropdownMenu(expanded = posExpanded, onDismissRequest = { posExpanded = false }) {
                SmartGuide.positions.forEach { p ->
                    DropdownMenuItem(text = { Text(p) }, onClick = { position = p; posExpanded = false })
                }
            }
        }
        Spacer(Modifier.height(8.dp))

        // Joint
        ExposedDropdownMenuBox(expanded = jointExpanded, onExpandedChange = { jointExpanded = it }) {
            OutlinedTextField(
                value = joint,
                onValueChange = {},
                readOnly = true,
                label = { Text("Тип соединения") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = jointExpanded) },
                modifier = Modifier.menuAnchor().fillMaxWidth()
            )
            ExposedDropdownMenu(expanded = jointExpanded, onDismissRequest = { jointExpanded = false }) {
                SmartGuide.joints.forEach { j ->
                    DropdownMenuItem(text = { Text(j) }, onClick = { joint = j; jointExpanded = false })
                }
            }
        }
        Spacer(Modifier.height(8.dp))

        OutlinedTextField(
            value = wireDia,
            onValueChange = { wireDia = it },
            label = { Text("Диаметр проволоки, мм") },
            modifier = Modifier.fillMaxWidth()
        )
        if (calculatorInputError.isNotBlank()) {
            Text(calculatorInputError, color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
        }
        Spacer(Modifier.height(12.dp))

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = {
                val t = thickness.replace(',', '.').toDoubleOrNull()
                val wd = wireDia.replace(',', '.').toDoubleOrNull()
                if (t == null || t !in 1.0..40.0 || wd == null || wd !in 0.8..2.4) {
                    calculatorInputError = "Введите толщину от 1 до 40 мм и диаметр проволоки от 0,8 до 2,4 мм."
                    result = null
                } else {
                    calculatorInputError = ""
                    result = SmartGuide.recommendParameters(materialId, t, process, position, joint, wd)
                    result?.let { r ->
                        onAddHistory(SmartGuide.CalcEntry(LocalDateTime.now(), materialId, t, process, r.hi, r.risk))
                    }
                }
            }) { Text("Рассчитать") }

            Button(onClick = {
                result = result?.let { SmartGuide.optimizeRecommendation(it) }
            }, enabled = result != null) { Text("Условный сценарий") }
        }

        result?.let { r ->
            Spacer(Modifier.height(16.dp))
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                Column(Modifier.padding(12.dp)) {
                    Text("Условный расчёт — не WPS", fontWeight = FontWeight.SemiBold, color = KukaOrange)
                    Text("Ток: ${r.current} A | Напр.: ${r.voltage} V")
                    Text("Скорость: ${r.travelSpeed} мм/мин | HI: ${r.hi} кДж/мм")
                    Text("t8/5 (оценка): ${r.t85} с | Подогрев (оценка): ${r.preheat} °C")
                    Text("Межпроходная: ${r.interpassTemp} °C | Газ: ${r.gasType} (${r.gasFlow} л/мин)")
                    if (r.wireFeedSpeed > 0) Text("Скорость проволоки: ${r.wireFeedSpeed} м/мин | Вылет: ${r.stickOut} мм")
                    if (r.depositionRate > 0) Text("Скорость наплавки: ${r.depositionRate} кг/ч")
                    Text("Реком. диам. проволоки: ${r.recommendedWireDia} мм")
                    Text("Присадка: ${r.filler} | Полярность: ${r.polarity}")
                    Text("Условный индикатор: ${r.risk}/100 (не вероятность дефекта)", color = if (r.risk > 60) MaterialTheme.colorScheme.error else TextPrimary)
                    if (r.multiPass) Text("Рекомендуется многопроходная сварка")
                    Spacer(Modifier.height(8.dp))
                    Text("Инсайты:", fontWeight = FontWeight.Medium)
                    r.insights.forEach { Text("• $it", fontSize = 13.sp) }
                    Spacer(Modifier.height(4.dp))
                    Text("Факторы для проверки:", fontWeight = FontWeight.Medium)
                    r.predictedDefects.forEach { Text("• $it", fontSize = 13.sp, color = TextSecondary) }
                }
            }
        }

        Spacer(Modifier.height(16.dp))
        Text("Диагностика дефекта / кода KUKA", fontWeight = FontWeight.SemiBold)
        OutlinedTextField(
            value = diagnoseInput,
            onValueChange = { diagnoseInput = it },
            label = { Text("Описание или код") },
            modifier = Modifier.fillMaxWidth()
        )
        Button(onClick = { diagnoseResult = SmartGuide.diagnose(diagnoseInput) }) { Text("Диагностировать") }
        if (diagnoseResult.isNotBlank()) {
            Text(diagnoseResult, modifier = Modifier.padding(top = 8.dp), color = TextPrimary)
        }

        if (history.isNotEmpty()) {
            Spacer(Modifier.height(16.dp))
            Text("История (последние)", fontWeight = FontWeight.SemiBold)
            history.take(5).forEach { e ->
                Text("${e.timestamp.toLocalDate()} ${e.materialId} ${e.thickness}мм ${e.process} HI=${e.hi} риск=${e.risk}", fontSize = 12.sp, color = TextSecondary)
            }
        }
    }
}

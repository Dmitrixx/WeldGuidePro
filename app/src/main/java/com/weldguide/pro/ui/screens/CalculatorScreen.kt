package com.weldguide.pro.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.weldguide.pro.data.SmartGuide
import com.weldguide.pro.ui.theme.*
import java.time.LocalDateTime

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalculatorScreen(onBack: () -> Unit) {
    var materialId by remember { mutableStateOf("cs_low") }
    var thickness by remember { mutableStateOf("10") }
    var process by remember { mutableStateOf("MIG") }
    var jointType by remember { mutableStateOf("butt") }
    var position by remember { mutableStateOf("1G") }

    var voltage by remember { mutableStateOf("22") }
    var current by remember { mutableStateOf("180") }
    var speed by remember { mutableStateOf("300") }

    var c by remember { mutableStateOf("0.20") }
    var mn by remember { mutableStateOf("1.0") }
    var hydrogenLow by remember { mutableStateOf(true) }
    var restraint by remember { mutableStateOf("medium") }

    var defectText by remember { mutableStateOf("") }
    var length by remember { mutableStateOf("1000") }

    var materialExpanded by remember { mutableStateOf(false) }
    var processExpanded by remember { mutableStateOf(false) }
    var jointExpanded by remember { mutableStateOf(false) }
    var positionExpanded by remember { mutableStateOf(false) }

    val mat = SmartGuide.findMaterial(materialId)
    val th = thickness.toDoubleOrNull() ?: 10.0
    val u = voltage.toDoubleOrNull() ?: 22.0
    val i = current.toDoubleOrNull() ?: 180.0
    val sp = speed.toDoubleOrNull() ?: 300.0
    val len = length.toDoubleOrNull() ?: 1000.0

    val hi = SmartGuide.heatInput(u, i, sp, process)
    val (t85, tNote) = SmartGuide.estimateCoolingTime(hi, th, 0, materialId, position)
    val ce = SmartGuide.carbonEquivalent(c.toDoubleOrNull() ?: 0.2, mn.toDoubleOrNull() ?: 1.0)
    val preheat = SmartGuide.recommendedPreheat(ce, th, hydrogenLow, restraint, position)
    val (riskScore, riskText) = SmartGuide.calculateOverallRisk(ce, th, hydrogenLow, position, materialId)
    val wfs = SmartGuide.wireFeedSpeed(i, mat.typicalWireDiameter, process)
    val dep = SmartGuide.depositionRate(wfs, mat.typicalWireDiameter)
    val rec = SmartGuide.recommendParameters(materialId, th, process, jointType, position)
    val filler = SmartGuide.estimateFillerConsumption(len, th, jointType, process)
    val diagnosis = if (defectText.isNotBlank()) SmartGuide.diagnoseDefect(defectText) else "Введите описание дефекта"
    val (optHi, optNote) = SmartGuide.suggestOptimalHeatInput(materialId, th, process)

    Column(Modifier.fillMaxSize()) {
        Surface(color = BgPanel) {
            Row(
                Modifier.statusBarsPadding().padding(8.dp),
                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Назад", tint = TextPrimary)
                }
                Text("Умный калькулятор", color = TextPrimary, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            }
        }

        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("Материал и условия", fontWeight = FontWeight.Bold, color = KukaOrange)

            ExposedDropdownMenuBox(expanded = materialExpanded, onExpandedChange = { materialExpanded = it }) {
                OutlinedTextField(
                    value = mat.name,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Материал") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = materialExpanded) },
                    modifier = Modifier.menuAnchor().fillMaxWidth()
                )
                ExposedDropdownMenu(expanded = materialExpanded, onDismissRequest = { materialExpanded = false }) {
                    SmartGuide.materials.forEach { m ->
                        DropdownMenuItem(
                            text = { Text(m.name) },
                            onClick = {
                                materialId = m.id
                                materialExpanded = false
                            }
                        )
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = thickness, onValueChange = { thickness = it }, label = { Text("Толщина мм") }, modifier = Modifier.weight(1f))
                ExposedDropdownMenuBox(expanded = processExpanded, onExpandedChange = { processExpanded = it }, modifier = Modifier.weight(1f)) {
                    OutlinedTextField(
                        value = process,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Процесс") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = processExpanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = processExpanded, onDismissRequest = { processExpanded = false }) {
                        listOf("MIG", "MAG", "TIG", "FCAW").forEach { p ->
                            DropdownMenuItem(text = { Text(p) }, onClick = { process = p; processExpanded = false })
                        }
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ExposedDropdownMenuBox(expanded = jointExpanded, onExpandedChange = { jointExpanded = it }, modifier = Modifier.weight(1f)) {
                    OutlinedTextField(
                        value = jointType,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Соединение") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = jointExpanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = jointExpanded, onDismissRequest = { jointExpanded = false }) {
                        listOf("butt", "fillet", "groove").forEach { j ->
                            DropdownMenuItem(text = { Text(j) }, onClick = { jointType = j; jointExpanded = false })
                        }
                    }
                }
                ExposedDropdownMenuBox(expanded = positionExpanded, onExpandedChange = { positionExpanded = it }, modifier = Modifier.weight(1f)) {
                    OutlinedTextField(
                        value = position,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Положение") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = positionExpanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = positionExpanded, onDismissRequest = { positionExpanded = false }) {
                        listOf("1G", "2G", "3G", "4G").forEach { p ->
                            DropdownMenuItem(text = { Text(p) }, onClick = { position = p; positionExpanded = false })
                        }
                    }
                }
            }

            Text("1. Тепловложение + t8/5", fontWeight = FontWeight.Bold, color = KukaOrange)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = voltage, onValueChange = { voltage = it }, label = { Text("Напряжение В") }, modifier = Modifier.weight(1f))
                OutlinedTextField(value = current, onValueChange = { current = it }, label = { Text("Ток А") }, modifier = Modifier.weight(1f))
                OutlinedTextField(value = speed, onValueChange = { speed = it }, label = { Text("Скорость мм/мин") }, modifier = Modifier.weight(1f))
            }
            Text("HI: ${"%.2f".format(hi)} кДж/мм | Оптимальный: ${"%.2f".format(optHi)} ($optNote)", color = TextPrimary)
            Text("t8/5 ≈ ${"%.1f".format(t85)} с — $tNote", color = TextSecondary, fontSize = 12.sp)

            Button(onClick = {
                SmartGuide.addToHistory(
                    SmartGuide.CalcEntry(LocalDateTime.now(), materialId, th, process, hi, riskScore, "HI=$hi, risk=$riskScore")
                )
            }) {
                Text("Сохранить в историю")
            }

            val recent = SmartGuide.recentHistory(3)
            if (recent.isNotEmpty()) {
                Text("Последние расчёты:", fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                recent.forEach { e ->
                    Text("${e.timestamp.toLocalTime()} | ${e.materialId} ${e.thickness}мм ${e.process} | HI=${"%.2f".format(e.hi)} риск=${e.risk}", fontSize = 11.sp, color = TextMuted)
                }
            }

            Text("2. CE + подогрев + риск-скор", fontWeight = FontWeight.Bold, color = KukaOrange)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = c, onValueChange = { c = it }, label = { Text("C %") }, modifier = Modifier.weight(1f))
                OutlinedTextField(value = mn, onValueChange = { mn = it }, label = { Text("Mn %") }, modifier = Modifier.weight(1f))
            }
            Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                Checkbox(checked = hydrogenLow, onCheckedChange = { hydrogenLow = it })
                Text("Низкий водород")
            }
            Text("CE (IIW): ${"%.2f".format(ce)} | Подогрев: $preheat °C", color = TextPrimary)
            Text(riskText, color = if (riskScore > 50) Danger else TextSecondary, fontSize = 13.sp)

            Text("3. Скорость подачи + deposition", fontWeight = FontWeight.Bold, color = KukaOrange)
            Text("WFS ≈ ${"%.1f".format(wfs)} м/мин | Deposition ≈ ${"%.2f".format(dep)} кг/ч", color = TextPrimary)
            Text(SmartGuide.stickOutNote(mat.typicalWireDiameter, process), color = TextSecondary, fontSize = 12.sp)

            Text("4. Умные рекомендации параметров", fontWeight = FontWeight.Bold, color = KukaOrange)
            Text(rec, color = TextPrimary, fontSize = 13.sp)

            Text("5. Расход присадочного", fontWeight = FontWeight.Bold, color = KukaOrange)
            OutlinedTextField(value = length, onValueChange = { length = it }, label = { Text("Длина шва мм") }, modifier = Modifier.fillMaxWidth())
            Text("Ориентировочный расход: ${"%.1f".format(filler)} г", color = TextPrimary)

            Text("6. Диагностика дефектов", fontWeight = FontWeight.Bold, color = KukaOrange)
            OutlinedTextField(
                value = defectText,
                onValueChange = { defectText = it },
                label = { Text("Описание (поры, трещины, непровар, шлак...)") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2
            )
            Text(diagnosis, color = TextPrimary, fontSize = 13.sp)

            Spacer(Modifier.height(32.dp))
            Text("Все расчёты учебные и ориентировочные. Проверяйте по официальным WPS, AWS D1.1, ISO. История сессионная.", color = TextMuted, fontSize = 11.sp)
        }
    }
}

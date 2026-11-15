package com.weldguide.pro.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.horizontalScroll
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
import com.weldguide.pro.data.WeldParams
import com.weldguide.pro.ui.theme.*

@Composable
fun CalculatorScreen(onBack: () -> Unit) {
    var process by remember { mutableStateOf("MIG") }
    var materialId by remember { mutableStateOf("mild_steel") }
    var thickness by remember { mutableStateOf("6.0") }
    var jointType by remember { mutableStateOf("butt") }
    var position by remember { mutableStateOf("1G") }
    var wireDiam by remember { mutableStateOf("1.2") }
    var gas by remember { mutableStateOf("Ar/CO2") }
    var pulsed by remember { mutableStateOf(false) }
    var resultText by remember { mutableStateOf("") }
    var defectQuery by remember { mutableStateOf("") }
    var diagnoseText by remember { mutableStateOf("") }

    Column(Modifier.fillMaxSize()) {
        Surface(color = BgPanel) {
            Row(Modifier.statusBarsPadding().padding(8.dp), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Назад", tint = TextPrimary)
                }
                Text("Умный калькулятор v2.66", fontWeight = FontWeight.Bold, color = TextPrimary, fontSize = 18.sp)
            }
        }

        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(16.dp)) {
            Text("Параметры сварки (учебные)", fontWeight = FontWeight.SemiBold, color = KukaOrange)
            Spacer(Modifier.height(8.dp))

            Text("Процесс", color = TextSecondary, fontSize = 12.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("MIG", "TIG", "MMA", "FCAW", "SAW").forEach { p ->
                    FilterChip(selected = process == p, onClick = { process = p }, label = { Text(p) })
                }
            }
            Spacer(Modifier.height(8.dp))

            Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                Text("Импульсный режим", color = TextSecondary, fontSize = 12.sp, modifier = Modifier.weight(1f))
                Switch(checked = pulsed, onCheckedChange = { pulsed = it })
            }
            if (pulsed) {
                Text("Средний ток ~ -18%, лучше для Al и тонких листов", color = TextMuted, fontSize = 11.sp)
            }
            Spacer(Modifier.height(8.dp))

            Text("Материал", color = TextSecondary, fontSize = 12.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
                SmartGuide.materials.keys.sorted().forEach { mid ->
                    val name = SmartGuide.materials[mid]?.name ?: mid
                    FilterChip(selected = materialId == mid, onClick = { materialId = mid }, label = { Text(name.take(12)) })
                }
            }
            Spacer(Modifier.height(8.dp))

            OutlinedTextField(value = thickness, onValueChange = { thickness = it }, label = { Text("Толщина, мм") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = wireDiam, onValueChange = { wireDiam = it }, label = { Text("Диаметр проволоки, мм") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = gas, onValueChange = { gas = it }, label = { Text("Защитный газ") }, modifier = Modifier.fillMaxWidth())

            Text("Тип соединения / позиция", color = TextSecondary, fontSize = 12.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("butt", "fillet", "lap").forEach { j ->
                    FilterChip(selected = jointType == j, onClick = { jointType = j }, label = { Text(j) })
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("1G", "2F", "3G", "4G", "5G", "6G").forEach { pos ->
                    FilterChip(selected = position == pos, onClick = { position = pos }, label = { Text(pos) })
                }
            }

            Spacer(Modifier.height(12.dp))
            Button(onClick = {
                val th = thickness.toDoubleOrNull() ?: 6.0
                val wd = wireDiam.toDoubleOrNull() ?: 1.2
                val params = WeldParams(pulsed, process, materialId, th, jointType, position, wd, gas)
                val calc = SmartGuide.calculate(params)
                val brief = SmartGuide.shopBrief(params)
                resultText = buildString {
                    append("=== ОСНОВНЫЕ ПАРАМЕТРЫ ===\n")
                    append("Ток: ${calc.currentA.toInt()} A${if (pulsed) " (имп.)" else ""}\n")
                    append("Напряжение: ${"%.1f".format(calc.voltageV)} V\n")
                    append("WFS: ${"%.1f".format(calc.wfsMmin)} м/мин\n")
                    append("Скорость: ${calc.travelSpeedMmMin.toInt()} мм/мин\n")
                    append("HI: ${"%.2f".format(calc.heatInputKJmm)} кДж/мм (η=${"%.2f".format(calc.efficiency)})\n")
                    append("t8/5: ~${"%.1f".format(calc.t85Approx)} с\n")
                    append("Проходов: ~${calc.estimatedPasses}\n\n")
                    append("=== РИСКИ И РЕЖИМЫ ===\n")
                    append("Риск: ${calc.riskScore.toInt()}/100\n")
                    append("Подогрев: ${calc.preheatSuggestion}\n")
                    append("Interpass: ${calc.interpassSuggestion}\n")
                    append("Полярность: ${calc.polarity}\n")
                    append("Газ (ориентир): ${calc.gasFlowLmin.toInt()} л/мин\n")
                    append("Stick-out: ${calc.stickOutMm}\n\n")
                    append("=== РЕКОМЕНДАЦИИ ===\n")
                    append("Присадка: ${calc.fillerSuggestion}\n")
                    append("Подготовка кромок: ${calc.edgePrep}\n\n")
                    append("--- Цеховой бриф ---\n")
                    append(brief)
                    append("\n\nСоветы:\n")
                    calc.tips.forEach { append("• $it\n") }
                }
            }, colors = ButtonDefaults.buttonColors(containerColor = KukaOrange)) {
                Text("Рассчитать")
            }

            if (resultText.isNotEmpty()) {
                Spacer(Modifier.height(12.dp))
                Card(colors = CardDefaults.cardColors(containerColor = BgCard)) {
                    Text(resultText, modifier = Modifier.padding(12.dp), color = TextPrimary, fontSize = 13.sp)
                }
            }

            Spacer(Modifier.height(24.dp))
            Text("Диагностика дефекта", fontWeight = FontWeight.SemiBold, color = KukaOrange)
            OutlinedTextField(
                value = defectQuery,
                onValueChange = { defectQuery = it },
                label = { Text("Опишите дефект (поры, трещина, подрез, шлак, брызги, наплыв, водород...)") },
                modifier = Modifier.fillMaxWidth()
            )
            Button(onClick = {
                val diags = SmartGuide.diagnoseWithConfidence(defectQuery)
                diagnoseText = if (diags.isEmpty()) "Не найдено. Попробуйте: пористость, трещина, непровар, подрез, прожог, брызги, наплыв, шлак, водород, корень..."
                else diags.take(3).joinToString("\n\n") { d ->
                    "${d.defect.name} (уверенность ${d.confidence}%)\nПричины: ${d.defect.causes.joinToString()}\nИсправления: ${d.defect.fixes.joinToString()}"
                }
            }) { Text("Диагностировать") }

            if (diagnoseText.isNotEmpty()) {
                Spacer(Modifier.height(8.dp))
                Card(colors = CardDefaults.cardColors(containerColor = BgElevated)) {
                    Text(diagnoseText, modifier = Modifier.padding(12.dp), color = TextPrimary, fontSize = 13.sp)
                }
            }

            Spacer(Modifier.height(32.dp))
            Text("Все рекомендации учебные. Не заменяют WPS и квалификацию.", color = TextMuted, fontSize = 11.sp)
        }
    }
}
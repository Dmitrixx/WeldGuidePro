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

    val mat = SmartGuide.findMaterial(materialId)
    val th = thickness.toDoubleOrNull() ?: 10.0
    val u = voltage.toDoubleOrNull() ?: 22.0
    val i = current.toDoubleOrNull() ?: 180.0
    val sp = speed.toDoubleOrNull() ?: 300.0
    val len = length.toDoubleOrNull() ?: 1000.0

    val hi = SmartGuide.heatInput(u, i, sp)
    val (t85, tNote) = SmartGuide.estimateCoolingTime(hi, th, 0, materialId, position)
    val ce = SmartGuide.carbonEquivalent(c.toDoubleOrNull() ?: 0.2, mn.toDoubleOrNull() ?: 1.0)
    val preheat = SmartGuide.recommendedPreheat(ce, th, hydrogenLow, restraint, position)
    val (riskScore, riskText) = SmartGuide.calculateOverallRisk(ce, th, hydrogenLow, position, materialId)
    val wfs = SmartGuide.wireFeedSpeed(i, mat.typicalWireDiameter, process)
    val dep = SmartGuide.depositionRate(wfs, mat.typicalWireDiameter)
    val rec = SmartGuide.recommendParameters(materialId, th, process, jointType, position)
    val filler = SmartGuide.estimateFillerConsumption(len, th, jointType, process)
    val diagnosis = if (defectText.isNotBlank()) SmartGuide.diagnoseDefect(defectText) else "Введите описание дефекта"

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
            // Материал и базовые
            Text("Материал и условия", fontWeight = FontWeight.Bold, color = KukaOrange)
            OutlinedTextField(
                value = materialId,
                onValueChange = { materialId = it },
                label = { Text("ID материала (cs_low, hsla, ss304, duplex, al_general...)") },
                modifier = Modifier.fillMaxWidth()
            )
            Text("Выбран: ${mat.name}", color = TextSecondary, fontSize = 12.sp)

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = thickness, onValueChange = { thickness = it }, label = { Text("Толщина мм") }, modifier = Modifier.weight(1f))
                OutlinedTextField(value = process, onValueChange = { process = it }, label = { Text("Процесс MIG/TIG/FCAW") }, modifier = Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = jointType, onValueChange = { jointType = it }, label = { Text("Соединение butt/fillet") }, modifier = Modifier.weight(1f))
                OutlinedTextField(value = position, onValueChange = { position = it }, label = { Text("Положение 1G/2G/3G/4G") }, modifier = Modifier.weight(1f))
            }

            // Тепловложение
            Text("1. Тепловложение + t8/5", fontWeight = FontWeight.Bold, color = KukaOrange)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = voltage, onValueChange = { voltage = it }, label = { Text("Напряжение В") }, modifier = Modifier.weight(1f))
                OutlinedTextField(value = current, onValueChange = { current = it }, label = { Text("Ток А") }, modifier = Modifier.weight(1f))
                OutlinedTextField(value = speed, onValueChange = { speed = it }, label = { Text("Скорость мм/мин") }, modifier = Modifier.weight(1f))
            }
            Text("HI: ${"%.2f".format(hi)} кДж/мм | t8/5 ≈ ${"%.1f".format(t85)} с", color = TextPrimary)
            Text(tNote, color = TextSecondary, fontSize = 12.sp)

            // CE + подогрев + риск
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

            // WFS
            Text("3. Скорость подачи + deposition", fontWeight = FontWeight.Bold, color = KukaOrange)
            Text("WFS ≈ ${"%.1f".format(wfs)} м/мин | Deposition ≈ ${"%.2f".format(dep)} кг/ч", color = TextPrimary)
            Text(SmartGuide.stickOutNote(mat.typicalWireDiameter, process), color = TextSecondary, fontSize = 12.sp)

            // Рекомендации
            Text("4. Умные рекомендации параметров", fontWeight = FontWeight.Bold, color = KukaOrange)
            Text(rec, color = TextPrimary, fontSize = 13.sp)

            // Расход
            Text("5. Расход присадочного", fontWeight = FontWeight.Bold, color = KukaOrange)
            OutlinedTextField(value = length, onValueChange = { length = it }, label = { Text("Длина шва мм") }, modifier = Modifier.fillMaxWidth())
            Text("Ориентировочный расход: ${"%.1f".format(filler)} г", color = TextPrimary)

            // Диагностика
            Text("6. Диагностика дефектов", fontWeight = FontWeight.Bold, color = KukaOrange)
            OutlinedTextField(
                value = defectText,
                onValueChange = { defectText = it },
                label = { Text("Описание (поры, трещины, непровар...)") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2
            )
            Text(diagnosis, color = TextPrimary, fontSize = 13.sp)

            Spacer(Modifier.height(32.dp))
            Text("Все расчёты учебные и ориентировочные. Проверяйте по официальным WPS, AWS D1.1, ISO.", color = TextMuted, fontSize = 11.sp)
        }
    }
}

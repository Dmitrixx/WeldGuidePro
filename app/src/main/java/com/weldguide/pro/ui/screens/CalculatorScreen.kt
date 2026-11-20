package com.weldguide.pro.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
    var result by remember { mutableStateOf<SmartGuide.Recommendation?>(null) }
    var diagnoseInput by remember { mutableStateOf("") }
    var diagnoseResult by remember { mutableStateOf("") }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
        Text("Умный калькулятор", fontWeight = FontWeight.Bold, fontSize = 22.sp, color = TextPrimary)
        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = thickness,
            onValueChange = { thickness = it },
            label = { Text("Толщина, мм") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))

        Text("Материал: ${SmartGuide.materials.find { it.id == materialId }?.name ?: materialId}", color = TextSecondary)

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = {
                val t = thickness.toDoubleOrNull() ?: 5.0
                result = SmartGuide.recommendParameters(materialId, t, process, position, joint)
                result?.let { r ->
                    onAddHistory(SmartGuide.CalcEntry(LocalDateTime.now(), materialId, t, process, r.hi, r.risk))
                }
            }) { Text("Рассчитать") }

            Button(onClick = {
                result = result?.let { SmartGuide.optimizeRecommendation(it) }
            }, enabled = result != null) { Text("Оптимизировать") }
        }

        result?.let { r ->
            Spacer(Modifier.height(16.dp))
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                Column(Modifier.padding(12.dp)) {
                    Text("Рекомендация", fontWeight = FontWeight.SemiBold, color = KukaOrange)
                    Text("Ток: ${r.current} A | Напр.: ${r.voltage} V")
                    Text("Скорость: ${r.travelSpeed} мм/мин | HI: ${r.hi} кДж/мм")
                    Text("t8/5: ${r.t85} с | Подогрев: ${r.preheat} °C")
                    Text("Межпроходная: ${r.interpassTemp} °C | Газ: ${r.gasType} (${r.gasFlow} л/мин)")
                    if (r.wireFeedSpeed > 0) Text("Скорость проволоки: ${r.wireFeedSpeed} м/мин | Вылет: ${r.stickOut} мм")
                    Text("Присадка: ${r.filler} | Полярность: ${r.polarity}")
                    Text("Риск: ${r.risk}/100", color = if (r.risk > 60) MaterialTheme.colorScheme.error else TextPrimary)
                    if (r.multiPass) Text("Рекомендуется многопроходная сварка")
                    Spacer(Modifier.height(8.dp))
                    Text("Инсайты:", fontWeight = FontWeight.Medium)
                    r.insights.forEach { Text("• $it", fontSize = 13.sp) }
                    Spacer(Modifier.height(4.dp))
                    Text("Возможные дефекты:", fontWeight = FontWeight.Medium)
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

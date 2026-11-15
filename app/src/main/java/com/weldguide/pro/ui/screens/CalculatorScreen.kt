package com.weldguide.pro.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.weldguide.pro.data.SmartGuide
import com.weldguide.pro.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalculatorScreen(onBack: () -> Unit) {
    var voltage by remember { mutableStateOf("24.0") }
    var amperage by remember { mutableStateOf("180") }
    var speed by remember { mutableStateOf("300") }
    var efficiency by remember { mutableStateOf("0.8") }
    var heatResult by remember { mutableStateOf("") }
    var coolingResult by remember { mutableStateOf("") }

    var c by remember { mutableStateOf("0.20") }
    var mn by remember { mutableStateOf("1.0") }
    var si by remember { mutableStateOf("0.3") }
    var cr by remember { mutableStateOf("0.0") }
    var ni by remember { mutableStateOf("0.0") }
    var mo by remember { mutableStateOf("0.0") }
    var thickness by remember { mutableStateOf("12") }
    var hydrogenLow by remember { mutableStateOf(true) }
    var restraint by remember { mutableStateOf("normal") }
    var position by remember { mutableStateOf("flat") }
    var ceResult by remember { mutableStateOf("") }
    var preheatResult by remember { mutableStateOf("") }

    var defect by remember { mutableStateOf("пористость") }
    var diagnosis by remember { mutableStateOf("") }

    var selectedMaterial by remember { mutableStateOf(SmartGuide.materials.first().id) }
    var recThickness by remember { mutableStateOf("10") }
    var recProcess by remember { mutableStateOf("MIG") }
    var jointType by remember { mutableStateOf("butt") }
    var recPosition by remember { mutableStateOf("flat") }
    var recommendation by remember { mutableStateOf("") }

    var wireAmps by remember { mutableStateOf("180") }
    var wireDia by remember { mutableStateOf("1.2") }
    var wfsResult by remember { mutableStateOf("") }
    var depResult by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Умный калькулятор", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Rounded.ArrowBack, contentDescription = "Назад")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = BgPanel, titleContentColor = TextPrimary)
            )
        }
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Heat Input + Cooling
            Card(colors = CardDefaults.cardColors(containerColor = BgCard)) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Тепловложение и охлаждение", fontWeight = FontWeight.SemiBold, color = KukaOrange)
                    OutlinedTextField(value = voltage, onValueChange = { voltage = it }, label = { Text("Напряжение, В") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = amperage, onValueChange = { amperage = it }, label = { Text("Ток, А") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = speed, onValueChange = { speed = it }, label = { Text("Скорость, мм/мин") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = efficiency, onValueChange = { efficiency = it }, label = { Text("КПД η (0.7-0.9)") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = thickness, onValueChange = { thickness = it }, label = { Text("Толщина, мм (для t8/5)") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = position, onValueChange = { position = it }, label = { Text("Положение (flat/vertical/overhead)") }, modifier = Modifier.fillMaxWidth())
                    Button(onClick = {
                        val v = voltage.toDoubleOrNull() ?: 0.0
                        val a = amperage.toDoubleOrNull() ?: 0.0
                        val s = speed.toDoubleOrNull() ?: 1.0
                        val e = efficiency.toDoubleOrNull() ?: 0.8
                        val hi = SmartGuide.heatInput(v, a, s, e)
                        heatResult = String.format("Heat Input: %.2f кДж/мм (η=%.2f)", hi, e)
                        coolingResult = SmartGuide.estimateCoolingTime(hi, thickness.toDoubleOrNull() ?: 10.0, 20.0, position)
                    }, colors = ButtonDefaults.buttonColors(containerColor = KukaOrange)) { Text("Рассчитать") }
                    if (heatResult.isNotEmpty()) {
                        Text(heatResult, color = Success)
                        Text(coolingResult, color = Info)
                    }
                }
            }

            // CE + Preheat
            Card(colors = CardDefaults.cardColors(containerColor = BgCard)) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Углеродный эквивалент и подогрев", fontWeight = FontWeight.SemiBold, color = KukaOrange)
                    OutlinedTextField(value = c, onValueChange = { c = it }, label = { Text("C, %") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = mn, onValueChange = { mn = it }, label = { Text("Mn, %") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = si, onValueChange = { si = it }, label = { Text("Si, %") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = cr, onValueChange = { cr = it }, label = { Text("Cr, %") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = ni, onValueChange = { ni = it }, label = { Text("Ni, %") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = mo, onValueChange = { mo = it }, label = { Text("Mo, %") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = thickness, onValueChange = { thickness = it }, label = { Text("Толщина, мм") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = position, onValueChange = { position = it }, label = { Text("Положение (flat/vertical/overhead)") }, modifier = Modifier.fillMaxWidth())
                    Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                        Checkbox(checked = hydrogenLow, onCheckedChange = { hydrogenLow = it })
                        Text("Низководородные материалы")
                    }
                    OutlinedTextField(value = restraint, onValueChange = { restraint = it }, label = { Text("Скованность (normal/high)") }, modifier = Modifier.fillMaxWidth())
                    Button(onClick = {
                        val cc = c.toDoubleOrNull() ?: 0.0
                        val mm = mn.toDoubleOrNull() ?: 0.0
                        val ss = si.toDoubleOrNull() ?: 0.0
                        val crv = cr.toDoubleOrNull() ?: 0.0
                        val niv = ni.toDoubleOrNull() ?: 0.0
                        val mov = mo.toDoubleOrNull() ?: 0.0
                        val th = thickness.toDoubleOrNull() ?: 10.0
                        val ce = SmartGuide.carbonEquivalent(cc, mm, ss, crv, niv, mov)
                        val pcm = SmartGuide.carbonEquivalentPcm(cc, ss, mm, 0.0, niv, crv, mov, 0.0, 0.0)
                        val ph = SmartGuide.recommendedPreheat(ce, th, hydrogenLow, restraint, position)
                        ceResult = String.format("CE (IIW): %.3f | Pcm: %.3f", ce, pcm)
                        preheatResult = "Рекомендуемый подогрев: ${ph}°C"
                    }, colors = ButtonDefaults.buttonColors(containerColor = KukaOrange)) { Text("Рассчитать") }
                    if (ceResult.isNotEmpty()) {
                        Text(ceResult, color = Info)
                        Text(preheatResult, color = Warning)
                    }
                }
            }

            // Wire Feed Speed + Deposition
            Card(colors = CardDefaults.cardColors(containerColor = BgCard)) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Скорость подачи проволоки и deposition rate", fontWeight = FontWeight.SemiBold, color = KukaOrange)
                    OutlinedTextField(value = wireAmps, onValueChange = { wireAmps = it }, label = { Text("Ток, А") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = wireDia, onValueChange = { wireDia = it }, label = { Text("Диаметр проволоки, мм") }, modifier = Modifier.fillMaxWidth())
                    Button(onClick = {
                        val a = wireAmps.toDoubleOrNull() ?: 180.0
                        val d = wireDia.toDoubleOrNull() ?: 1.2
                        wfsResult = SmartGuide.wireFeedSpeed(a, d, recProcess)
                        depResult = SmartGuide.depositionRate(a, d, recProcess)
                    }, colors = ButtonDefaults.buttonColors(containerColor = KukaOrange)) { Text("Рассчитать") }
                    if (wfsResult.isNotEmpty()) {
                        Text(wfsResult, color = Success)
                        Text(depResult, color = Info)
                    }
                }
            }

            // Smart Recommendations
            Card(colors = CardDefaults.cardColors(containerColor = BgCard)) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Умные рекомендации параметров", fontWeight = FontWeight.SemiBold, color = KukaOrange)
                    var expanded by remember { mutableStateOf(false) }
                    Box {
                        OutlinedButton(onClick = { expanded = true }, modifier = Modifier.fillMaxWidth()) {
                            Text(SmartGuide.materials.find { it.id == selectedMaterial }?.name ?: "Материал")
                        }
                        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                            SmartGuide.materials.forEach { mat ->
                                DropdownMenuItem(text = { Text(mat.name) }, onClick = {
                                    selectedMaterial = mat.id
                                    expanded = false
                                })
                            }
                        }
                    }
                    OutlinedTextField(value = recThickness, onValueChange = { recThickness = it }, label = { Text("Толщина, мм") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = recProcess, onValueChange = { recProcess = it }, label = { Text("Процесс (MIG/TIG/STICK/FLUX)") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = jointType, onValueChange = { jointType = it }, label = { Text("Тип соединения (butt/fillet/lap/t)") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = recPosition, onValueChange = { recPosition = it }, label = { Text("Положение (flat/vertical/overhead)") }, modifier = Modifier.fillMaxWidth())
                    Button(onClick = {
                        val th = recThickness.toDoubleOrNull() ?: 10.0
                        recommendation = SmartGuide.smartRecommendation(selectedMaterial, th, recProcess, jointType, recPosition)
                    }, colors = ButtonDefaults.buttonColors(containerColor = KukaOrange)) { Text("Получить рекомендацию") }
                    if (recommendation.isNotEmpty()) Text(recommendation, color = TextPrimary, fontSize = 13.sp)
                }
            }

            // Defect Diagnosis
            Card(colors = CardDefaults.cardColors(containerColor = BgCard)) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Диагностика дефектов", fontWeight = FontWeight.SemiBold, color = KukaOrange)
                    OutlinedTextField(
                        value = defect,
                        onValueChange = { defect = it },
                        label = { Text("Дефект (пористость, трещина, непровар, брызги, шлак, прожог...)") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 2
                    )
                    Button(onClick = {
                        diagnosis = SmartGuide.diagnoseDefect(defect)
                    }, colors = ButtonDefaults.buttonColors(containerColor = KukaOrange)) { Text("Диагностировать") }
                    if (diagnosis.isNotEmpty()) Text(diagnosis, color = TextPrimary, fontSize = 13.sp)
                }
            }

            Text(
                "Все значения ориентировочные и учебные. Следуйте утверждённым WPS, нормам AWS D1.1 / ISO 9606 и инструкциям по безопасности. Приложение не заменяет квалифицированного специалиста и реальные тесты.",
                color = TextSecondary,
                fontSize = 12.sp
            )
        }
    }
}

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
    var heatResult by remember { mutableStateOf("") }

    var c by remember { mutableStateOf("0.20") }
    var mn by remember { mutableStateOf("1.0") }
    var si by remember { mutableStateOf("0.3") }
    var thickness by remember { mutableStateOf("12") }
    var ceResult by remember { mutableStateOf("") }
    var preheatResult by remember { mutableStateOf("") }

    var defect by remember { mutableStateOf("пористость") }
    var diagnosis by remember { mutableStateOf("") }

    var selectedMaterial by remember { mutableStateOf(SmartGuide.materials.first().id) }
    var recThickness by remember { mutableStateOf("10") }
    var recProcess by remember { mutableStateOf("MIG") }
    var recommendation by remember { mutableStateOf("") }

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
            Card(colors = CardDefaults.cardColors(containerColor = BgCard)) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Тепловложение (Heat Input)", fontWeight = FontWeight.SemiBold, color = KukaOrange)
                    OutlinedTextField(value = voltage, onValueChange = { voltage = it }, label = { Text("Напряжение, В") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = amperage, onValueChange = { amperage = it }, label = { Text("Ток, А") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = speed, onValueChange = { speed = it }, label = { Text("Скорость, мм/мин") }, modifier = Modifier.fillMaxWidth())
                    Button(onClick = {
                        val v = voltage.toDoubleOrNull() ?: 0.0
                        val a = amperage.toDoubleOrNull() ?: 0.0
                        val s = speed.toDoubleOrNull() ?: 1.0
                        val hi = SmartGuide.heatInput(v, a, s)
                        heatResult = String.format("Heat Input: %.2f кДж/мм (η=0.8)", hi)
                    }, colors = ButtonDefaults.buttonColors(containerColor = KukaOrange)) { Text("Рассчитать") }
                    if (heatResult.isNotEmpty()) Text(heatResult, color = Success)
                }
            }

            Card(colors = CardDefaults.cardColors(containerColor = BgCard)) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Углеродный эквивалент и подогрев", fontWeight = FontWeight.SemiBold, color = KukaOrange)
                    OutlinedTextField(value = c, onValueChange = { c = it }, label = { Text("C, %") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = mn, onValueChange = { mn = it }, label = { Text("Mn, %") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = si, onValueChange = { si = it }, label = { Text("Si, %") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = thickness, onValueChange = { thickness = it }, label = { Text("Толщина, мм") }, modifier = Modifier.fillMaxWidth())
                    Button(onClick = {
                        val cc = c.toDoubleOrNull() ?: 0.0
                        val mm = mn.toDoubleOrNull() ?: 0.0
                        val ss = si.toDoubleOrNull() ?: 0.0
                        val th = thickness.toDoubleOrNull() ?: 10.0
                        val ce = SmartGuide.carbonEquivalent(cc, mm, ss)
                        val ph = SmartGuide.recommendedPreheat(ce, th)
                        ceResult = String.format("CE (IIW): %.3f", ce)
                        preheatResult = "Рекомендуемый подогрев: ${ph}°C"
                    }, colors = ButtonDefaults.buttonColors(containerColor = KukaOrange)) { Text("Рассчитать") }
                    if (ceResult.isNotEmpty()) {
                        Text(ceResult, color = Info)
                        Text(preheatResult, color = Warning)
                    }
                }
            }

            Card(colors = CardDefaults.cardColors(containerColor = BgCard)) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Рекомендация параметров", fontWeight = FontWeight.SemiBold, color = KukaOrange)
                    var expanded by remember { mutableStateOf(false) }
                    Box {
                        OutlinedButton(onClick = { expanded = true }) {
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
                    OutlinedTextField(value = recProcess, onValueChange = { recProcess = it }, label = { Text("Процесс (MIG/TIG/STICK)") }, modifier = Modifier.fillMaxWidth())
                    Button(onClick = {
                        val th = recThickness.toDoubleOrNull() ?: 10.0
                        recommendation = SmartGuide.recommendParameters(selectedMaterial, th, recProcess)
                    }, colors = ButtonDefaults.buttonColors(containerColor = KukaOrange)) { Text("Получить рекомендацию") }
                    if (recommendation.isNotEmpty()) Text(recommendation, color = TextPrimary)
                }
            }

            Card(colors = CardDefaults.cardColors(containerColor = BgCard)) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Диагностика дефектов", fontWeight = FontWeight.SemiBold, color = KukaOrange)
                    OutlinedTextField(
                        value = defect,
                        onValueChange = { defect = it },
                        label = { Text("Дефект (пористость, трещина, непровар...)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(onClick = {
                        diagnosis = SmartGuide.diagnoseDefect(defect)
                    }, colors = ButtonDefaults.buttonColors(containerColor = KukaOrange)) { Text("Диагностировать") }
                    if (diagnosis.isNotEmpty()) Text(diagnosis, color = TextPrimary)
                }
            }

            Text(
                "Все значения ориентировочные и учебные. Следуйте утверждённым WPS, нормам и инструкциям по безопасности. Приложение не заменяет квалифицированного специалиста.",
                color = TextSecondary,
                fontSize = 12.sp
            )
        }
    }
}

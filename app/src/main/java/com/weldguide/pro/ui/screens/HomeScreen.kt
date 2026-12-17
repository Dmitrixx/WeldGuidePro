package com.weldguide.pro.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.weldguide.pro.data.AppSettings
import com.weldguide.pro.data.SmartGuide
import com.weldguide.pro.data.allProcedures
import com.weldguide.pro.ui.theme.*
import com.weldguide.pro.viewmodel.ProgressViewModel

private val categoryLabels = mapOf(
    "all" to "Все",
    "commissioning" to "Настройка KR C2",
    "wiring" to "Шина и E/A",
    "welding" to "Сварка и Q8p",
    "diagnostics" to "Коды ошибок",
    "interface" to "Пульт KCP2"
)

private val categoryOrder = listOf("commissioning", "wiring", "welding", "diagnostics", "interface")

@Composable
fun HomeScreen(
    settings: AppSettings,
    progressVm: ProgressViewModel,
    onProcedureClick: (String) -> Unit,
    onSettingsClick: () -> Unit,
    onCalculatorClick: () -> Unit,
    onSimulatorClick: () -> Unit
) {
    val completedIds by progressVm.completedIds.collectAsStateWithLifecycle()
    var search by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("all") }

    val filtered = allProcedures.filter { proc ->
        val matchesCategory = selectedCategory == "all" || proc.category == selectedCategory
        val matchesSearch = search.isBlank() ||
            proc.title.contains(search, ignoreCase = true) ||
            proc.subtitle.contains(search, ignoreCase = true) ||
            proc.steps.any { it.title.contains(search, ignoreCase = true) || it.text.contains(search, ignoreCase = true) }
        matchesCategory && matchesSearch
    }

    val grouped = filtered.groupBy { it.category }
    val sortedCategories = categoryOrder.filter { it in grouped.keys } +
        grouped.keys.filter { it !in categoryOrder }

    Column(Modifier.fillMaxSize().statusBarsPadding()) {
        // Top bar
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text("WeldGuide Pro", fontWeight = FontWeight.Bold, fontSize = 21.sp, color = TextPrimary)
                Text("KUKA KR C2 (KR2210) • SKS Q8p", color = KukaOrange, fontSize = 11.sp, fontWeight = FontWeight.Medium)
            }
            Row {
                TextButton(onClick = onSimulatorClick) {
                    Text("KCP2", color = KukaOrange, fontWeight = FontWeight.SemiBold)
                }
                IconButton(onClick = onCalculatorClick) {
                    Icon(Icons.Rounded.Calculate, "Калькулятор и диагностика", tint = KukaOrange)
                }
                IconButton(onClick = onSettingsClick) {
                    Icon(Icons.Rounded.Settings, "Настройки", tint = TextSecondary)
                }
            }
        }

        // Practical field note card
        Card(Modifier.padding(horizontal = 16.dp), colors = CardDefaults.cardColors(containerColor = BgCard)) {
            Column(Modifier.padding(12.dp)) {
                Text("Памятка наладчика", fontWeight = FontWeight.SemiBold, color = KukaOrange, fontSize = 12.sp)
                Spacer(Modifier.height(2.dp))
                Text(SmartGuide.dailyTip(), color = TextPrimary, fontSize = 13.sp)
                Spacer(Modifier.height(4.dp))
                Text(
                    "Инструкций: ${allProcedures.size} • Отмечено проверенными: ${completedIds.size}",
                    color = TextMuted,
                    fontSize = 11.sp
                )
            }
        }

        // Search
        OutlinedTextField(
            value = search,
            onValueChange = { search = it },
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
            placeholder = { Text("Поиск по кодам ошибок, OUT, Q8p, WAGO…") },
            leadingIcon = { Icon(Icons.Rounded.Search, null) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search)
        )

        // Category chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("all", "commissioning", "wiring", "welding", "diagnostics", "interface").forEach { key ->
                FilterChip(
                    selected = selectedCategory == key,
                    onClick = { selectedCategory = key },
                    label = { Text(categoryLabels[key] ?: key, fontSize = 12.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = KukaOrange,
                        selectedLabelColor = BgMain
                    )
                )
            }
        }

        Spacer(Modifier.height(6.dp))

        LazyColumn(Modifier.weight(1f).padding(horizontal = 16.dp)) {
            sortedCategories.forEach { cat ->
                val procs = grouped[cat].orEmpty()
                if (procs.isNotEmpty()) {
                    item {
                        Text(
                            categoryLabels[cat] ?: cat.replaceFirstChar { it.uppercase() },
                            fontWeight = FontWeight.Bold,
                            color = TextMuted,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(top = 10.dp, bottom = 4.dp)
                        )
                    }
                    items(procs, key = { it.id }) { proc ->
                        val checked = proc.id in completedIds
                        Card(
                            onClick = { onProcedureClick(proc.id) },
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            colors = CardDefaults.cardColors(containerColor = if (checked) BgElevated else BgCard)
                        ) {
                            Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text(proc.icon, fontSize = 22.sp)
                                Spacer(Modifier.width(12.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(proc.title, fontWeight = FontWeight.SemiBold, color = TextPrimary, fontSize = 14.sp)
                                    Text(proc.subtitle, color = TextSecondary, fontSize = 12.sp)
                                }
                                if (checked) Text("✓", color = Success, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}

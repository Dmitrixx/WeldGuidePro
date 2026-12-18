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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.weldguide.pro.data.AppSettings
import com.weldguide.pro.data.SmartGuide
import com.weldguide.pro.data.allProcedures
import com.weldguide.pro.ui.theme.*

private val categoryLabels = mapOf(
    "all" to "Все разделы",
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
    onProcedureClick: (String) -> Unit,
    onSettingsClick: () -> Unit,
    onCalculatorClick: () -> Unit,
    onSimulatorClick: () -> Unit
) {
    var search by rememberSaveable { mutableStateOf("") }
    var selectedCategory by rememberSaveable { mutableStateOf("all") }
    val textScale = if (settings.largeText) 1.18f else 1f
    val minTouch = if (settings.gloveMode) 56.dp else 48.dp

    val filtered = allProcedures.filter { proc ->
        val matchesCategory = selectedCategory == "all" || proc.category == selectedCategory
        val matchesSearch = search.isBlank() ||
            proc.title.contains(search, ignoreCase = true) ||
            proc.subtitle.contains(search, ignoreCase = true) ||
            proc.steps.any { step ->
                step.title.contains(search, ignoreCase = true) ||
                    step.text.contains(search, ignoreCase = true) ||
                    step.caption?.contains(search, ignoreCase = true) == true ||
                    step.msgText?.contains(search, ignoreCase = true) == true ||
                    step.checks.any { it.contains(search, ignoreCase = true) } ||
                    step.legend.any {
                        it.num.contains(search, ignoreCase = true) ||
                            it.title.contains(search, ignoreCase = true) ||
                            it.desc.contains(search, ignoreCase = true)
                    }
            }
        matchesCategory && matchesSearch
    }

    val grouped = filtered.groupBy { it.category }
    val sortedCategories = categoryOrder.filter { it in grouped.keys } +
        grouped.keys.filter { it !in categoryOrder }

    Column(Modifier.fillMaxSize().statusBarsPadding()) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(Modifier.weight(1f)) {
                Text("WeldGuide Pro", fontWeight = FontWeight.Bold, fontSize = (21 * textScale).sp, color = TextPrimary)
                Text("Справочник KUKA KR C2 • SKS Q8p", color = KukaOrange, fontSize = (11 * textScale).sp, fontWeight = FontWeight.Medium)
            }
            Row {
                TextButton(onClick = onSimulatorClick, modifier = Modifier.heightIn(min = minTouch)) {
                    Text("KCP2", color = KukaOrange, fontWeight = FontWeight.SemiBold)
                }
                IconButton(onClick = onCalculatorClick, modifier = Modifier.size(minTouch)) {
                    Icon(Icons.Rounded.Calculate, "Калькулятор и диагностика", tint = KukaOrange)
                }
                IconButton(onClick = onSettingsClick, modifier = Modifier.size(minTouch)) {
                    Icon(Icons.Rounded.Settings, "Настройки", tint = TextSecondary)
                }
            }
        }

        Card(Modifier.padding(horizontal = 16.dp), colors = CardDefaults.cardColors(containerColor = BgCard)) {
            Column(Modifier.padding(12.dp)) {
                Text("Быстрая памятка", fontWeight = FontWeight.SemiBold, color = KukaOrange, fontSize = (12 * textScale).sp)
                Spacer(Modifier.height(3.dp))
                Text(SmartGuide.dailyTip(), color = TextPrimary, fontSize = (13 * textScale).sp, lineHeight = (19 * textScale).sp)
                Spacer(Modifier.height(5.dp))
                Text(
                    "Офлайн-доступ • ${allProcedures.size} справочных разделов",
                    color = TextMuted,
                    fontSize = (11 * textScale).sp
                )
            }
        }

        OutlinedTextField(
            value = search,
            onValueChange = { search = it },
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
            placeholder = { Text("Поиск: TPA20, OUT 25, WAGO, Q8p…") },
            leadingIcon = { Icon(Icons.Rounded.Search, null) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search)
        )

        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("all", "commissioning", "wiring", "welding", "diagnostics", "interface").forEach { key ->
                FilterChip(
                    modifier = Modifier.heightIn(min = minTouch),
                    selected = selectedCategory == key,
                    onClick = { selectedCategory = key },
                    label = { Text(categoryLabels[key] ?: key, fontSize = (12 * textScale).sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = KukaOrange,
                        selectedLabelColor = BgMain
                    )
                )
            }
        }

        Spacer(Modifier.height(6.dp))

        LazyColumn(Modifier.weight(1f).padding(horizontal = 16.dp)) {
            if (filtered.isEmpty()) {
                item {
                    Text(
                        "Ничего не найдено. Проверьте код ошибки или измените запрос.",
                        color = TextSecondary,
                        fontSize = (14 * textScale).sp,
                        modifier = Modifier.fillMaxWidth().padding(vertical = 28.dp)
                    )
                }
            }
            sortedCategories.forEach { cat ->
                val procedures = grouped[cat].orEmpty()
                if (procedures.isNotEmpty()) {
                    item {
                        Text(
                            categoryLabels[cat] ?: cat.replaceFirstChar { it.uppercase() },
                            fontWeight = FontWeight.Bold,
                            color = TextMuted,
                            fontSize = (12 * textScale).sp,
                            modifier = Modifier.padding(top = 10.dp, bottom = 4.dp)
                        )
                    }
                    items(procedures, key = { it.id }) { procedure ->
                        Card(
                            onClick = { onProcedureClick(procedure.id) },
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            colors = CardDefaults.cardColors(containerColor = BgCard)
                        ) {
                            Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text(procedure.icon, fontSize = (22 * textScale).sp)
                                Spacer(Modifier.width(12.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(procedure.title, fontWeight = FontWeight.SemiBold, color = TextPrimary, fontSize = (14 * textScale).sp)
                                    Text(procedure.subtitle, color = TextSecondary, fontSize = (12 * textScale).sp)
                                }
                                Text("›", color = KukaOrange, fontSize = 22.sp)
                            }
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}

package com.weldguide.pro.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.weldguide.pro.R
import com.weldguide.pro.data.AppSettings
import com.weldguide.pro.data.SmartGuide
import com.weldguide.pro.data.allProcedures
import com.weldguide.pro.ui.theme.*
import com.weldguide.pro.viewmodel.ProgressViewModel

@Composable
fun HomeScreen(
    settings: AppSettings,
    progressVm: ProgressViewModel,
    onProcedureClick: (String) -> Unit,
    onSettingsClick: () -> Unit,
    onQuizClick: () -> Unit = {}
) {
    val completedIds by progressVm.completedIds.collectAsStateWithLifecycle()
    val weakCategories by progressVm.weakCategories.collectAsStateWithLifecycle()
    val lastQuizScore by progressVm.lastQuizScore.collectAsStateWithLifecycle()
    val lastQuizTotal by progressVm.lastQuizTotal.collectAsStateWithLifecycle()
    val streakDays by progressVm.streakDays.collectAsStateWithLifecycle()
    val bookmarks by progressVm.bookmarks.collectAsStateWithLifecycle()
    val lastReviewed by progressVm.lastReviewed.collectAsStateWithLifecycle()

    var searchQuery by remember { mutableStateOf("") }
    var selectedChip by remember { mutableStateOf("all") }

    val textScale = if (settings.largeText) 1.2f else 1f
    val minTouch = if (settings.gloveMode) 56.dp else 48.dp

    val insight = SmartGuide.smartInsight(completedIds, weakCategories, lastQuizScore, lastQuizTotal, streakDays)
    val dailyTip = SmartGuide.dailyTip(weakCategories, completedIds)
    val nextId = SmartGuide.adaptiveNext(completedIds, weakCategories, lastReviewed)
    val plan = SmartGuide.learningPlan(completedIds, weakCategories, lastReviewed)
    val reviews = SmartGuide.reviewRecommendations(completedIds, weakCategories, lastReviewed)
    val (done, total) = SmartGuide.overallProgress(completedIds)
    val daysLeft = SmartGuide.estimatedDaysToComplete(completedIds)
    val mastery = SmartGuide.categoryMastery(completedIds)

    val filtered = if (searchQuery.isNotBlank()) {
        SmartGuide.search(searchQuery)
    } else {
        allProcedures.filter { proc ->
            selectedChip == "all" || proc.category == selectedChip
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Surface(color = BgPanel, shadowElevation = 4.dp) {
            Column(Modifier.statusBarsPadding()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(KukaOrange),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("W", color = TextPrimary, fontWeight = FontWeight.Black, fontSize = 16.sp)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("WeldGuide Pro", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = (17 * textScale).sp)
                        Text(
                            stringResource(R.string.completed_count, completedIds.size, allProcedures.size),
                            color = TextSecondary,
                            fontSize = (11 * textScale).sp
                        )
                    }
                    IconButton(onClick = onSettingsClick, modifier = Modifier.size(minTouch)) {
                        Icon(Icons.Rounded.Settings, stringResource(R.string.settings), tint = TextSecondary)
                    }
                }

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text(stringResource(R.string.search_hint), color = TextMuted) },
                    leadingIcon = { Icon(Icons.Rounded.Search, null, tint = TextMuted) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = KukaOrange,
                        unfocusedBorderColor = Border,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    )
                )
            }
        }

        LazyColumn(Modifier.weight(1f).padding(horizontal = 12.dp)) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    colors = CardDefaults.cardColors(containerColor = BgCard)
                ) {
                    Column(Modifier.padding(12.dp)) {
                        Text("Умный обзор", fontWeight = FontWeight.Bold, color = TextPrimary)
                        Spacer(Modifier.height(4.dp))
                        Text(insight, color = TextSecondary, fontSize = 13.sp)
                        Spacer(Modifier.height(6.dp))
                        Text("💡 Совет дня: $dailyTip", color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                        Text("Оценка дней до завершения пути: ~$daysLeft", color = TextMuted, fontSize = 12.sp)
                        LinearProgressIndicator(
                            progress = { if (total > 0) done.toFloat() / total else 0f },
                            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                            color = KukaOrange
                        )
                        if (mastery.isNotEmpty()) {
                            Text("Mastery по категориям:", fontWeight = FontWeight.SemiBold, color = TextPrimary, fontSize = 12.sp)
                            mastery.entries.take(4).forEach { (cat, prog) ->
                                val (d, t) = prog
                                Text("$cat: $d/$t", fontSize = 11.sp, color = TextSecondary)
                            }
                        }
                        if (nextId != null) {
                            TextButton(onClick = { onProcedureClick(nextId) }) {
                                Text("Далее: ${allProcedures.find { it.id == nextId }?.title ?: nextId}", color = KukaOrange)
                            }
                        }
                        if (plan.isNotEmpty()) {
                            Text("План обучения:", fontWeight = FontWeight.SemiBold, color = TextPrimary, fontSize = 13.sp)
                            plan.forEach { (id, reason) ->
                                TextButton(onClick = { onProcedureClick(id) }) {
                                    Text("${allProcedures.find { it.id == id }?.title ?: id} — $reason", fontSize = 12.sp)
                                }
                            }
                        }
                        if (reviews.isNotEmpty()) {
                            Text("Повторить (слабые / давно):", fontWeight = FontWeight.SemiBold, color = TextPrimary, fontSize = 13.sp)
                            reviews.forEach { id ->
                                TextButton(onClick = { onProcedureClick(id) }) {
                                    Text(allProcedures.find { it.id == id }?.title ?: id, fontSize = 12.sp)
                                }
                            }
                        }
                        if (bookmarks.isNotEmpty()) {
                            Text("Закладки: ${bookmarks.size}", fontSize = 12.sp, color = TextMuted)
                        }
                        Button(
                            onClick = onQuizClick,
                            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = KukaOrange)
                        ) {
                            Text("Учебный квиз (${SmartGuide.adaptiveQuizCount(completedIds, weakCategories, lastQuizScore, lastQuizTotal)} вопр.)")
                        }
                    }
                }
            }

            item {
                LazyRow(Modifier.padding(vertical = 4.dp)) {
                    val chips = listOf("all" to "Все") + allProcedures.map { it.category }.distinct().map { it to it }
                    items(chips) { (id, label) ->
                        FilterChip(
                            selected = selectedChip == id,
                            onClick = { selectedChip = id },
                            label = { Text(label) },
                            modifier = Modifier.padding(end = 6.dp)
                        )
                    }
                }
            }

            items(filtered) { proc ->
                val completed = proc.id in completedIds
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .clickable { onProcedureClick(proc.id) },
                    colors = CardDefaults.cardColors(containerColor = BgCard)
                ) {
                    Row(
                        Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(proc.icon, fontSize = 20.sp)
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text(proc.title, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                            Text(proc.subtitle, fontSize = 12.sp, color = TextSecondary)
                        }
                        if (completed) {
                            Icon(Icons.Rounded.CheckCircle, null, tint = Success)
                        } else {
                            Icon(Icons.Rounded.ChevronRight, null, tint = TextMuted)
                        }
                    }
                }
            }
        }
    }
}

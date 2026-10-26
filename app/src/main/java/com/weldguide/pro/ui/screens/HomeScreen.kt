package com.weldguide.pro.ui.screens

import android.content.Intent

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
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Help
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.weldguide.pro.R
import com.weldguide.pro.SimulatorActivity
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
    val allSteps by progressVm.allSteps.collectAsStateWithLifecycle()
    val lastOpenedId by progressVm.lastOpenedId.collectAsStateWithLifecycle()
    val bookmarks by progressVm.bookmarks.collectAsStateWithLifecycle()
    val weakCategories by progressVm.weakCategories.collectAsStateWithLifecycle()
    val lastQuizScore by progressVm.lastQuizScore.collectAsStateWithLifecycle()
    val lastQuizTotal by progressVm.lastQuizTotal.collectAsStateWithLifecycle()
    var searchQuery by remember { mutableStateOf("") }
    var selectedChip by remember { mutableStateOf("all") }

    val textScale = if (settings.largeText) 1.2f else 1f
    val minTouch = if (settings.gloveMode) 56.dp else 48.dp
    val context = LocalContext.current

    val searched = if (searchQuery.isBlank()) allProcedures else SmartGuide.search(searchQuery)
    val filtered = searched.filter { proc ->
        selectedChip == "all" || proc.category == selectedChip
    }

    val nextRec = SmartGuide.adaptiveNext(completedIds, weakCategories)
    val plan = SmartGuide.learningPlan(completedIds, weakCategories, 4)
    val reviews = SmartGuide.reviewRecommendations(completedIds, weakCategories, 3)
    val inProg = SmartGuide.inProgress(completedIds, lastOpenedId, allSteps)
    val bookmarkedProcs = bookmarks.mapNotNull { id -> allProcedures.find { it.id == id } }
    val kssHint = if (searchQuery.isNotBlank()) SmartGuide.hintFor(searchQuery) else null
    val catProgress = SmartGuide.categoryProgress(completedIds)
    val insight = SmartGuide.smartInsight(completedIds, weakCategories, lastQuizScore, lastQuizTotal)
    val (done, total) = SmartGuide.overallProgress(completedIds)
    val overallPct = if (total > 0) done * 100 / total else 0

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
                    if (completedIds.isNotEmpty()) {
                        IconButton(onClick = onQuizClick, modifier = Modifier.size(minTouch)) {
                            Icon(Icons.Rounded.Help, "Квиз", tint = KukaOrange)
                        }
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
                        unfocusedTextColor = TextPrimary,
                        cursorColor = KukaOrange
                    ),
                    shape = RoundedCornerShape(12.dp)
                )

                val chips = listOf(
                    "all" to R.string.chip_all,
                    "interface" to R.string.chip_interface,
                    "wiring" to R.string.chip_wiring,
                    "welding" to R.string.chip_welding,
                    "commissioning" to R.string.chip_commissioning
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(chips) { (id, labelRes) ->
                        FilterChip(
                            selected = selectedChip == id,
                            onClick = { selectedChip = id },
                            label = { Text(stringResource(labelRes), fontSize = (13 * textScale).sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = KukaOrange,
                                selectedLabelColor = TextPrimary,
                                containerColor = BgCard,
                                labelColor = TextSecondary
                            )
                        )
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item(key = "kcp2_simulator_entry") {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { context.startActivity(Intent(context, SimulatorActivity::class.java)) },
                    color = KukaOrange.copy(alpha = 0.15f),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(11.dp))
                                .background(KukaOrange.copy(alpha = 0.18f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("K2", color = KukaOrange, fontWeight = FontWeight.Black, fontSize = 16.sp)
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text("Интерактивный пульт KCP2", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = (15 * textScale).sp)
                            Text("KRC2 · KSS 5.x · JOG · KRL · офлайн", color = TextSecondary, fontSize = (12 * textScale).sp)
                        }
                        Icon(Icons.Rounded.ChevronRight, contentDescription = "Открыть пульт KCP2", tint = KukaOrange)
                    }
                }
            }

            if (searchQuery.isBlank() && selectedChip == "all") {
                item {
                    Surface(
                        color = Info.copy(alpha = 0.1f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(Modifier.padding(12.dp)) {
                            Text("Умный обзор", color = Info, fontWeight = FontWeight.Bold, fontSize = (12 * textScale).sp)
                            Spacer(Modifier.height(4.dp))
                            Text(insight, color = TextPrimary, fontSize = (13 * textScale).sp)
                            if (total > 0) {
                                Spacer(Modifier.height(8.dp))
                                LinearProgressIndicator(
                                    progress = { overallPct / 100f },
                                    modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                                    color = KukaOrange,
                                    trackColor = BgElevated
                                )
                                Text("$done / $total ($overallPct%)", color = TextMuted, fontSize = (11 * textScale).sp, modifier = Modifier.padding(top = 4.dp))
                            }
                        }
                    }
                }

                if (catProgress.isNotEmpty()) {
                    item {
                        Text("Прогресс по разделам", color = TextMuted, fontSize = (12 * textScale).sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 6.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            catProgress.forEach { (cat, pair) ->
                                val (d, t) = pair
                                val pct = if (t > 0) d * 100 / t else 0
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(cat, color = TextSecondary, fontSize = (12 * textScale).sp, modifier = Modifier.width(100.dp))
                                    LinearProgressIndicator(
                                        progress = { pct / 100f },
                                        modifier = Modifier.weight(1f).height(6.dp).clip(RoundedCornerShape(3.dp)),
                                        color = KukaOrange,
                                        trackColor = BgElevated
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text("$d/$t", color = TextMuted, fontSize = (11 * textScale).sp)
                                }
                            }
                        }
                    }
                }

                // Personal learning plan
                if (plan.isNotEmpty()) {
                    item {
                        Text("Ваш план обучения", color = TextMuted, fontSize = (12 * textScale).sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 8.dp, bottom = 6.dp))
                    }
                    items(plan) { item ->
                        Surface(
                            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).clickable { onProcedureClick(item.procedure.id) },
                            color = BgCard,
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text(item.procedure.icon, fontSize = 20.sp)
                                Spacer(Modifier.width(10.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(item.procedure.title, color = TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = (14 * textScale).sp)
                                    Text(item.reason, color = TextMuted, fontSize = (11 * textScale).sp)
                                }
                                Icon(Icons.Rounded.ChevronRight, null, tint = TextMuted)
                            }
                        }
                    }
                }

                nextRec?.let { rec ->
                    item {
                        Text("Рекомендуем продолжить", color = TextMuted, fontSize = (12 * textScale).sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 8.dp, bottom = 6.dp))
                        Surface(
                            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).clickable { onProcedureClick(rec.id) },
                            color = KukaOrange.copy(alpha = 0.15f),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.PlayArrow, null, tint = KukaOrange, modifier = Modifier.size(28.dp))
                                Spacer(Modifier.width(12.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(rec.title, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = (15 * textScale).sp)
                                    Text(rec.subtitle, color = TextSecondary, fontSize = (12 * textScale).sp)
                                }
                                Icon(Icons.Rounded.ChevronRight, null, tint = KukaOrange)
                            }
                        }
                    }
                }

                // Spaced review for weak categories
                if (reviews.isNotEmpty()) {
                    item {
                        Text("Повторить (слабые темы)", color = TextMuted, fontSize = (12 * textScale).sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 12.dp, bottom = 6.dp))
                    }
                    items(reviews) { proc ->
                        Surface(
                            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).clickable { onProcedureClick(proc.id) },
                            color = Danger.copy(alpha = 0.08f),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Refresh, null, tint = Danger, modifier = Modifier.size(22.dp))
                                Spacer(Modifier.width(10.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(proc.title, color = TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = (14 * textScale).sp)
                                    Text(proc.category, color = TextMuted, fontSize = (11 * textScale).sp)
                                }
                                Icon(Icons.Rounded.ChevronRight, null, tint = TextMuted)
                            }
                        }
                    }
                }

                if (inProg.isNotEmpty()) {
                    item {
                        Text("Продолжить", color = TextMuted, fontSize = (12 * textScale).sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 12.dp, bottom = 6.dp))
                    }
                    items(inProg) { (proc, step) ->
                        Surface(
                            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).clickable { onProcedureClick(proc.id) },
                            color = BgCard,
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text(proc.icon, fontSize = 22.sp)
                                Spacer(Modifier.width(12.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(proc.title, color = TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = (14 * textScale).sp)
                                    Text("Шаг ${step + 1}", color = TextSecondary, fontSize = (11 * textScale).sp)
                                }
                                Icon(Icons.Rounded.ChevronRight, null, tint = TextMuted)
                            }
                        }
                    }
                }

                if (bookmarkedProcs.isNotEmpty()) {
                    item {
                        Text("Закладки", color = TextMuted, fontSize = (12 * textScale).sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 12.dp, bottom = 6.dp))
                    }
                    items(bookmarkedProcs.take(5)) { proc ->
                        Surface(
                            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).clickable { onProcedureClick(proc.id) },
                            color = BgCard,
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Bookmark, null, tint = KukaOrange, modifier = Modifier.size(20.dp))
                                Spacer(Modifier.width(10.dp))
                                Text(proc.title, color = TextPrimary, fontSize = (14 * textScale).sp, modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }

                if (completedIds.isNotEmpty()) {
                    item {
                        Text("Проверка знаний", color = TextMuted, fontSize = (12 * textScale).sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 12.dp, bottom = 6.dp))
                        Surface(
                            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).clickable { onQuizClick() },
                            color = Info.copy(alpha = 0.12f),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Help, null, tint = Info, modifier = Modifier.size(28.dp))
                                Spacer(Modifier.width(12.dp))
                                Column(Modifier.weight(1f)) {
                                    Text("Учебный квиз", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = (15 * textScale).sp)
                                    Text("По пройденным процедурам · адаптивно", color = TextSecondary, fontSize = (12 * textScale).sp)
                                }
                                Icon(Icons.Rounded.ChevronRight, null, tint = Info)
                            }
                        }
                    }
                }

                item { Spacer(Modifier.height(8.dp)) }
            }

            kssHint?.let { hint ->
                item {
                    Surface(
                        color = Info.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(Modifier.padding(12.dp)) {
                            Text("Подсказка KSS", color = Info, fontWeight = FontWeight.Bold, fontSize = (12 * textScale).sp)
                            Spacer(Modifier.height(4.dp))
                            Text(hint, color = TextPrimary, fontSize = (13 * textScale).sp)
                        }
                    }
                }
            }

            items(filtered) { proc ->
                val isDone = proc.id in completedIds
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onProcedureClick(proc.id) },
                    color = BgCard,
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(proc.icon, fontSize = 24.sp)
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(proc.title, color = TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = (15 * textScale).sp)
                            Text(proc.subtitle, color = TextSecondary, fontSize = (12 * textScale).sp)
                        }
                        if (isDone) {
                            Icon(Icons.Rounded.CheckCircle, null, tint = Success, modifier = Modifier.size(22.dp))
                        } else {
                            Icon(Icons.Rounded.ChevronRight, null, tint = TextMuted)
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(24.dp)) }
        }
    }
}

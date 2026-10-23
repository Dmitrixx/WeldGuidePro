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
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.weldguide.pro.R
import com.weldguide.pro.SimulatorActivity
import com.weldguide.pro.data.AppSettings
import com.weldguide.pro.data.allProcedures
import com.weldguide.pro.ui.theme.*
import com.weldguide.pro.viewmodel.ProgressViewModel

@Composable
fun HomeScreen(
    settings: AppSettings,
    progressVm: ProgressViewModel,
    onProcedureClick: (String) -> Unit,
    onSettingsClick: () -> Unit
) {
    val context = LocalContext.current
    val completedIds by progressVm.completedIds.collectAsStateWithLifecycle()
    val favoriteIds by progressVm.favoriteIds.collectAsStateWithLifecycle()
    var searchQuery by remember { mutableStateOf("") }
    var selectedChip by remember { mutableStateOf("all") }

    val textScale = if (settings.largeText) 1.2f else 1f
    val minTouch = if (settings.gloveMode) 56.dp else 48.dp
    val completePercent = completedIds.size * 100 / allProcedures.size.coerceAtLeast(1)

    val filtered = allProcedures.filter { proc ->
        val matchChip = when (selectedChip) {
            "all" -> true
            "favorites" -> proc.id in favoriteIds
            else -> proc.category == selectedChip
        }
        val query = searchQuery.trim()
        val matchSearch = query.isBlank() ||
            proc.title.contains(query, true) ||
            proc.subtitle.contains(query, true) ||
            proc.steps.any { step ->
                step.text.contains(query, true) || step.title.contains(query, true) ||
                    step.legend.any { it.title.contains(query, true) || it.desc.contains(query, true) }
            }
        matchChip && matchSearch
    }

    Column(modifier = Modifier.fillMaxSize().background(BgMain)) {
        Surface(color = BgPanel, shadowElevation = 4.dp) {
            Column(Modifier.statusBarsPadding()) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 8.dp, top = 10.dp, bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier.size(42.dp).clip(RoundedCornerShape(13.dp)).background(KukaOrange),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("W", color = TextPrimary, fontWeight = FontWeight.Black, fontSize = 20.sp)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("WeldGuide Pro", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = (18 * textScale).sp)
                        Text(
                            stringResource(R.string.completed_count, completedIds.size, allProcedures.size),
                            color = TextSecondary,
                            fontSize = (11 * textScale).sp
                        )
                    }
                    IconButton(onClick = onSettingsClick, modifier = Modifier.size(minTouch)) {
                        Icon(Icons.Rounded.Settings, contentDescription = stringResource(R.string.settings), tint = TextSecondary)
                    }
                }

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text(stringResource(R.string.search_hint), color = TextMuted) },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = TextMuted) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = KukaOrange,
                        unfocusedBorderColor = Border,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        cursorColor = KukaOrange,
                        focusedContainerColor = BgMain,
                        unfocusedContainerColor = BgMain
                    ),
                    shape = RoundedCornerShape(14.dp)
                )

                val chips = listOf(
                    "all" to R.string.chip_all,
                    "favorites" to R.string.chip_favorites,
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
                            leadingIcon = if (id == "favorites") {
                                { Icon(Icons.Rounded.Star, contentDescription = null, modifier = Modifier.size(16.dp)) }
                            } else null,
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = KukaOrange,
                                selectedLabelColor = TextPrimary,
                                selectedLeadingIconColor = TextPrimary,
                                containerColor = BgCard,
                                labelColor = TextSecondary,
                                iconColor = TextSecondary
                            )
                        )
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item(key = "kcp2_simulator_entry") {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable {
                            context.startActivity(Intent(context, SimulatorActivity::class.java))
                        },
                    color = BgCard,
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(15.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(13.dp))
                                .background(KukaOrange.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("K2", color = KukaOrange, fontWeight = FontWeight.Black, fontSize = 17.sp)
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                "Интерактивный симулятор KCP2",
                                color = TextPrimary,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = (15 * textScale).sp
                            )
                            Spacer(Modifier.height(3.dp))
                            Text(
                                "KRC2 · KSS 5.x · JOG · KRL · офлайн",
                                color = TextSecondary,
                                fontSize = (12 * textScale).sp
                            )
                        }
                        Icon(
                            Icons.Rounded.ChevronRight,
                            contentDescription = null,
                            tint = TextMuted,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            if (selectedChip != "favorites" && searchQuery.isBlank()) {
                item(key = "overall_progress") {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = BgCard,
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text(stringResource(R.string.overall_progress), color = TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = (15 * textScale).sp)
                                    Spacer(Modifier.height(3.dp))
                                    Text(stringResource(R.string.procedures_count, allProcedures.size), color = TextSecondary, fontSize = (12 * textScale).sp)
                                }
                                Surface(color = KukaOrange.copy(alpha = 0.16f), shape = RoundedCornerShape(10.dp)) {
                                    Text("$completePercent%", color = KukaOrange, fontWeight = FontWeight.Bold, fontSize = 16.sp, modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp))
                                }
                            }
                            Spacer(Modifier.height(12.dp))
                            LinearProgressIndicator(
                                progress = completePercent / 100f,
                                modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(10.dp)),
                                color = KukaOrange,
                                trackColor = BgElevated
                            )
                        }
                    }
                }
            }

            if (filtered.isEmpty()) {
                item(key = "empty_state") {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 42.dp, horizontal = 20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            Modifier.size(64.dp).clip(RoundedCornerShape(20.dp)).background(BgCard),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                if (selectedChip == "favorites") Icons.Rounded.Star else Icons.Rounded.Search,
                                contentDescription = null,
                                tint = KukaOrange,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                        Spacer(Modifier.height(14.dp))
                        Text(
                            if (selectedChip == "favorites" && searchQuery.isBlank()) stringResource(R.string.chip_favorites)
                            else stringResource(R.string.no_results_title),
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            if (selectedChip == "favorites" && searchQuery.isBlank()) stringResource(R.string.favorites_empty_text)
                            else stringResource(R.string.no_results_text),
                            color = TextSecondary,
                            fontSize = 13.sp,
                            lineHeight = 19.sp
                        )
                    }
                }
            } else {
                items(filtered, key = { it.id }) { proc ->
                    val isDone = proc.id in completedIds
                    val isFavorite = proc.id in favoriteIds
                    Surface(
                        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).clickable { onProcedureClick(proc.id) },
                        color = BgCard,
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(start = 13.dp, top = 13.dp, bottom = 13.dp, end = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier.size(48.dp).clip(RoundedCornerShape(13.dp)).background(BgElevated),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(proc.icon, fontSize = 23.sp)
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    proc.title,
                                    color = TextPrimary,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = (15 * textScale).sp,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(Modifier.height(3.dp))
                                Text(
                                    proc.subtitle,
                                    color = TextSecondary,
                                    fontSize = (12 * textScale).sp,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (isDone) {
                                    Spacer(Modifier.height(4.dp))
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Rounded.CheckCircle, null, tint = Success, modifier = Modifier.size(14.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text(stringResource(R.string.completed), color = Success, fontSize = (11 * textScale).sp, fontWeight = FontWeight.SemiBold)
                                    }
                                }
                            }
                            IconButton(
                                onClick = { progressVm.toggleFavorite(proc.id) },
                                modifier = Modifier.size(minTouch)
                            ) {
                                Icon(
                                    if (isFavorite) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                                    contentDescription = stringResource(if (isFavorite) R.string.favorite_remove else R.string.favorite_add),
                                    tint = if (isFavorite) KukaOrange else TextMuted,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = TextMuted, modifier = Modifier.padding(end = 8.dp).size(20.dp))
                        }
                    }
                }
            }
            item(key = "bottom_space") { Spacer(Modifier.height(8.dp)) }
        }
    }
}

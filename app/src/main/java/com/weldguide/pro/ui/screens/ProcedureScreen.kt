package com.weldguide.pro.ui.screens

import android.app.Activity
import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.view.WindowManager
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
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
import com.weldguide.pro.ui.components.ZoomableImageWithHotspots

@Composable
fun ProcedureScreen(
    procedureId: String,
    settings: AppSettings,
    progressVm: ProgressViewModel,
    onBack: () -> Unit
) {
    val procedure = allProcedures.find { it.id == procedureId }
    if (procedure == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(stringResource(R.string.not_found), color = TextSecondary)
        }
        return
    }

    val progress by progressVm.progressFlow(procedureId).collectAsStateWithLifecycle(
        initialValue = com.weldguide.pro.data.ProcedureProgress()
    )
    val bookmarks by progressVm.bookmarks.collectAsStateWithLifecycle()
    val isBookmarked = procedureId in bookmarks
    val related = SmartGuide.related(procedureId)
    var currentStep by remember { mutableIntStateOf(progress.lastStep.coerceIn(0, procedure.steps.lastIndex)) }
    var selectedHotspot by remember { mutableStateOf<String?>(null) }
    val step = procedure.steps[currentStep]
    val total = procedure.steps.size
    val textScale = if (settings.largeText) 1.2f else 1f
    val minTouch = if (settings.gloveMode) 56.dp else 48.dp
    val scrollState = rememberScrollState()
    val context = LocalContext.current

    // Keep screen on
    DisposableEffect(Unit) {
        val window = (context as? Activity)?.window
        window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        onDispose { window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON) }
    }

    // Scroll to top on step change
    LaunchedEffect(currentStep) {
        scrollState.scrollTo(0)
        selectedHotspot = null
        progressVm.saveStep(procedureId, currentStep)
    }

    // Checklist completion for current step
    val stepChecks = step.checks
    val allChecked = stepChecks.isEmpty() || stepChecks.all { check ->
        val key = "${currentStep}_$check"
        key in progress.checkedItems
    }
    val canGoNext = !settings.confirmSteps || allChecked

    fun vibrate(strong: Boolean = false) {
        val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            (context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager).defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator.vibrate(VibrationEffect.createOneShot(if (strong) 80 else 30, VibrationEffect.DEFAULT_AMPLITUDE))
        }
    }

    BackHandler {
        if (currentStep > 0) currentStep-- else onBack()
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Top bar
        Surface(color = BgPanel, shadowElevation = 2.dp) {
            Column(Modifier.statusBarsPadding()) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { if (currentStep > 0) currentStep-- else onBack() }, modifier = Modifier.size(minTouch)) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, stringResource(R.string.back), tint = TextPrimary)
                    }
                    IconButton(
                        onClick = { progressVm.toggleBookmark(procedureId) },
                        modifier = Modifier.size(minTouch)
                    ) {
                        Icon(
                            if (isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                            "Закладка",
                            tint = if (isBookmarked) KukaOrange else TextSecondary
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(procedure.title, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = (16 * textScale).sp)
                        Text(stringResource(R.string.step_of, currentStep + 1, total), color = KukaOrange, fontSize = (12 * textScale).sp, fontWeight = FontWeight.SemiBold)
                    }
                }
                // Progress segments
                Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                    repeat(total) { i ->
                        Box(
                            Modifier.weight(1f).height(3.dp).clip(RoundedCornerShape(2.dp))
                                .background(if (i <= currentStep) KukaOrange else BgElevated)
                        )
                    }
                }
            }
        }

        // Content
        Column(
            modifier = Modifier.weight(1f).verticalScroll(scrollState).padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(28.dp).clip(RoundedCornerShape(6.dp)).background(KukaOrange),
                    contentAlignment = Alignment.Center
                ) {
                    Text("${currentStep + 1}", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
                Spacer(Modifier.width(10.dp))
                Text(step.title, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = (16 * textScale).sp)
            }
            Spacer(Modifier.height(10.dp))
            Text(step.text, color = TextSecondary, fontSize = (14 * textScale).sp, lineHeight = (20 * textScale).sp)

            // Message box
            if (step.msgText != null) {
                Spacer(Modifier.height(12.dp))
                val (bg, borderC, icon) = when (step.msgType) {
                    "danger" -> Triple(Danger.copy(0.12f), Danger, Icons.Rounded.Warning)
                    "warning" -> Triple(Warning.copy(0.12f), Warning, Icons.Rounded.Warning)
                    else -> Triple(Info.copy(0.12f), Info, Icons.Rounded.Info)
                }
                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).background(bg)
                        .border(1.dp, borderC.copy(0.4f), RoundedCornerShape(8.dp)).padding(12.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(icon, null, tint = borderC, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(step.msgText, color = TextPrimary, fontSize = (13 * textScale).sp)
                }
                if (step.msgType == "danger") {
                    LaunchedEffect(currentStep) { vibrate(strong = true) }
                }
            }

            // Image with zoom + hotspots
            if (step.imageRes != null) {
                Spacer(Modifier.height(14.dp))
                ZoomableImageWithHotspots(
                    imageRes = step.imageRes,
                    contentDescription = step.title,
                    caption = step.caption,
                    showCaption = settings.showCaptions,
                    hotspots = step.hotspots,
                    selectedHotspot = selectedHotspot,
                    onHotspotClick = { num -> selectedHotspot = if (selectedHotspot == num) null else num }
                )
            }

            // Legend
            if (step.legend.isNotEmpty()) {
                Spacer(Modifier.height(14.dp))
                Surface(shape = RoundedCornerShape(10.dp), color = BgCard) {
                    Column {
                        Text(stringResource(R.string.elements_section), color = TextMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.6.sp, modifier = Modifier.padding(start = 12.dp, top = 10.dp, bottom = 6.dp))
                        step.legend.forEachIndexed { idx, item ->
                            val isHot = item.num == selectedHotspot || (selectedHotspot != null && item.num.contains(selectedHotspot!!))
                            Row(
                                Modifier.fillMaxWidth()
                                    .background(when {
                                        isHot -> KukaOrange.copy(0.15f)
                                        idx % 2 == 0 -> Color.Transparent
                                        else -> BgMain.copy(0.3f)
                                    })
                                    .clickable { selectedHotspot = if (selectedHotspot == item.num) null else item.num }
                                    .padding(horizontal = 12.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Text(item.num, color = KukaOrange, fontWeight = FontWeight.Bold, fontSize = 13.sp, modifier = Modifier.width(36.dp))
                                Column {
                                    Text(item.title, color = TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = (13 * textScale).sp)
                                    Text(item.desc, color = TextSecondary, fontSize = (12 * textScale).sp)
                                }
                            }
                        }
                    }
                }
            }


            // Related procedures
            if (related.isNotEmpty() && currentStep == total - 1) {
                Spacer(Modifier.height(20.dp))
                Text("Связанные темы", color = TextMuted, fontSize = (12 * textScale).sp, fontWeight = FontWeight.Bold)
                related.forEach { rel ->
                    Spacer(Modifier.height(8.dp))
                    Surface(
                        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).clickable { /* navigate? for now just show */ },
                        color = BgCard
                    ) {
                        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(rel.icon, fontSize = 18.sp)
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text(rel.title, color = TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = (13 * textScale).sp)
                                Text(rel.subtitle, color = TextSecondary, fontSize = (11 * textScale).sp)
                            }
                        }
                    }
                }
            }

            // Checklist
            if (stepChecks.isNotEmpty()) {
                Spacer(Modifier.height(14.dp))
                Surface(shape = RoundedCornerShape(10.dp), color = BgCard) {
                    Column {
                        Text(stringResource(R.string.confirm_section), color = TextMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.6.sp, modifier = Modifier.padding(start = 12.dp, top = 10.dp, bottom = 4.dp))
                        stepChecks.forEach { check ->
                            val key = "${currentStep}_$check"
                            val isChecked = key in progress.checkedItems
                            Row(
                                Modifier.fillMaxWidth().clickable {
                                    progressVm.toggleCheck(procedureId, key, !isChecked)
                                    vibrate()
                                }.padding(horizontal = 12.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    Modifier.size(if (settings.gloveMode) 28.dp else 22.dp)
                                        .clip(RoundedCornerShape(5.dp))
                                        .background(if (isChecked) Success else Color.Transparent)
                                        .border(2.dp, if (isChecked) Success else Border, RoundedCornerShape(5.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isChecked) Icon(Icons.Rounded.Check, null, tint = Color.White, modifier = Modifier.size(14.dp))
                                }
                                Spacer(Modifier.width(12.dp))
                                Text(check, color = TextPrimary, fontSize = (14 * textScale).sp)
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(24.dp))
        }

        // Bottom buttons
        Surface(color = BgPanel, shadowElevation = 8.dp) {
            Row(
                Modifier.fillMaxWidth().navigationBarsPadding().padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (currentStep > 0) {
                    OutlinedButton(
                        onClick = { currentStep-- },
                        modifier = Modifier.weight(1f).height(minTouch),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = TextPrimary)
                    ) {
                        Text(stringResource(R.string.back), fontWeight = FontWeight.SemiBold)
                    }
                }
                Button(
                    onClick = {
                        if (currentStep < total - 1) {
                            if (canGoNext) currentStep++
                        } else {
                            if (canGoNext) {
                                progressVm.setCompleted(procedureId, true)
                                onBack()
                            }
                        }
                    },
                    enabled = canGoNext,
                    modifier = Modifier.weight(1f).height(minTouch),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = KukaOrange,
                        contentColor = Color.White,
                        disabledContainerColor = BgElevated,
                        disabledContentColor = TextMuted
                    )
                ) {
                    Text(
                        if (currentStep < total - 1) stringResource(R.string.next) else stringResource(R.string.done),
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

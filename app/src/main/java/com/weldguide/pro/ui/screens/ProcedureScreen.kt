package com.weldguide.pro.ui.screens

import android.app.Activity
import android.view.WindowManager
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.weldguide.pro.R
import com.weldguide.pro.data.AppSettings
import com.weldguide.pro.data.SmartGuide
import com.weldguide.pro.data.allProcedures
import com.weldguide.pro.ui.components.ZoomableImageWithHotspots
import com.weldguide.pro.ui.components.ReferenceDiagram
import com.weldguide.pro.ui.theme.*

@Composable
fun ProcedureScreen(
    procedureId: String,
    settings: AppSettings,
    onBack: () -> Unit,
    onRelatedClick: (String) -> Unit = {}
) {
    val procedure = allProcedures.find { it.id == procedureId }
    if (procedure == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(stringResource(R.string.not_found), color = TextSecondary)
        }
        return
    }

    val textScale = if (settings.largeText) 1.2f else 1f
    val minTouch = if (settings.gloveMode) 56.dp else 48.dp
    val context = LocalContext.current
    var selectedHotspot by remember(procedureId) { mutableStateOf<Pair<Int, String>?>(null) }

    DisposableEffect(Unit) {
        val window = (context as? Activity)?.window
        window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        onDispose { window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON) }
    }

    BackHandler { onBack() }

    Column(Modifier.fillMaxSize()) {
        Surface(color = BgPanel, shadowElevation = 2.dp) {
            Row(
                modifier = Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.size(minTouch)) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, stringResource(R.string.back), tint = TextPrimary)
                }
                Column(Modifier.weight(1f)) {
                    Text(
                        procedure.title,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = (16 * textScale).sp
                    )
                    Text(
                        procedure.subtitle,
                        color = KukaOrange,
                        fontSize = (11 * textScale).sp
                    )
                }
            }
        }

        Column(
            modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(16.dp)
        ) {
            Text(
                "СПРАВОЧНАЯ ИНФОРМАЦИЯ",
                color = KukaOrange,
                fontSize = (11 * textScale).sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(6.dp))
            Text(
                "Все сведения по этому разделу собраны на одной странице. Прокрутите материал до нужного пункта.",
                color = TextSecondary,
                fontSize = (13 * textScale).sp,
                lineHeight = (19 * textScale).sp
            )
            Spacer(Modifier.height(16.dp))

            procedure.steps.forEachIndexed { index, step ->
                Column {
                    if (index > 0) {
                        Divider(color = Border, thickness = 1.dp, modifier = Modifier.padding(vertical = 18.dp))
                    }

                    Text(
                        step.title,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = (17 * textScale).sp,
                        lineHeight = (22 * textScale).sp
                    )
                    Spacer(Modifier.height(9.dp))
                    Text(
                        step.text,
                        color = TextSecondary,
                        fontSize = (14 * textScale).sp,
                        lineHeight = (21 * textScale).sp
                    )

                    if (step.msgText != null) {
                        Spacer(Modifier.height(12.dp))
                        val (backgroundColor, borderColor, messageIcon) = when (step.msgType) {
                            "danger" -> Triple(Danger.copy(alpha = 0.12f), Danger, Icons.Rounded.Warning)
                            "warning" -> Triple(Warning.copy(alpha = 0.12f), Warning, Icons.Rounded.Warning)
                            else -> Triple(Info.copy(alpha = 0.12f), Info, Icons.Rounded.Info)
                        }
                        Row(
                            Modifier.fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(backgroundColor)
                                .border(1.dp, borderColor.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                                .padding(12.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(messageIcon, null, tint = borderColor, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                step.msgText,
                                color = TextPrimary,
                                fontSize = (13 * textScale).sp,
                                lineHeight = (19 * textScale).sp
                            )
                        }
                    }

                    if (step.imageRes != null) {
                        Spacer(Modifier.height(14.dp))
                        ZoomableImageWithHotspots(
                            imageRes = step.imageRes,
                            contentDescription = step.title,
                            caption = step.caption,
                            showCaption = settings.showCaptions,
                            hotspots = step.hotspots,
                            selectedHotspot = selectedHotspot?.takeIf { it.first == index }?.second,
                            onHotspotClick = { number ->
                                selectedHotspot = if (selectedHotspot == (index to number)) null else Pair(index, number)
                            }
                        )
                    }

                    step.additionalImages.forEach { illustration ->
                        Spacer(Modifier.height(14.dp))
                        ZoomableImageWithHotspots(
                            imageRes = illustration.imageRes,
                            contentDescription = illustration.caption,
                            caption = illustration.caption,
                            showCaption = settings.showCaptions,
                            hotspots = emptyList(),
                            selectedHotspot = null,
                            onHotspotClick = {}
                        )
                    }

                    if (step.diagram != null) {
                        Spacer(Modifier.height(14.dp))
                        ReferenceDiagram(step.diagram)
                    }

                    if (step.legend.isNotEmpty()) {
                        Spacer(Modifier.height(14.dp))
                        Surface(shape = RoundedCornerShape(10.dp), color = BgCard) {
                            Column {
                                Text(
                                    stringResource(R.string.elements_section),
                                    color = TextMuted,
                                    fontSize = (11 * textScale).sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(start = 12.dp, top = 11.dp, bottom = 6.dp)
                                )
                                step.legend.forEachIndexed { itemIndex, item ->
                                    val isHighlighted = selectedHotspot?.let { selected ->
                                        selected.first == index && (item.num == selected.second || item.num.contains(selected.second))
                                    } == true
                                    Row(
                                        Modifier.fillMaxWidth()
                                            .background(
                                                when {
                                                    isHighlighted -> KukaOrange.copy(alpha = 0.15f)
                                                    itemIndex % 2 == 0 -> Color.Transparent
                                                    else -> BgMain.copy(alpha = 0.3f)
                                                }
                                            )
                                            .padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        Text(
                                            item.num,
                                            color = KukaOrange,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = (13 * textScale).sp,
                                            modifier = Modifier.width(42.dp)
                                        )
                                        Column(Modifier.weight(1f)) {
                                            Text(
                                                item.title,
                                                color = TextPrimary,
                                                fontWeight = FontWeight.SemiBold,
                                                fontSize = (13 * textScale).sp
                                            )
                                            Text(
                                                item.desc,
                                                color = TextSecondary,
                                                fontSize = (12 * textScale).sp,
                                                lineHeight = (18 * textScale).sp
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (step.checks.isNotEmpty()) {
                        Spacer(Modifier.height(14.dp))
                        Surface(shape = RoundedCornerShape(10.dp), color = BgCard) {
                            Column(Modifier.padding(12.dp)) {
                                Text(
                                    "Контрольные пункты",
                                    color = TextPrimary,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = (13 * textScale).sp
                                )
                                Spacer(Modifier.height(6.dp))
                                step.checks.forEach { check ->
                                    Row(
                                        Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        Text("•", color = KukaOrange, fontSize = (16 * textScale).sp)
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            check,
                                            color = TextSecondary,
                                            fontSize = (13 * textScale).sp,
                                            lineHeight = (19 * textScale).sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            val relatedIds = SmartGuide.related(procedureId)
            if (relatedIds.isNotEmpty()) {
                Divider(color = Border, thickness = 1.dp, modifier = Modifier.padding(vertical = 18.dp))
                Text("Связанные разделы", fontWeight = FontWeight.Bold, color = TextPrimary, fontSize = (15 * textScale).sp)
                relatedIds.forEach { relatedId ->
                    val relatedTitle = allProcedures.find { it.id == relatedId }?.title ?: relatedId
                    TextButton(
                        onClick = { onRelatedClick(relatedId) },
                        contentPadding = PaddingValues(horizontal = 0.dp, vertical = 4.dp)
                    ) {
                        Text(relatedTitle, color = KukaOrange, fontSize = (13 * textScale).sp)
                    }
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

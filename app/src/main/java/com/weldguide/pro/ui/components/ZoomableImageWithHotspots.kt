package com.weldguide.pro.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ZoomIn
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.weldguide.pro.data.Hotspot
import com.weldguide.pro.ui.theme.KukaOrange
import kotlin.math.roundToInt

@Composable
fun ZoomableImageWithHotspots(
    imageRes: Int,
    contentDescription: String?,
    caption: String?,
    showCaption: Boolean,
    hotspots: List<Hotspot>,
    selectedHotspot: String?,
    onHotspotClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var showFullscreen by remember { mutableStateOf(false) }
    var imgSize by remember { mutableStateOf(IntSize.Zero) }
    val density = LocalDensity.current

    Surface(
        shape = RoundedCornerShape(10.dp),
        color = Color.Black,
        modifier = modifier
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .pointerInput(Unit) {
                        detectTapGestures(onDoubleTap = { showFullscreen = true })
                    }
            ) {
                Image(
                    painter = painterResource(imageRes),
                    contentDescription = contentDescription,
                    modifier = Modifier
                        .fillMaxWidth()
                        .onSizeChanged { imgSize = it },
                    contentScale = ContentScale.FillWidth
                )

                if (imgSize.width > 0 && hotspots.isNotEmpty()) {
                    hotspots.forEach { hs ->
                        val isSelected = hs.num == selectedHotspot
                        val xPx = (imgSize.width * hs.x).roundToInt()
                        val yPx = (imgSize.height * hs.y).roundToInt()
                        val dotSize = with(density) { 28.dp.toPx() }.roundToInt()
                        Box(
                            modifier = Modifier
                                .offset { IntOffset(xPx - dotSize / 2, yPx - dotSize / 2) }
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(if (isSelected) KukaOrange else KukaOrange.copy(alpha = 0.85f))
                                .border(
                                    width = if (isSelected) 3.dp else 1.5.dp,
                                    color = Color.White,
                                    shape = CircleShape
                                )
                                .clickable { onHotspotClick(hs.num) },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(hs.num, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        }
                    }
                }

                IconButton(
                    onClick = { showFullscreen = true },
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(6.dp)
                        .size(36.dp)
                        .background(Color.Black.copy(0.5f), CircleShape)
                ) {
                    Icon(Icons.Rounded.ZoomIn, "Увеличить", tint = Color.White, modifier = Modifier.size(20.dp))
                }
            }

            if (showCaption && caption != null) {
                Text(
                    caption,
                    color = Color(0xFF6B7385),
                    fontSize = 11.sp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF1A2130))
                        .padding(8.dp)
                )
            }
        }
    }

    if (showFullscreen) {
        FullscreenZoomDialog(
            imageRes = imageRes,
            contentDescription = contentDescription,
            hotspots = hotspots,
            selectedHotspot = selectedHotspot,
            onHotspotClick = onHotspotClick,
            onDismiss = { showFullscreen = false }
        )
    }
}

@Composable
private fun FullscreenZoomDialog(
    imageRes: Int,
    contentDescription: String?,
    hotspots: List<Hotspot>,
    selectedHotspot: String?,
    onHotspotClick: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var scale by remember { mutableFloatStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(Unit) {
                        detectTransformGestures { _, pan, zoom, _ ->
                            scale = (scale * zoom).coerceIn(1f, 5f)
                            offset = if (scale > 1f) Offset(offset.x + pan.x, offset.y + pan.y) else Offset.Zero
                        }
                    }
                    .pointerInput(Unit) {
                        detectTapGestures(
                            onDoubleTap = {
                                if (scale > 1f) {
                                    scale = 1f
                                    offset = Offset.Zero
                                } else {
                                    scale = 2.5f
                                }
                            }
                        )
                    },
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(imageRes),
                    contentDescription = contentDescription,
                    modifier = Modifier
                        .fillMaxWidth()
                        .graphicsLayer(
                            scaleX = scale,
                            scaleY = scale,
                            translationX = offset.x,
                            translationY = offset.y
                        ),
                    contentScale = ContentScale.FillWidth
                )
            }

            IconButton(
                onClick = onDismiss,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .statusBarsPadding()
                    .padding(12.dp)
                    .size(44.dp)
                    .background(Color.Black.copy(0.6f), CircleShape)
            ) {
                Icon(Icons.Rounded.Close, "Закрыть", tint = Color.White)
            }

            Text(
                "Щипок / двойной тап для зума",
                color = Color.White.copy(0.6f),
                fontSize = 12.sp,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(16.dp)
            )
        }
    }
}

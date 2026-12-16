package com.turkmenksiy.app.ui.screens

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color as AndroidColor
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Undo
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.turkmenksiy.app.game.DemoPainting
import com.turkmenksiy.app.game.GameState
import com.turkmenksiy.app.game.ProgressStore
import com.turkmenksiy.app.ui.theme.AccentCoral
import com.turkmenksiy.app.ui.theme.AccentGold
import com.turkmenksiy.app.ui.theme.AccentViolet
import com.turkmenksiy.app.ui.theme.DarkBackground
import com.turkmenksiy.app.ui.theme.DarkSurface
import com.turkmenksiy.app.ui.theme.DarkTextPrimary
import com.turkmenksiy.app.ui.theme.DarkTextSecondary

@Composable
fun GameScreen(onBack: () -> Unit) {
    val context = LocalContext.current

    val regionData = remember { DemoPainting.buildRegionData() }
    regionData.setPalette(DemoPainting.palette)

    val numberedBmp = remember { DemoPainting.buildNumberedBitmap(regionData) }

    val progressBmp = remember {
        Bitmap.createBitmap(DemoPainting.W, DemoPainting.H, Bitmap.Config.ARGB_8888).also {
            regionData.progressBitmap = it
        }
    }

    val state = remember { GameState(DemoPainting.meta, DemoPainting.palette, regionData) }
    val store = remember { ProgressStore(context) }

    LaunchedEffect(Unit) {
        val saved = store.load(DemoPainting.meta.id)
        saved.forEach { rid -> state.restoreCompleted(rid) }
    }

    LaunchedEffect(state.completedCount) {
        val all = regionData.allRegionIds.filter { regionData.isColored(it) }.toSet()
        store.save(DemoPainting.meta.id, all)
    }

    var scale by remember { mutableStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }
    var canvasSize by remember { mutableStateOf(IntSize.Zero) }
    var repaintTick by remember { mutableStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
    ) {
        // ---- Верхняя панель ----
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CircleIconButton(
                onClick = onBack,
                icon = { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад", tint = DarkTextPrimary) }
            )
            Box(modifier = Modifier.weight(1f))
            CircleIconButton(
                onClick = {
                    if (state.canUndo()) {
                        state.undo()
                        repaintTick++
                    }
                },
                enabled = state.canUndo(),
                icon = { Icon(Icons.Filled.Undo, contentDescription = "Отмена", tint = DarkTextPrimary) }
            )
            Box(modifier = Modifier.size(10.dp))
            CircleIconButton(
                onClick = {
                    state.hint()?.let { repaintTick++ }
                },
                enabled = state.progress < 1f,
                icon = { Icon(Icons.Filled.Lightbulb, contentDescription = "Подсказка", tint = AccentGold) },
                badge = true
            )
        }

        // ---- Игровое поле ----
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .onSizeChanged { canvasSize = it },
            contentAlignment = Alignment.Center
        ) {
            val composite = remember(repaintTick) {
                val c = Bitmap.createBitmap(DemoPainting.W, DemoPainting.H, Bitmap.Config.ARGB_8888)
                val canvas = Canvas(c)
                canvas.drawBitmap(numberedBmp, 0f, 0f, null)
                canvas.drawBitmap(progressBmp, 0f, 0f, null)
                c
            }

            Image(
                bitmap = composite.asImageBitmap(),
                contentDescription = "Раскраска",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer(
                        scaleX = scale,
                        scaleY = scale,
                        translationX = offset.x,
                        translationY = offset.y
                    )
                    .pointerInput(Unit) {
                        detectTransformGestures { _, pan, zoom, _ ->
                            scale = (scale * zoom).coerceIn(0.5f, 6f)
                            offset = Offset(offset.x + pan.x, offset.y + pan.y)
                        }
                    }
                    .pointerInput(scale, offset, canvasSize, repaintTick) {
                        detectTapGestures { tap ->
                            val cw = canvasSize.width.toFloat()
                            val ch = canvasSize.height.toFloat()
                            val iw = DemoPainting.W.toFloat()
                            val ih = DemoPainting.H.toFloat()
                            if (cw <= 0f || ch <= 0f) return@detectTapGestures

                            // ContentScale.Fit: базовый масштаб подгонки картинки в Box
                            val fit = minOf(cw / iw, ch / ih)
                            val drawnW = iw * fit
                            val drawnH = ih * fit

                            // graphicsLayer масштабирует и сдвигает относительно центра Box
                            val cx = cw / 2f + offset.x
                            val cy = ch / 2f + offset.y

                            // Обратное преобразование: экран -> картинка
                            val relX = (tap.x - cx) / scale + drawnW / 2f
                            val relY = (tap.y - cy) / scale + drawnH / 2f
                            val px = (relX / fit).toInt()
                            val py = (relY / fit).toInt()

                            if (px in 0 until DemoPainting.W && py in 0 until DemoPainting.H) {
                                val rid = regionData.regionMask[py * DemoPainting.W + px]
                                if (rid > 0) {
                                    when (state.tryColorAt(rid)) {
                                        GameState.ColorResult.Success -> repaintTick++
                                        else -> Unit
                                    }
                                }
                            }
                        }
                    }
            )
        }

        // ---- Прогресс-бар ----
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            LinearProgressIndicator(
                progress = { state.progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = AccentViolet,
                trackColor = DarkSurface
            )
            Text(
                text = "${(state.progress * 100).toInt()}%",
                color = DarkTextSecondary,
                fontSize = 12.sp,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        // ---- Палитра ----
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            items(
                DemoPainting.palette.colors.entries
                    .toList()
                    .sortedBy { it.key.toInt() }
            ) { entry ->
                val key = entry.key
                val hex = entry.value
                val colorId = key.toInt()
                val c = Color(AndroidColor.parseColor(hex))
                val selected = state.selectedColorId == colorId
                ColorSwatch(
                    number = key,
                    color = c,
                    selected = selected,
                    onClick = { state.selectColor(colorId) }
                )
            }
        }
    }
}

@Composable
private fun CircleIconButton(
    onClick: () -> Unit,
    icon: @Composable () -> Unit,
    enabled: Boolean = true,
    badge: Boolean = false
) {
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(DarkSurface)
            .border(
                width = 2.dp,
                color = if (badge) AccentGold else Color.Transparent,
                shape = CircleShape
            )
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        icon()
    }
}

@Composable
private fun ColorSwatch(
    number: String,
    color: Color,
    selected: Boolean,
    onClick: () -> Unit
) {
    val size = if (selected) 78.dp else 68.dp
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(color)
            .border(
                width = if (selected) 4.dp else 2.dp,
                color = if (selected) Color.White else DarkSurface,
                shape = CircleShape
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = number,
            color = readableTextColor(color),
            fontWeight = FontWeight.Black,
            fontSize = if (selected) 26.sp else 22.sp,
            textAlign = TextAlign.Center
        )
    }
}

private fun readableTextColor(bg: Color): Color {
    val r = bg.red
    val g = bg.green
    val b = bg.blue
    val lum = 0.299 * r + 0.587 * g + 0.114 * b
    return if (lum > 0.6) Color(0xFF1A1A1A) else Color.White
}

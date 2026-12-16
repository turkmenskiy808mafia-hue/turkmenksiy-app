package com.turkmenksiy.app.ui.screens

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color as AndroidColor
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Undo
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.turkmenksiy.app.game.DemoPainting
import com.turkmenksiy.app.game.GameState
import com.turkmenksiy.app.game.ProgressStore
import com.turkmenksiy.app.ui.theme.CoralPrimary
import com.turkmenksiy.app.ui.theme.DeepInk
import com.turkmenksiy.app.ui.theme.SoftPeach
import com.turkmenksiy.app.ui.theme.WarmBackground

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
        saved.forEach { rid ->
            state.restoreCompleted(rid)
        }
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
            .background(WarmBackground)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Назад",
                    tint = DeepInk
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(DemoPainting.meta.title, style = MaterialTheme.typography.titleLarge)
                Text(
                    "${(state.progress * 100).toInt()}% завершено",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            LinearProgressIndicator(
                progress = { state.progress },
                modifier = Modifier
                    .width(80.dp)
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = CoralPrimary,
                trackColor = SoftPeach
            )
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .onSizeChanged { canvasSize = it }
                .pointerInput(Unit) {
                    detectTransformGestures { _, pan, zoom, _ ->
                        scale = (scale * zoom).coerceIn(0.5f, 5f)
                        offset = Offset(offset.x + pan.x, offset.y + pan.y)
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            val composite = remember(repaintTick) {
                val c = Bitmap.createBitmap(
                    DemoPainting.W,
                    DemoPainting.H,
                    Bitmap.Config.ARGB_8888
                )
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
                    .pointerInput(scale, offset, canvasSize) {
                        detectTapGestures { tap ->
                            val canvasW = canvasSize.width.toFloat()
                            val canvasH = canvasSize.height.toFloat()
                            val imgW = DemoPainting.W.toFloat()
                            val imgH = DemoPainting.H.toFloat()

                            if (canvasW <= 0f || canvasH <= 0f) return@detectTapGestures

                            // ContentScale.Fit: картинка масштабируется, чтобы целиком поместиться в canvas
                            val fitScale = minOf(canvasW / imgW, canvasH / imgH)
                            val drawW = imgW * fitScale
                            val drawH = imgH * fitScale
                            val left = (canvasW - drawW) / 2f
                            val top = (canvasH - drawH) / 2f

                            // Учитываем zoom и pan (graphicsLayer применяет трансформацию вокруг центра)
                            val cx = canvasW / 2f + offset.x
                            val cy = canvasH / 2f + offset.y
                            val zoomedLeft = cx - (drawW / 2f) * scale
                            val zoomedTop = cy - (drawH / 2f) * scale
                            val px = ((tap.x - zoomedLeft) / (fitScale * scale)).toInt()
                            val py = ((tap.y - zoomedTop) / (fitScale * scale)).toInt()

                            if (px in 0 until DemoPainting.W && py in 0 until DemoPainting.H) {
                                val rid = regionData.regionMask[py * DemoPainting.W + px]
                                if (rid > 0) {
                                    when (state.tryColorAt(rid)) {
                                        GameState.ColorResult.Success -> repaintTick++
                                        else -> { }
                                    }
                                }
                            }
                        }
                    }
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(
                onClick = {
                    if (state.canUndo()) {
                        state.undo()
                        repaintTick++
                    }
                },
                enabled = state.canUndo(),
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Filled.Undo, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("Отмена")
            }
            OutlinedButton(
                onClick = {
                    state.hint()?.let { repaintTick++ }
                },
                enabled = state.progress < 1f,
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Filled.Lightbulb, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("Подсказка")
            }
        }

        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp),
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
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
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .size(if (selected) 64.dp else 56.dp)
                            .clip(CircleShape)
                            .background(c),
                        contentAlignment = Alignment.Center
                    ) {
                        if (selected) {
                            Box(
                                modifier = Modifier
                                    .size(50.dp)
                                    .clip(CircleShape)
                                    .background(CoralPrimary)
                            )
                        }
                    }
                    Text(
                        key,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

package com.turkmenksiy.app.ui.screens

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color as AndroidColor
import androidx.compose.foundation.Canvas as ComposeCanvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.FormatPaint
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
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
import com.turkmenksiy.app.data.CatalogPainting
import com.turkmenksiy.app.data.CatalogRepository
import com.turkmenksiy.app.data.EnergyStore
import com.turkmenksiy.app.data.RegionsFile
import com.turkmenksiy.app.game.GameState
import com.turkmenksiy.app.game.PaintingMeta
import com.turkmenksiy.app.game.Palette
import com.turkmenksiy.app.game.ProgressStore
import com.turkmenksiy.app.game.RegionData
import com.turkmenksiy.app.game.SplashOverlay
import com.turkmenksiy.app.game.SplashParticle
import com.turkmenksiy.app.game.CompletionWave
import com.turkmenksiy.app.ui.theme.AccentCoral
import com.turkmenksiy.app.ui.theme.AccentGold
import com.turkmenksiy.app.ui.theme.AccentViolet
import com.turkmenksiy.app.ui.theme.DarkBackground
import com.turkmenksiy.app.ui.theme.DarkSurface
import com.turkmenksiy.app.ui.theme.DarkTextPrimary
import com.turkmenksiy.app.ui.theme.DarkTextSecondary
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json

@Composable
fun GameScreen(painting: CatalogPainting, onBack: () -> Unit) {
    val context = LocalContext.current
    val repo = remember { CatalogRepository(context) }
    val store = remember { ProgressStore(context) }
    val energy = remember { EnergyStore(context) }
    val scope = rememberCoroutineScope()

    var regionData by remember { mutableStateOf<RegionData?>(null) }
    var numberedBmp by remember { mutableStateOf<Bitmap?>(null) }
    var palette by remember { mutableStateOf<Palette?>(null) }
    var state by remember { mutableStateOf<GameState?>(null) }
    var progressBmp by remember { mutableStateOf<Bitmap?>(null) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }

    var fillLeft by remember { mutableStateOf(0) }
    var hintLeft by remember { mutableStateOf(0) }

    var particles by remember { mutableStateOf<List<SplashParticle>>(emptyList()) }
    var completionTrigger by remember { mutableStateOf(false) }
    var repaintTick by remember { mutableStateOf(0) }
    var scale by remember { mutableStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }
    var canvasSize by remember { mutableStateOf(IntSize.Zero) }

    LaunchedEffect(Unit) {
        val (f, h) = energy.loadOrRefresh()
        fillLeft = f; hintLeft = h
    }

    LaunchedEffect(painting.id) {
        try {
            val json = Json { ignoreUnknownKeys = true }
            val numFile = repo.downloadPaintingFile(painting, "numbered.png")
            val palFile = repo.downloadPaintingFile(painting, "palette.json")
            val regFile = repo.downloadPaintingFile(painting, "regions.json")
            val maskFile = repo.downloadPaintingFile(painting, "region_mask.png")

            val bmp = BitmapFactory.decodeFile(numFile.absolutePath)
            val pal = json.decodeFromString<Palette>(palFile.readText())
            val regsData = json.decodeFromString<RegionsFile>(regFile.readText())
            val colorMap = regsData.regions.associate { it.id to it.colorId }

            val maskBmp = BitmapFactory.decodeFile(maskFile.absolutePath)
            val w = maskBmp.width
            val h = maskBmp.height
            val pixels = IntArray(w * h)
            maskBmp.getPixels(pixels, 0, w, 0, 0, w, h)
            val regionMask = IntArray(w * h) { i -> pixels[i] and 0xFF }

            val rd = RegionData(regionMask, w, h, colorMap).apply { setPalette(pal) }
            val pb = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888).also {
                rd.progressBitmap = it
            }
            val gs = GameState(
                PaintingMeta(
                    id = painting.id, title = painting.title, category = painting.category,
                    difficulty = painting.difficulty, width = w, height = h
                ), pal, rd
            )
            store.load(painting.id).forEach { rid -> gs.restoreCompleted(rid) }
            regionData = rd; numberedBmp = bmp; palette = pal; state = gs; progressBmp = pb
        } catch (e: Exception) {
            error = "Ошибка: ${e.message}"
        }
        loading = false
    }

    if (loading) {
        Box(Modifier.fillMaxSize().background(DarkBackground), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = AccentCoral)
        }
        return
    }
    if (error != null) {
        Box(Modifier.fillMaxSize().background(DarkBackground), contentAlignment = Alignment.Center) {
            Text(error ?: "", color = AccentCoral)
        }
        return
    }

    val rd = regionData ?: return
    val nb = numberedBmp ?: return
    val st = state ?: return
    val pb = progressBmp ?: return
    val pal = palette ?: return

    LaunchedEffect(st.completedCount) {
        val all = rd.allRegionIds.filter { rd.isColored(it) }.toSet()
        store.save(painting.id, all)
        if (st.progress >= 1f && !completionTrigger) completionTrigger = true
    }

    LaunchedEffect(st.completedCount) {
        if (st.progress < 1f) {
            val currentColor = st.selectedColorId
            val hasCurrent = rd.allRegionIds.any { rid ->
                !rd.isColored(rid) && rd.colorOf(rid) == currentColor
            }
            if (!hasCurrent) {
                val next = rd.allRegionIds
                    .filter { !rd.isColored(it) }
                    .mapNotNull { rd.colorOf(it) }
                    .distinct().sorted().firstOrNull()
                if (next != null) st.selectColor(next)
            }
        }
    }

    LaunchedEffect(particles) {
        if (particles.isNotEmpty()) {
            delay(700)
            particles = emptyList()
        }
    }

    Column(Modifier.fillMaxSize().background(DarkBackground)) {
        // ---- Верхняя панель ----
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CircleIconButton(
                onClick = onBack,
                icon = { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Назад", tint = DarkTextPrimary) }
            )
            Spacer(Modifier.weight(1f))
            CircleIconButton(
                onClick = {
                    scope.launch {
                        if (energy.spendHint()) {
                            hintLeft--
                            st.hint()?.let { repaintTick++ }
                        }
                    }
                },
                enabled = hintLeft > 0 && st.progress < 1f,
                icon = { Icon(Icons.Filled.AutoFixHigh, "Подсказка", tint = AccentGold) },
                badgeText = if (hintLeft > 0) hintLeft.toString() else null
            )
            Spacer(Modifier.width(8.dp))
            CircleIconButton(
                onClick = {
                    scope.launch {
                        if (energy.spendFill()) {
                            fillLeft--
                            val color = st.selectedColorId
                            var any = false
                            rd.allRegionIds
                                .filter { !rd.isColored(it) && rd.colorOf(it) == color }
                                .forEach { rid ->
                                    if (rd.colorRegion(rid)) {
                                        st.completeOneForFill()
                                        any = true
                                    }
                                }
                            if (any) repaintTick++
                        }
                    }
                },
                enabled = fillLeft > 0 && st.progress < 1f,
                icon = { Icon(Icons.Filled.FormatPaint, "Заливка", tint = AccentViolet) },
                badgeText = if (fillLeft > 0) fillLeft.toString() else null
            )
        }

        // ---- Игровое поле ----
        Box(
            Modifier.weight(1f).fillMaxWidth().onSizeChanged { canvasSize = it },
            contentAlignment = Alignment.Center
        ) {
            val composite = remember(repaintTick, nb, pb) {
                val c = Bitmap.createBitmap(nb.width, nb.height, Bitmap.Config.ARGB_8888)
                val canvas = Canvas(c)
                canvas.drawBitmap(nb, 0f, 0f, null)
                canvas.drawBitmap(pb, 0f, 0f, null)
                c
            }

            // 1. Раскраска
            Image(
                bitmap = composite.asImageBitmap(),
                contentDescription = painting.title,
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
                    .pointerInput(scale, offset, canvasSize, repaintTick, st.selectedColorId) {
                        detectTapGestures { tap ->
                            val cw = canvasSize.width.toFloat()
                            val ch = canvasSize.height.toFloat()
                            val iw = nb.width.toFloat()
                            val ih = nb.height.toFloat()
                            if (cw <= 0f || ch <= 0f) return@detectTapGestures
                            val fit = minOf(cw / iw, ch / ih)
                            val drawnW = iw * fit
                            val drawnH = ih * fit
                            val cx = cw / 2f + offset.x
                            val cy = ch / 2f + offset.y
                            val relX = (tap.x - cx) / scale + drawnW / 2f
                            val relY = (tap.y - cy) / scale + drawnH / 2f
                            val px = (relX / fit).toInt()
                            val py = (relY / fit).toInt()
                            if (px in 0 until nb.width && py in 0 until nb.height) {
                                val rid = rd.regionMask[py * nb.width + px]
                                if (rid > 0) {
                                    val center = rd.regionCenter(rid) ?: (px to py)
                                    when (st.tryColorAt(rid)) {
                                        GameState.ColorResult.Success -> {
                                            repaintTick++
                                            val hex = pal.colors[st.selectedColorId.toString()] ?: "#FFFFFF"
                                            val parsed = try {
                                                AndroidColor.parseColor(hex)
                                            } catch (e: Exception) {
                                                AndroidColor.WHITE
                                            }
                                            val base = System.currentTimeMillis()
                                            particles = (0 until 8).map { i ->
                                                SplashParticle(
                                                    x = center.first.toFloat(),
                                                    y = center.second.toFloat(),
                                                    angle = (i * (360f / 8)) * Math.PI.toFloat() / 180f,
                                                    speed = 20f + (i % 3) * 10f,
                                                    color = Color(parsed),
                                                    size = 6f + (i % 2) * 3f,
                                                    createdAt = base
                                                )
                                            }
                                        }
                                        else -> Unit
                                    }
                                }
                            }
                        }
                    }
            )

            // 2. Подсветка активного цвета (шахматная сетка на незакрашенных регионах выбранного цвета)
            val highlightRegions = remember(st.selectedColorId, repaintTick, rd) {
                rd.allRegionIds.filter { !rd.isColored(it) && rd.colorOf(it) == st.selectedColorId }
            }
            if (highlightRegions.isNotEmpty()) {
                ComposeCanvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer(
                            scaleX = scale,
                            scaleY = scale,
                            translationX = offset.x,
                            translationY = offset.y
                        )
                ) {
                    val cw = size.width
                    val ch = size.height
                    val iw = nb.width.toFloat()
                    val ih = nb.height.toFloat()
                    val fit = minOf(cw / iw, ch / ih)
                    val drawnW = iw * fit
                    val drawnH = ih * fit
                    val left = (cw - drawnW) / 2f
                    val top = (ch - drawnH) / 2f

                    val mask = rd.regionMask
                    val w = rd.width
                    val h = rd.height
                    val step = 2
                    val cell = fit * step

                    for (rid in highlightRegions) {
                        // Перебираем с шагом 2 для скорости
                        var y = 0
                        while (y < h) {
                            var x = 0
                            while (x < w) {
                                if (mask[y * w + x] == rid) {
                                    val isBlue = (((x / 6) + (y / 6)) % 2 == 0)
                                    drawRect(
                                        color = if (isBlue) Color(0x663D5A80) else Color(0x66FFFFFF),
                                        topLeft = Offset(left + x * fit, top + y * fit),
                                        size = Size(cell, cell)
                                    )
                                }
                                x += step
                            }
                            y += step
                        }
                    }
                }
            }

            // 3. Брызги
            SplashOverlay(particles = particles)

            // 4. Волна завершения
            if (completionTrigger) {
                CompletionWave(
                    width = canvasSize.width.toFloat(),
                    height = canvasSize.height.toFloat(),
                    trigger = completionTrigger
                )
            }
        }

        // ---- Прогресс ----
        Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp)) {
            LinearProgressIndicator(
                progress = { st.progress },
                modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                color = AccentViolet,
                trackColor = DarkSurface
            )
            Text(
                "${(st.progress * 100).toInt()}%",
                color = DarkTextSecondary,
                fontSize = 12.sp,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        // ---- Палитра ----
        LazyRow(
            Modifier.fillMaxWidth().padding(vertical = 12.dp),
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            items(pal.colors.entries.toList().sortedBy { it.key.toInt() }) { entry ->
                val key = entry.key
                val color = Color(AndroidColor.parseColor(entry.value))
                val cid = key.toInt()
                ColorSwatch(
                    number = key,
                    color = color,
                    selected = st.selectedColorId == cid,
                    onClick = { st.selectColor(cid) }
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
    badgeText: String? = null
) {
    Box(
        Modifier.size(50.dp).clip(CircleShape).background(DarkSurface)
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        icon()
        if (badgeText != null) {
            Box(
                Modifier.align(Alignment.TopEnd).offset(x = 4.dp, y = (-4).dp)
                    .clip(CircleShape).background(AccentCoral)
                    .padding(horizontal = 5.dp, vertical = 1.dp)
            ) {
                Text(
                    badgeText,
                    color = Color.White,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun ColorSwatch(
    number: String,
    color: Color,
    selected: Boolean,
    onClick: () -> Unit
) {
    val size = if (selected) 74.dp else 64.dp
    Box(
        Modifier.size(size).clip(CircleShape).background(color)
            .border(
                if (selected) 4.dp else 2.dp,
                if (selected) Color.White else DarkSurface,
                CircleShape
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = number,
            color = readableTextColor(color),
            fontWeight = FontWeight.Black,
            fontSize = if (selected) 24.sp else 20.sp,
            textAlign = TextAlign.Center
        )
    }
}

private fun readableTextColor(bg: Color): Color {
    val lum = 0.299f * bg.red + 0.587f * bg.green + 0.114f * bg.blue
    return if (lum > 0.6f) Color(0xFF1A1A1A) else Color.White
}

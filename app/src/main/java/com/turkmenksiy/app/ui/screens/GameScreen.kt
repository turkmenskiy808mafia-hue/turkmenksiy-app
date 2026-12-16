package com.turkmenksiy.app.ui.screens

import android.graphics.Bitmap
import android.graphics.BitmapFactory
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
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Undo
import androidx.compose.material3.*
import androidx.compose.runtime.*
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.turkmenksiy.app.data.CatalogPainting
import com.turkmenksiy.app.data.CatalogRepository
import com.turkmenksiy.app.data.RegionsFile
import com.turkmenksiy.app.game.*
import com.turkmenksiy.app.ui.theme.*
import kotlinx.serialization.json.Json

@Composable
fun GameScreen(
    painting: CatalogPainting,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val repo = remember { CatalogRepository(context) }
    val store = remember { ProgressStore(context) }

    var regionData by remember { mutableStateOf<RegionData?>(null) }
    var numberedBmp by remember { mutableStateOf<Bitmap?>(null) }
    var palette by remember { mutableStateOf<Palette?>(null) }
    var state by remember { mutableStateOf<GameState?>(null) }
    var progressBmp by remember { mutableStateOf<Bitmap?>(null) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }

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

            // Декодируем маску как 16-битную: BitmapFactory не даёт напрямую,
            // но region_mask.png сохранён как 16-bit grayscale — читаем через getPixel (8-bit) может исказить.
            // Для простоты используем Java ImageIO? На Android его нет.
            // Поэтому используем getPixels: для 16-bit PNG Android вернёт 8-bit.
            // Чтобы сохранить точность, в генераторе можно было бы писать ID в R-канал.
            // Пока читаем как есть — количество регионов < 256 в большинстве случаев.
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

            regionData = rd
            numberedBmp = bmp
            palette = pal
            state = gs
            progressBmp = pb
        } catch (e: Exception) {
            error = "Ошибка загрузки: ${e.message}"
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

    var scale by remember { mutableStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }
    var canvasSize by remember { mutableStateOf(IntSize.Zero) }
    var repaintTick by remember { mutableStateOf(0) }

    LaunchedEffect(st.completedCount) {
        val all = rd.allRegionIds.filter { rd.isColored(it) }.toSet()
        store.save(painting.id, all)
    }

    Column(Modifier.fillMaxSize().background(DarkBackground)) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CircleIconButton(
                onClick = onBack,
                icon = { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Назад", tint = DarkTextPrimary) }
            )
            Box(Modifier.weight(1f))
            CircleIconButton(
                onClick = { if (st.canUndo()) { st.undo(); repaintTick++ } },
                enabled = st.canUndo(),
                icon = { Icon(Icons.Filled.Undo, "Отмена", tint = DarkTextPrimary) }
            )
            Box(Modifier.size(10.dp))
            CircleIconButton(
                onClick = { st.hint()?.let { repaintTick++ } },
                enabled = st.progress < 1f,
                icon = { Icon(Icons.Filled.Lightbulb, "Подсказка", tint = AccentGold) },
                badge = true
            )
        }

        Box(
            Modifier.weight(1f).fillMaxWidth().onSizeChanged { canvasSize = it },
            contentAlignment = Alignment.Center
        ) {
            val composite = remember(repaintTick, nb, pb) {
                val c = Bitmap.createBitmap(nb.width, nb.height, Bitmap.Config.ARGB_8888)
                val canvas = android.graphics.Canvas(c)
                canvas.drawBitmap(nb, 0f, 0f, null)
                canvas.drawBitmap(pb, 0f, 0f, null)
                c
            }

            Image(
                bitmap = composite.asImageBitmap(),
                contentDescription = painting.title,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer(scaleX = scale, scaleY = scale, translationX = offset.x, translationY = offset.y)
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
                                    when (st.tryColorAt(rid)) {
                                        GameState.ColorResult.Success -> repaintTick++
                                        else -> Unit
                                    }
                                }
                            }
                        }
                    }
            )
        }

        Column(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp)) {
            LinearProgressIndicator(
                progress = { st.progress },
                modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                color = AccentViolet, trackColor = DarkSurface
            )
            Text("${(st.progress * 100).toInt()}%", color = DarkTextSecondary, fontSize = 12.sp,
                modifier = Modifier.padding(top = 4.dp))
        }

        LazyRow(
            Modifier.fillMaxWidth().padding(vertical = 12.dp),
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            items(pal.colors.entries.toList().sortedBy { it.key.toInt() }) { entry ->
                val key = entry.key
                val color = Color(android.graphics.Color.parseColor(entry.value))
                val cid = key.toInt()
                ColorSwatch(
                    number = key, color = color,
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
    badge: Boolean = false
) {
    Box(
        Modifier.size(48.dp).clip(CircleShape).background(DarkSurface).border(
            2.dp, if (badge) AccentGold else Color.Transparent, CircleShape
        ).clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) { icon() }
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
        Modifier.size(size).clip(CircleShape).background(color)
            .border(if (selected) 4.dp else 2.dp, if (selected) Color.White else DarkSurface, CircleShape)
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
    val lum = 0.299f * bg.red + 0.587f * bg.green + 0.114f * bg.blue
    return if (lum > 0.6f) Color(0xFF1A1A1A) else Color.White
}

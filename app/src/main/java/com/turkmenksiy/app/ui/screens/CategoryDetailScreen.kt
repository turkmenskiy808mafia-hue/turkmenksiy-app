package com.turkmenksiy.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.turkmenksiy.app.data.CatalogPainting
import com.turkmenksiy.app.data.CatalogRepository
import com.turkmenksiy.app.ui.theme.*

@Composable
fun CategoryDetailScreen(
    categoryId: String,
    onBack: () -> Unit,
    onOpenPainting: (CatalogPainting) -> Unit
) {
    val context = LocalContext.current
    val repo = remember { CatalogRepository(context) }
    var paintings by remember { mutableStateOf<List<CatalogPainting>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }

    val categoryName = CATEGORIES.firstOrNull { it.first == categoryId }?.second ?: categoryId

    LaunchedEffect(categoryId) {
        try {
            val catalog = repo.loadCatalog()
            paintings = catalog.paintings.filter { it.category == categoryId }
        } catch (_: Exception) { }
        loading = false
    }

    Column(Modifier.fillMaxSize().background(DarkBackground)) {
        Row(
            Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, "Назад", tint = DarkTextPrimary)
            }
            Text(categoryName, style = MaterialTheme.typography.headlineMedium)
        }

        if (loading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = AccentCoral)
            }
        } else if (paintings.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("В этой категории пока нет раскрасок", color = DarkTextSecondary)
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(paintings) { p ->
                    PaintingCardNew(p, onClick = { onOpenPainting(p) })
                }
            }
        }
    }
}

@Composable
private fun PaintingCardNew(p: CatalogPainting, onClick: () -> Unit) {
    val thumbnailUrl = "https://raw.githubusercontent.com/turkmenskiy808mafia-hue/turkmenksiy-catalog/main/${p.path}/thumbnail.png"
    Box(
        Modifier
            .fillMaxWidth()
            .height(220.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(DarkSurface)
            .clickable { onClick() }
    ) {
        AsyncImage(
            model = thumbnailUrl,
            contentDescription = p.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(70.dp)
                .background(Brush.verticalGradient(listOf(Color.Transparent, Color(0xAA000000))))
        )
        Box(
            Modifier
                .align(Alignment.TopStart)
                .padding(8.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Color(0xFFFF6B35))
                .padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
            Text("NEW", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 11.sp)
        }
        Column(
            Modifier.align(Alignment.BottomStart).padding(10.dp)
        ) {
            Text(p.title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp, maxLines = 1)
            Text("${p.colorCount} цветов", color = Color(0xFFCCCCCC), fontSize = 11.sp)
        }
    }
}

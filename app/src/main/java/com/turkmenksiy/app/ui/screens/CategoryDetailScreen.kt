package com.turkmenksiy.app.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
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

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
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
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(paintings) { painting ->
                    PaintingCard(painting, onClick = { onOpenPainting(painting) })
                }
            }
        }
    }
}

@Composable
private fun PaintingCard(p: CatalogPainting, onClick: () -> Unit) {
    val thumbnailUrl = "https://raw.githubusercontent.com/turkmenskiy808mafia-hue/turkmenksiy-catalog/main/${p.path}/thumbnail.png"
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = DarkSurface)
    ) {
        Column {
            AsyncImage(
                model = thumbnailUrl,
                contentDescription = p.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
            )
            Column(modifier = Modifier.padding(12.dp)) {
                Text(p.title, color = DarkTextPrimary, maxLines = 1)
                Text("${p.colorCount} цветов · ${p.regionCount} регионов",
                    color = DarkTextSecondary,
                    style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

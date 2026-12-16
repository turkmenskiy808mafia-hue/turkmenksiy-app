package com.turkmenksiy.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.turkmenksiy.app.data.CatalogPainting
import com.turkmenksiy.app.ui.theme.*

@Composable
fun PaintingPreviewScreen(
    painting: CatalogPainting,
    onBack: () -> Unit,
    onStart: () -> Unit
) {
    val baseUrl = "https://raw.githubusercontent.com/turkmenskiy808mafia-hue/turkmenksiy-catalog/main/${painting.path}/"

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
            Text(painting.title, style = MaterialTheme.typography.headlineMedium, color = DarkTextPrimary)
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            AsyncImage(
                model = "${baseUrl}reference.png",
                contentDescription = painting.title,
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize()
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(painting.title, style = MaterialTheme.typography.titleLarge, color = DarkTextPrimary)
            Text("${painting.colorCount} цветов · ${painting.regionCount} регионов · ${painting.difficulty}",
                color = DarkTextSecondary)
            Button(
                onClick = onStart,
                modifier = Modifier.fillMaxWidth().height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AccentCoral)
            ) {
                Text("Начать раскрашивать", color = WarmSurface, style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

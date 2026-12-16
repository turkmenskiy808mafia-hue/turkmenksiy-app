package com.turkmenksiy.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.turkmenksiy.app.data.CatalogPainting
import com.turkmenksiy.app.data.CatalogRepository
import com.turkmenksiy.app.ui.theme.*

val CATEGORIES = listOf(
    "people" to "Люди",
    "animals" to "Животные",
    "fantasy" to "Фэнтези",
    "cinema" to "Кино",
    "music" to "Музыка",
    "games" to "Игры",
    "aesthetics" to "Эстетика",
    "mandala" to "Мандала",
    "food" to "Еда"
)

@Composable
fun CategoriesScreen(
    onBack: () -> Unit,
    onOpenCategory: (String) -> Unit
) {
    val context = LocalContext.current
    val repo = remember { CatalogRepository(context) }
    var paintings by remember { mutableStateOf<List<CatalogPainting>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        try {
            val catalog = repo.loadCatalog()
            paintings = catalog.paintings
        } catch (e: Exception) {
            error = "Ошибка загрузки: ${e.message}"
        } finally {
            loading = false
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, "Назад", tint = DarkTextPrimary)
            }
            Text("Категории", style = MaterialTheme.typography.headlineMedium)
        }

        when {
            loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = AccentCoral)
            }
            error != null -> Box(Modifier.fillMaxSize().padding(20.dp), contentAlignment = Alignment.Center) {
                Text(error ?: "", color = AccentCoral)
            }
            else -> LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(CATEGORIES) { (id, name) ->
                    val count = paintings.count { it.category == id }
                    CategoryCard(
                        name = name,
                        count = count,
                        onClick = { onOpenCategory(id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun CategoryCard(name: String, count: Int, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = DarkSurface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(name, style = MaterialTheme.typography.titleLarge, color = DarkTextPrimary)
                Text("$count раскрасок", style = MaterialTheme.typography.bodyMedium, color = DarkTextSecondary)
            }
            Text("→", style = MaterialTheme.typography.headlineMedium, color = AccentCoral)
        }
    }
}

package com.turkmenksiy.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.turkmenksiy.app.ui.theme.AccentGold
import com.turkmenksiy.app.ui.theme.CoralPrimary
import com.turkmenksiy.app.ui.theme.WarmBackground
import com.turkmenksiy.app.ui.theme.WarmSurface

@Composable
fun HomeScreen(
    onOpenCategories: () -> Unit,
    onOpenCollection: () -> Unit,
    onOpenDaily: () -> Unit,
    onOpenSettings: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmBackground)
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column(modifier = Modifier.padding(top = 24.dp)) {
            Text(
                text = "TURKMENSKIY",
                style = MaterialTheme.typography.displayLarge,
                fontWeight = FontWeight.Black
            )
            Text(
                text = "Premium Paint by Number",
                style = MaterialTheme.typography.bodyMedium
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(160.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(
                    Brush.linearGradient(listOf(CoralPrimary, AccentGold))
                )
                .padding(20.dp),
            contentAlignment = Alignment.BottomStart
        ) {
            Column {
                Text(
                    text = "Новые раскраски",
                    style = MaterialTheme.typography.headlineMedium,
                    color = WarmSurface
                )
                Text(
                    text = "Каждый день — новая картина",
                    style = MaterialTheme.typography.bodyMedium,
                    color = WarmSurface
                )
            }
        }

        SectionButton("Категории", "Демо-раскраска", onOpenCategories)
        SectionButton("Моя коллекция", "Завершённые картины", onOpenCollection)
        SectionButton("Ежедневное задание", "Одна картина в день", onOpenDaily)
        SectionButton("Настройки", "Звук, тема, очистка кэша", onOpenSettings)

        Spacer(modifier = Modifier.weight(1f))
    }
}

@Composable
private fun SectionButton(title: String, subtitle: String, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = WarmSurface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleLarge)
                Text(subtitle, style = MaterialTheme.typography.bodyMedium)
            }
            Text("→", style = MaterialTheme.typography.headlineMedium, color = CoralPrimary)
        }
    }
}

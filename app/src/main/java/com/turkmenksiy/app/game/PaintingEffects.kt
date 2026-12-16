package com.turkmenksiy.app.game

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

data class SplashParticle(
    val x: Float,
    val y: Float,
    val angle: Float,
    val speed: Float,
    val color: Color,
    val size: Float,
    val createdAt: Long
)

@Composable
fun SplashOverlay(
    particles: List<SplashParticle>,
    modifier: Modifier = Modifier
) {
    var tick by remember(particles) { mutableStateOf(0) }
    LaunchedEffect(particles) {
        if (particles.isNotEmpty()) {
            val start = System.currentTimeMillis()
            while (System.currentTimeMillis() - start < 700) {
                tick++
                delay(16)
            }
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val now = System.currentTimeMillis() + tick * 0L
        particles.forEach { p ->
            val age = (now - p.createdAt) / 1000f
            if (age in 0f..0.6f) {
                val dist = p.speed * age * 10f
                val px = p.x + cos(p.angle) * dist
                val py = p.y + sin(p.angle) * dist
                val alpha = (1f - age / 0.6f).coerceIn(0f, 1f)
                drawCircle(
                    color = p.color.copy(alpha = alpha),
                    radius = p.size * (1f - age * 0.5f),
                    center = Offset(px, py)
                )
            }
        }
    }
}

@Composable
fun CompletionWave(
    width: Float,
    height: Float,
    trigger: Boolean,
    onFinished: () -> Unit = {}
) {
    val progress = remember { Animatable(0f) }
    LaunchedEffect(trigger) {
        if (trigger) {
            progress.snapTo(0f)
            progress.animateTo(
                1f,
                animationSpec = tween(1600, easing = FastOutSlowInEasing)
            )
            onFinished()
        }
    }
    if (trigger) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = width / 2f
            val cy = height / 2f
            val maxR = hypot(width.toDouble(), height.toDouble()).toFloat() / 2f
            val r = maxR * progress.value
            drawCircle(
                color = Color.White.copy(alpha = (1f - progress.value) * 0.6f),
                radius = r,
                center = Offset(cx, cy),
                style = Stroke(width = 40f)
            )
        }
    }
}

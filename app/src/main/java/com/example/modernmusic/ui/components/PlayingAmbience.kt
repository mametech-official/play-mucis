package com.example.modernmusic.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import kotlin.math.PI
import kotlin.math.sin

/** Dinleme ekranındaki yumuşak ışık ve yükselen parçacıklar. Müzik durunca donar. */
@Composable
fun PlayingAmbience(isPlaying: Boolean, color: Color) {
    var time by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(isPlaying) {
        var last = 0L
        while (isPlaying) {
            withFrameMillis { now ->
                if (last != 0L) time += (now - last) / 1000f
                last = now
            }
        }
    }

    Canvas(Modifier.fillMaxSize()) {
        val pulse = 0.5f + 0.5f * sin(time * 1.6f)
        val center = Offset(size.width / 2f, size.height * 0.34f)
        val radius = size.width * (0.65f + 0.12f * pulse)
        drawCircle(
            brush = Brush.radialGradient(
                listOf(color.copy(alpha = 0.35f), Color.Transparent),
                center = center,
                radius = radius
            ),
            radius = radius,
            center = center
        )
        for (i in 0 until 40) {
            val seed = (i * 0.618034f) % 1f
            val rise = (i * 0.37f + time * (0.02f + 0.03f * seed)) % 1f
            val x = seed * size.width + sin(time * 0.6f + i) * 24f
            val y = size.height * (1f - rise)
            val alpha = 0.55f * sin(rise * PI.toFloat()).coerceAtLeast(0f)
            drawCircle(Color.White.copy(alpha = alpha), radius = 2f + 4f * seed, center = Offset(x, y))
        }
    }
}

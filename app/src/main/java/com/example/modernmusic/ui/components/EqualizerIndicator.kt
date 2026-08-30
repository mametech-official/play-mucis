package com.example.modernmusic.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.modernmusic.theme.NeonOrange
import com.example.modernmusic.theme.CyberCyan

@Composable
fun EqualizerIndicator(
    barCount: Int = 5,
    color: Color = NeonOrange
) {
    val infiniteTransition = rememberInfiniteTransition(label = "eq")
    val delays = listOf(0, 150, 75, 225, 50)
    val heights = delays.mapIndexed { i, delay ->
        infiniteTransition.animateFloat(
            initialValue = 0.2f,
            targetValue  = 1f,
            animationSpec = infiniteRepeatable(
                animation  = tween(600 + i * 80, easing = FastOutSlowInEasing, delayMillis = delay),
                repeatMode = RepeatMode.Reverse
            ),
            label = "bar$i"
        )
    }

    Canvas(modifier = Modifier.size(32.dp)) {
        val barWidth  = size.width / (barCount * 2 - 1)
        val maxHeight = size.height

        heights.forEachIndexed { i, height ->
            val barH = maxHeight * height.value.coerceIn(0.15f, 1f)
            val x    = i * barWidth * 2f
            val y    = (maxHeight - barH)

            drawRect(
                color  = color,
                topLeft = Offset(x, y),
                size   = Size(barWidth * 0.85f, barH),
                alpha  = 0.9f
            )
        }
    }
}

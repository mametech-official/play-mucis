package com.example.modernmusic.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.example.modernmusic.theme.BackgroundStyle
import com.example.modernmusic.theme.ThemeColors

import androidx.compose.foundation.layout.BoxScope

@Composable
fun ThemedBackground(
    tc: ThemeColors,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "bg_anim")
    
    // Animate a sweeping offset for Mesh/Glow
    val offset1 by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            animation = tween(15000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "offset1"
    )

    val bgModifier = Modifier.background(tc.background).then(
        when (tc.backgroundStyle) {
            BackgroundStyle.SOLID -> Modifier
            BackgroundStyle.GRADIENT_LINEAR -> Modifier.background(
                Brush.linearGradient(
                    colors = listOf(tc.background, tc.surface, tc.background),
                    start = Offset(0f, 0f),
                    end = Offset(offset1, offset1)
                )
            )
            BackgroundStyle.GRADIENT_RADIAL -> Modifier.background(
                Brush.radialGradient(
                    colors = listOf(tc.surface, tc.background),
                    center = Offset(offset1 / 2f, offset1 / 2f),
                    radius = 1200f
                )
            )
            BackgroundStyle.GLOW -> Modifier.background(
                Brush.radialGradient(
                    colors = listOf(tc.primary.copy(alpha = 0.15f), tc.background),
                    center = Offset(500f, 300f),
                    radius = 1000f
                )
            )
            BackgroundStyle.MESH -> Modifier.background(
                Brush.linearGradient(
                    colors = listOf(tc.surface.copy(alpha = 0.5f), tc.background),
                    start = Offset(offset1, 0f),
                    end = Offset(0f, offset1)
                )
            )
        }
    )

    Box(modifier = modifier.fillMaxSize().then(bgModifier)) {
        content()
    }
}

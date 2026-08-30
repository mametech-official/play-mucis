package com.example.modernmusic.ui.components

import android.graphics.Bitmap
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.palette.graphics.Palette
import com.example.modernmusic.theme.DarkBg
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.unit.dp

@Composable
fun DynamicBackground(
    bitmap: Bitmap?,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    var dominantColor by remember { mutableStateOf(DarkBg) }
    var vibrantColor  by remember { mutableStateOf(DarkBg) }

    LaunchedEffect(bitmap) {
        if (bitmap != null) {
            withContext(Dispatchers.Default) {
                try {
                    val palette = Palette.from(bitmap).generate()
                    val dom = palette.getDominantColor(DarkBg.toArgb())
                    val vib = palette.getVibrantColor(dom)
                    val dark = palette.getDarkVibrantColor(dom)
                    dominantColor = Color(dark).copy(alpha = 0.9f)
                    vibrantColor  = Color(vib).copy(alpha = 0.6f)
                } catch (_: Exception) {}
            }
        } else {
            dominantColor = DarkBg
            vibrantColor  = DarkBg
        }
    }

    val animDominant by animateColorAsState(
        targetValue = dominantColor,
        animationSpec = tween(durationMillis = 1200),
        label = "dominant"
    )
    val animVibrant by animateColorAsState(
        targetValue = vibrantColor,
        animationSpec = tween(durationMillis = 1400),
        label = "vibrant"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(DarkBg)
    ) {
        if (bitmap != null) {
            androidx.compose.foundation.Image(
                bitmap = bitmap.asImageBitmap(),
                contentDescription = null,
                contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .blur(50.dp, BlurredEdgeTreatment.Unbounded)
                    .alpha(0.6f)
            )
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            animDominant.copy(alpha = 0.5f),
                            animVibrant.copy(alpha = 0.4f),
                            DarkBg.copy(alpha = 0.95f)
                        )
                    )
                )
        )
        content()
    }
}

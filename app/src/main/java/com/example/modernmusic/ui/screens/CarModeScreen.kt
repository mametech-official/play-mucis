package com.example.modernmusic.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.modernmusic.data.model.Song
import com.example.modernmusic.theme.*

@Composable
fun CarModeScreen(
    currentSong: Song?,
    isPlaying: Boolean,
    onPlayPauseClick: () -> Unit,
    onNextClick: () -> Unit,
    onPreviousClick: () -> Unit,
    onShuffleClick: () -> Unit,
    onExitCarMode: () -> Unit,
    modifier: Modifier = Modifier
) {
    val appTheme by ThemeManager.currentTheme.collectAsState()
    val tc = ThemeManager.getColors(appTheme)

    // Subtle background pulse when playing
    val infiniteTransition = rememberInfiniteTransition(label = "car")
    val bgAlpha by infiniteTransition.animateFloat(
        initialValue = 0.05f, targetValue = 0.18f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000), repeatMode = RepeatMode.Reverse
        ), label = "carBg"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    listOf(
                        tc.primary.copy(alpha = if (isPlaying) bgAlpha else 0.05f),
                        tc.background
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 32.dp, vertical = 24.dp)
                .statusBarsPadding()
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Header
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("🚗 Araba Modu", color = TextSecondary, fontSize = 14.sp)
                TextButton(onClick = onExitCarMode) {
                    Text("Çıkış", color = TextMuted, fontSize = 14.sp)
                }
            }

            // Song info (large)
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                // Big vinyl-style circle
                Box(
                    modifier = Modifier
                        .size(160.dp)
                        .shadow(24.dp, CircleShape, spotColor = tc.primary)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(listOf(tc.primary.copy(0.6f), tc.card))),
                    contentAlignment = Alignment.Center
                ) {
                    Text("🎵", fontSize = 56.sp)
                }

                Spacer(Modifier.height(24.dp))

                Text(
                    currentSong?.title ?: "Çalmıyor",
                    color = TextPrimary, fontSize = 26.sp, fontWeight = FontWeight.Black,
                    maxLines = 2, overflow = TextOverflow.Ellipsis,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    currentSong?.artist ?: "",
                    color = TextSecondary, fontSize = 18.sp
                )
            }

            // LARGE Controls
            Column(verticalArrangement = Arrangement.spacedBy(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                // Main play row
                Row(
                    horizontalArrangement = Arrangement.spacedBy(20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LargeControlButton(
                        icon    = Icons.Default.SkipPrevious,
                        label   = "Önceki",
                        onClick = onPreviousClick,
                        color   = tc.card,
                        size    = 80.dp
                    )
                    LargeControlButton(
                        icon    = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                        label   = if (isPlaying) "Duraklat" else "Çal",
                        onClick = onPlayPauseClick,
                        color   = tc.primary,
                        size    = 100.dp
                    )
                    LargeControlButton(
                        icon    = Icons.Default.SkipNext,
                        label   = "Sonraki",
                        onClick = onNextClick,
                        color   = tc.card,
                        size    = 80.dp
                    )
                }
                LargeControlButton(
                    icon    = Icons.Default.Shuffle,
                    label   = "Karıştır",
                    onClick = onShuffleClick,
                    color   = tc.card,
                    size    = 64.dp
                )
            }
        }
    }
}

@Composable
private fun LargeControlButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit,
    color: Color,
    size: androidx.compose.ui.unit.Dp
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        IconButton(
            onClick  = onClick,
            modifier = Modifier
                .size(size)
                .shadow(12.dp, CircleShape)
                .clip(CircleShape)
                .background(color)
                .border(1.dp, Color.White.copy(alpha = 0.12f), CircleShape)
        ) {
            Icon(icon, label, tint = Color.White, modifier = Modifier.size(size * 0.45f))
        }
        Spacer(Modifier.height(6.dp))
        Text(label, color = TextSecondary, fontSize = 11.sp)
    }
}

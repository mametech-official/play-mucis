package com.example.modernmusic.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.modernmusic.data.model.Song
import com.example.modernmusic.theme.*
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun AmbientScreen(
    currentSong: Song?,
    isPlaying: Boolean,
    currentPosition: Long,
    duration: Long,
    onPlayPauseClick: () -> Unit,
    onNextClick: () -> Unit,
    onPreviousClick: () -> Unit,
    onExitAmbient: () -> Unit,
    modifier: Modifier = Modifier
) {
    val appTheme by ThemeManager.currentTheme.collectAsState()
    val tc = ThemeManager.getColors(appTheme)

    // Live clock
    var currentTime by remember { mutableStateOf("") }
    var currentDate by remember { mutableStateOf("") }
    LaunchedEffect(Unit) {
        while (true) {
            val now = System.currentTimeMillis()
            currentTime = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(now))
            currentDate = SimpleDateFormat("EEEE, d MMMM", Locale.getDefault()).format(Date(now))
            kotlinx.coroutines.delay(10_000)
        }
    }

    // Gentle glow pulse
    val infiniteTransition = rememberInfiniteTransition(label = "ambient")
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.15f, targetValue = 0.45f,
        animationSpec = infiniteRepeatable(
            animation = tween(3000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ), label = "ambientGlow"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black),
        contentAlignment = Alignment.Center
    ) {
        // Background glow
        Box(
            modifier = Modifier
                .size(380.dp)
                .background(
                    Brush.radialGradient(
                        listOf(tc.primary.copy(alpha = glowAlpha), Color.Transparent)
                    )
                )
        )

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.padding(24.dp)
        ) {
            // Giant Clock
            Text(
                text = currentTime,
                color = TextPrimary,
                fontSize = 88.sp,
                fontWeight = FontWeight.Thin,
                letterSpacing = (-2).sp
            )
            Text(
                text = currentDate,
                color = TextSecondary,
                fontSize = 16.sp,
                letterSpacing = 1.sp
            )

            Spacer(Modifier.height(20.dp))

            // Currently playing
            if (currentSong != null) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color.White.copy(alpha = 0.06f))
                        .padding(horizontal = 24.dp, vertical = 16.dp)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("🎵 Şimdi Çalıyor",
                            color = tc.primary, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                        Spacer(Modifier.height(6.dp))
                        Text(currentSong.title, color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Medium,
                            maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(currentSong.artist, color = TextSecondary, fontSize = 14.sp,
                            maxLines = 1, overflow = TextOverflow.Ellipsis)

                        Spacer(Modifier.height(12.dp))

                        // Minimal progress bar
                        val progress = if (duration > 0) (currentPosition.toFloat() / duration).coerceIn(0f, 1f) else 0f
                        LinearProgressIndicator(
                            progress     = { progress },
                            modifier     = Modifier.fillMaxWidth().height(3.dp).clip(RoundedCornerShape(2.dp)),
                            color        = tc.primary,
                            trackColor   = Color.White.copy(alpha = 0.12f)
                        )

                        Spacer(Modifier.height(16.dp))

                        // Controls
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(20.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(onClick = onPreviousClick) {
                                Icon(Icons.Default.SkipPrevious, null,
                                    tint = TextSecondary, modifier = Modifier.size(28.dp))
                            }
                            IconButton(
                                onClick = onPlayPauseClick,
                                modifier = Modifier
                                    .size(60.dp)
                                    .clip(androidx.compose.foundation.shape.CircleShape)
                                    .background(tc.primary)
                            ) {
                                Icon(
                                    if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                    null, tint = Color.White, modifier = Modifier.size(32.dp)
                                )
                            }
                            IconButton(onClick = onNextClick) {
                                Icon(Icons.Default.SkipNext, null,
                                    tint = TextSecondary, modifier = Modifier.size(28.dp))
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            TextButton(onClick = onExitAmbient) {
                Text("Çıkış", color = TextMuted, fontSize = 13.sp)
            }
        }
    }
}

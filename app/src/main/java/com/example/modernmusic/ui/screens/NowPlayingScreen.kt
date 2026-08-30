package com.example.modernmusic.ui.screens

import android.graphics.Bitmap
import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.*
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*
import androidx.media3.common.Player
import coil.compose.AsyncImage
import coil.compose.AsyncImagePainter
import coil.compose.rememberAsyncImagePainter
import com.example.modernmusic.data.model.Song
import com.example.modernmusic.theme.*
import com.example.modernmusic.ui.components.DynamicBackground
import com.example.modernmusic.ui.components.ParticleExplosion
import androidx.compose.foundation.basicMarquee

@Composable
fun NowPlayingScreen(
    song: Song?,
    isPlaying: Boolean,
    currentPosition: Long,
    duration: Long,
    isShuffle: Boolean,
    repeatMode: Int,
    onCollapseClick: () -> Unit,
    onPlayPauseClick: () -> Unit,
    onPreviousClick: () -> Unit,
    onNextClick: () -> Unit,
    onSeek: (Long) -> Unit,
    onToggleShuffle: () -> Unit,
    onToggleRepeat: () -> Unit,
    onToggleFavorite: (Song) -> Unit,
    onOpenCarMode: () -> Unit = {},
    onOpenSleepTimer: () -> Unit = {},
    onOpenEqualizer: () -> Unit = {},
    onOpenTagEditor: (Song) -> Unit = {},
    onOpenRingtoneCutter: (Song) -> Unit = {},
    onOpenPlayerStyles: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    if (song == null) return

    var isUserSeeking   by remember { mutableStateOf(false) }
    var seekPosition    by remember { mutableFloatStateOf(0f) }
    var albumBitmap     by remember { mutableStateOf<Bitmap?>(null) }
    var particleTrigger by remember { mutableIntStateOf(0) }
    var heartX          by remember { mutableFloatStateOf(0f) }
    var heartY          by remember { mutableFloatStateOf(0f) }

    // Vinyl rotation animation
    val infiniteTransition = rememberInfiniteTransition(label = "vinyl")
    val vinylAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue  = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(8000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "vinylAngle"
    )
    // Pickup arm angle: retracted (−30°) when paused, on record when playing (15°)
    val armAngle by animateFloatAsState(
        targetValue    = if (isPlaying) 15f else -30f,
        animationSpec  = tween(700, easing = FastOutSlowInEasing),
        label          = "armAngle"
    )

    val currentProgress = if (isUserSeeking) seekPosition
    else if (duration > 0) (currentPosition.toFloat() / duration.toFloat()).coerceIn(0f, 1f) else 0f

    DynamicBackground(bitmap = albumBitmap, modifier = modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.8f)).clickable(enabled = true) {}) {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(horizontal = 24.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // ── Top Bar ──────────────────────────────────────────────
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onCollapseClick) {
                        Icon(Icons.Default.KeyboardArrowDown, "Collapse", tint = Color.White, modifier = Modifier.size(32.dp))
                    }

                    Row {
                        IconButton(onClick = onOpenPlayerStyles) {
                            Icon(Icons.Default.Checkroom, "Themes", tint = Color.White)
                        }
                        IconButton(onClick = onOpenEqualizer) {
                            Icon(Icons.Default.Tune, "Equalizer", tint = Color.White)
                        }
                        var expanded by remember { mutableStateOf(false) }
                        Box {
                            IconButton(onClick = { expanded = true }) {
                                Icon(Icons.Default.MoreVert, "Options", tint = Color.White)
                            }
                            DropdownMenu(
                                expanded = expanded,
                                onDismissRequest = { expanded = false },
                                modifier = Modifier.background(DarkCard)
                            ) {
                                DropdownMenuItem(text = { Text("🚗 Araba Modu", color = TextPrimary) }, onClick = { expanded = false; onOpenCarMode() })
                                DropdownMenuItem(text = { Text("😴 Uyku Zamanlayıcısı", color = TextPrimary) }, onClick = { expanded = false; onOpenSleepTimer() })
                                DropdownMenuItem(text = { Text("🏷️ Etiket Düzenle", color = TextPrimary) }, onClick = { expanded = false; onOpenTagEditor(song) })
                                DropdownMenuItem(text = { Text("✂️ Zil Sesi Yap", color = TextPrimary) }, onClick = { expanded = false; onOpenRingtoneCutter(song) })
                            }
                        }
                    }
                }

                Spacer(Modifier.height(32.dp))

                val playerStyle by ThemeManager.currentPlayerStyle.collectAsState()

                // ── Album Art Render based on PlayerStyle ─────────────────────────────
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.85f)
                        .aspectRatio(1f),
                    contentAlignment = Alignment.Center
                ) {
                    val painter = rememberAsyncImagePainter(
                        model = song.albumArtUri,
                        onState = { state ->
                            if (state is coil.compose.AsyncImagePainter.State.Success) {
                                val bmp = state.result.drawable
                                if (bmp is android.graphics.drawable.BitmapDrawable) {
                                    albumBitmap = bmp.bitmap
                                }
                            }
                        }
                    )
                    
                    when (playerStyle) {
                        com.example.modernmusic.theme.PlayerStyle.DEFAULT -> {
                            Image(
                                painter = painter,
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(24.dp))
                                    .border(1.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(24.dp))
                            )
                        }
                        com.example.modernmusic.theme.PlayerStyle.MODERN_VINYL -> {
                            // Outer blue vinyl ring
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .rotate(if (isPlaying) vinylAngle else vinylAngle)
                                    .shadow(32.dp, CircleShape, spotColor = NeonOrange.copy(alpha = 0.5f))
                                    .clip(CircleShape)
                                    .background(Brush.radialGradient(listOf(Color(0xFF28485C), Color(0xFF1B313F))))
                                    .border(2.dp, DarkBorder, CircleShape)
                            )
                            // Inner Album Art
                            Image(
                                painter = painter,
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxSize(0.4f)
                                    .clip(CircleShape)
                            )
                            // Center spindle dot
                            Box(modifier = Modifier.size(12.dp).clip(CircleShape).background(Color.White))
                        }
                        com.example.modernmusic.theme.PlayerStyle.CLASSIC_VINYL -> {
                            // Outer black vinyl ring
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .rotate(if (isPlaying) vinylAngle else vinylAngle)
                                    .shadow(32.dp, CircleShape, spotColor = NeonOrange.copy(alpha = 0.5f))
                                    .clip(CircleShape)
                                    .background(Color(0xFF111111))
                                    .border(2.dp, DarkBorder, CircleShape)
                            )
                            // Inner Album Art
                            Image(
                                painter = painter,
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxSize(0.35f)
                                    .clip(CircleShape)
                            )
                            // Center spindle dot
                            Box(modifier = Modifier.size(12.dp).clip(CircleShape).background(Color.White))
                        }
                        com.example.modernmusic.theme.PlayerStyle.CD -> {
                            // CD Frame
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(Color(0xFF1E1E24))
                                    .border(2.dp, Color.Gray.copy(alpha = 0.3f), RoundedCornerShape(16.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                // Spinning CD
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize(0.85f)
                                        .rotate(if (isPlaying) vinylAngle else vinylAngle)
                                        .clip(CircleShape)
                                        .background(Color(0xFFBBBBBB)) // Shiny CD back
                                        .border(2.dp, Color.DarkGray, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Image(
                                        painter = painter,
                                        contentDescription = null,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize().clip(CircleShape).alpha(0.6f) // CD cover print
                                    )
                                    Box(modifier = Modifier.size(40.dp).clip(CircleShape).background(Color(0xFF1E1E24)).border(1.dp, Color.LightGray, CircleShape))
                                }
                            }
                        }
                        com.example.modernmusic.theme.PlayerStyle.CASSETTE -> {
                            // Cassette Frame
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(1.6f) // Cassette ratio
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color(0xFF2E2E2E))
                                    .border(2.dp, Color.Gray.copy(alpha = 0.4f), RoundedCornerShape(12.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                // Label area
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(0.8f)
                                        .fillMaxHeight(0.7f)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color.White)
                                ) {
                                    Image(
                                        painter = painter,
                                        contentDescription = null,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                    // Spindles
                                    Row(
                                        modifier = Modifier.fillMaxWidth().align(Alignment.Center),
                                        horizontalArrangement = Arrangement.SpaceEvenly
                                    ) {
                                        Box(modifier = Modifier.size(30.dp).clip(CircleShape).background(Color.Black).rotate(if(isPlaying) vinylAngle else 0f)) {
                                            Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(Color.White).align(Alignment.CenterEnd))
                                        }
                                        Box(modifier = Modifier.size(30.dp).clip(CircleShape).background(Color.Black).rotate(if(isPlaying) vinylAngle else 0f)) {
                                            Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(Color.White).align(Alignment.CenterEnd))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(24.dp))

                // ── Title, Artist & Lyrics Tag ───────────────────────────────
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(song.title, color = Color.White, fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1, modifier = Modifier.basicMarquee())
                    Spacer(Modifier.height(4.dp))
                    Text(song.artist, color = Color.White.copy(alpha = 0.7f), fontSize = 16.sp,
                        maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Spacer(Modifier.height(8.dp))
                    
                    // Lyrics tag and Favorite Button
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color.White.copy(alpha = 0.15f))
                                .clickable { /* Add Lyrics */ }
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Şarkı sözü yok ", color = Color.White.copy(alpha = 0.6f), fontSize = 12.sp)
                            Text("Ekle", color = Color(0xFFC4BA70), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }

                        IconButton(onClick = { onToggleFavorite(song) }) {
                            Icon(
                                if (song.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                contentDescription = "Favorite",
                                tint = if (song.isFavorite) Color.Red else Color.White
                            )
                        }
                    }
                }

                Spacer(Modifier.weight(1f))

                // ── Seekbar ────────────────────────────────────────────────
                Column(modifier = Modifier.fillMaxWidth()) {
                    Slider(
                        value = currentProgress,
                        onValueChange = { isUserSeeking = true; seekPosition = it },
                        onValueChangeFinished = {
                            isUserSeeking = false
                            onSeek((seekPosition * duration).toLong())
                        },
                        colors = SliderDefaults.colors(
                            thumbColor       = Color.White,
                            activeTrackColor = Color.White,
                            inactiveTrackColor = Color.White.copy(alpha = 0.3f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        val displayMs = if (isUserSeeking) (seekPosition * duration).toLong() else currentPosition
                        Text(formatTime(displayMs), color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp)
                        Text(formatTime(duration),  color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp)
                    }
                }

                Spacer(Modifier.height(16.dp))

                // ── Controls ──────────────────────────────────────────────
                Row(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onToggleShuffle, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.Default.Shuffle, "Shuffle",
                            tint = if (isShuffle) Color(0xFFC4BA70) else Color.White,
                            modifier = Modifier.size(24.dp))
                    }

                    IconButton(
                        onClick = onPreviousClick,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(Icons.Default.SkipPrevious, "Previous",
                            tint = Color.White, modifier = Modifier.size(36.dp))
                    }

                    // Large Play/Pause
                    IconButton(
                        onClick = onPlayPauseClick,
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.2f))
                    ) {
                        Icon(
                            if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                            if (isPlaying) "Pause" else "Play",
                            tint = Color.White, modifier = Modifier.size(40.dp)
                        )
                    }

                    IconButton(
                        onClick = onNextClick,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(Icons.Default.SkipNext, "Next",
                            tint = Color.White, modifier = Modifier.size(36.dp))
                    }

                    IconButton(onClick = onToggleRepeat, modifier = Modifier.size(48.dp)) {
                        Icon(
                            if (repeatMode == Player.REPEAT_MODE_ONE) Icons.Default.RepeatOne else Icons.Default.Repeat,
                            "Repeat",
                            tint = if (repeatMode != Player.REPEAT_MODE_OFF) Color(0xFFC4BA70) else Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))
            }

            // Particle explosion overlay
            ParticleExplosion(
                trigger  = particleTrigger,
                centerX  = heartX,
                centerY  = heartY,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

private fun formatTime(millis: Long): String {
    val total   = (millis / 1000).coerceAtLeast(0)
    val minutes = total / 60
    val seconds = total % 60
    return String.format("%02d:%02d", minutes, seconds)
}

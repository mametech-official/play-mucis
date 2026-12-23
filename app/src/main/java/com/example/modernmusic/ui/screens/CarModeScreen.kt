package com.example.modernmusic.ui.screens

import com.example.modernmusic.tr
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.modernmusic.data.model.Song
import com.example.modernmusic.theme.TextMuted
import com.example.modernmusic.theme.TextPrimary
import com.example.modernmusic.theme.TextSecondary
import com.example.modernmusic.theme.ThemeManager
import com.example.modernmusic.theme.contentOn
import com.example.modernmusic.ui.components.KeepScreenOn

@Composable
fun CarModeScreen(
    currentSong: Song?,
    isPlaying: Boolean,
    isShuffle: Boolean,
    onPlayPauseClick: () -> Unit,
    onNextClick: () -> Unit,
    onPreviousClick: () -> Unit,
    onShuffleClick: () -> Unit,
    onExitCarMode: () -> Unit
) {
    val appTheme by ThemeManager.currentTheme.collectAsState()
    val tc = ThemeManager.getColors(appTheme)
    val playPause by rememberUpdatedState(onPlayPauseClick)
    val next by rememberUpdatedState(onNextClick)
    val previous by rememberUpdatedState(onPreviousClick)

    KeepScreenOn()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(tc.background) // opak taban: alttaki yazılar görünmez
            .background(Brush.radialGradient(listOf(tc.primary.copy(alpha = 0.12f), Color.Transparent)))
            .pointerInput(Unit) { detectTapGestures(onDoubleTap = { playPause() }) }
            .pointerInput(Unit) {
                var drag = 0f
                detectHorizontalDragGestures(
                    onDragStart = { drag = 0f },
                    onDragEnd = { if (drag < -150f) next() else if (drag > 150f) previous() }
                ) { change, amount ->
                    change.consume()
                    drag += amount
                }
            }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(tr("🚗 Araba Modu"), color = TextSecondary, fontSize = 16.sp)
                TextButton(onClick = onExitCarMode) { Text(tr("Çıkış"), color = TextMuted, fontSize = 16.sp) }
            }

            // Orta alan kalan yüksekliğe göre ölçeklenir; yazılar üst üste binmez.
            BoxWithConstraints(
                modifier = Modifier.fillMaxWidth().weight(1f),
                contentAlignment = Alignment.Center
            ) {
                val artSize = (maxHeight - 140.dp).coerceIn(0.dp, 220.dp)
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    if (artSize >= 80.dp) {
                        Box(
                            modifier = Modifier
                                .size(artSize)
                                .clip(CircleShape)
                                .background(tc.card),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("🎵", fontSize = 48.sp)
                            AsyncImage(
                                model = currentSong?.albumArtUri,
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        Spacer(Modifier.height(20.dp))
                    }
                    Text(
                        currentSong?.title ?: tr("Çalmıyor"),
                        color = TextPrimary, fontSize = 24.sp, lineHeight = 30.sp,
                        fontWeight = FontWeight.Black, textAlign = TextAlign.Center,
                        maxLines = 2, overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        currentSong?.artist ?: "",
                        color = TextSecondary, fontSize = 18.sp,
                        maxLines = 1, overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LargeButton(Icons.Default.SkipPrevious, tr("Önceki"), onPreviousClick, tc.card, TextPrimary, 80.dp)
                LargeButton(
                    if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                    if (isPlaying) tr("Duraklat") else tr("Çal"),
                    onPlayPauseClick, tc.primary, contentOn(tc.primary), 100.dp
                )
                LargeButton(Icons.Default.SkipNext, "Sonraki", onNextClick, tc.card, TextPrimary, 80.dp)
            }
            Spacer(Modifier.height(12.dp))
            LargeButton(
                Icons.Default.Shuffle,
                if (isShuffle) tr("Karışık açık") else tr("Karıştır"),
                onShuffleClick,
                if (isShuffle) tc.primary else tc.card,
                if (isShuffle) contentOn(tc.primary) else TextPrimary,
                64.dp
            )
            Spacer(Modifier.height(10.dp))
            Text(
                tr("Çift dokun: Oynat/Duraklat  •  Kaydır: Şarkı değiştir"),
                color = TextMuted, fontSize = 11.sp, textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun LargeButton(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    color: Color,
    tint: Color,
    size: Dp
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        IconButton(
            onClick = onClick,
            modifier = Modifier
                .size(size)
                .clip(CircleShape)
                .background(color)
                .border(1.dp, TextMuted.copy(alpha = 0.3f), CircleShape)
        ) {
            Icon(icon, label, tint = tint, modifier = Modifier.size(size * 0.45f))
        }
        Spacer(Modifier.height(4.dp))
        Text(label, color = TextSecondary, fontSize = 11.sp)
    }
}

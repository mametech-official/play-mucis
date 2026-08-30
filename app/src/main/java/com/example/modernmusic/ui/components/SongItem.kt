package com.example.modernmusic.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Audiotrack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.modernmusic.data.model.Song
import com.example.modernmusic.theme.*
import androidx.compose.foundation.basicMarquee

@Composable
fun SongItem(
    song: Song,
    isCurrentSong: Boolean,
    isPlaying: Boolean,
    onSongClick: () -> Unit,
    onMenuClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    modifier: Modifier = Modifier
) {
    val appTheme by ThemeManager.currentTheme.collectAsState()
    val tc = ThemeManager.getColors(appTheme)

    // Subtle shimmer on active row
    val infiniteTransition = rememberInfiniteTransition(label = "shimmer")
    val shimmerAlpha by infiniteTransition.animateFloat(
        initialValue = 0.05f, targetValue = 0.18f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ), label = "shimmerAlpha"
    )

    val bgBrush = when (tc.cardStyle) {
        CardStyle.GLASSMORPHIC -> {
            if (isCurrentSong) {
                Brush.horizontalGradient(listOf(tc.primary.copy(alpha = shimmerAlpha + 0.1f), tc.card.copy(alpha = 0.5f)))
            } else {
                Brush.horizontalGradient(listOf(tc.card.copy(alpha = 0.6f), tc.card.copy(alpha = 0.3f)))
            }
        }
        CardStyle.NEON_BORDER -> {
            if (isCurrentSong) {
                Brush.horizontalGradient(listOf(tc.card, tc.card))
            } else {
                Brush.horizontalGradient(listOf(Color.Transparent, Color.Transparent))
            }
        }
        else -> {
            if (isCurrentSong) {
                Brush.horizontalGradient(listOf(tc.primary.copy(alpha = shimmerAlpha + 0.06f), tc.card, tc.primary.copy(alpha = shimmerAlpha * 0.5f)))
            } else {
                Brush.horizontalGradient(listOf(tc.card, tc.card))
            }
        }
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(if (tc.cardStyle == CardStyle.FLAT && !isCurrentSong) SolidColor(Color.Transparent) else bgBrush)
            .border(
                width  = if (isCurrentSong || tc.cardStyle == CardStyle.NEON_BORDER) 1.5.dp else 0.dp,
                color  = when (tc.cardStyle) {
                    CardStyle.NEON_BORDER -> if (isCurrentSong) tc.primary else tc.border
                    CardStyle.GLASSMORPHIC -> if (isCurrentSong) tc.primary.copy(alpha = 0.5f) else Color.White.copy(alpha = 0.05f)
                    else -> if (isCurrentSong) tc.primary.copy(alpha = 0.4f) else Color.Transparent
                },
                shape  = RoundedCornerShape(16.dp)
            )
            .clickable { onSongClick() }
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Album art
        Box(
            modifier = Modifier
                .size(54.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(
                    Brush.linearGradient(
                        listOf(tc.border, tc.accent.copy(alpha = 0.3f))
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            if (song.albumArtUri != null) {
                AsyncImage(
                    model = song.albumArtUri, contentDescription = song.title,
                    modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop
                )
            } else {
                Icon(Icons.Default.MusicNote, null,
                    tint = if (isCurrentSong) tc.primary else TextSecondary,
                    modifier = Modifier.size(26.dp))
            }

            // Equalizer bars overlay
            if (isCurrentSong && isPlaying) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(Color.Black.copy(alpha = 0.5f))
                        .clip(RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) { EqualizerIndicator() }
            }
        }

        Spacer(Modifier.width(14.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = song.title, fontSize = 15.sp,
                color = if (isCurrentSong) tc.primary else TextPrimary,
                fontWeight = if (isCurrentSong) FontWeight.Bold else FontWeight.Medium,
                maxLines = 1, modifier = Modifier.basicMarquee()
            )
            Spacer(Modifier.height(3.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Audiotrack, // Placeholder for the small icon in subtitle
                    contentDescription = null,
                    tint = TextSecondary,
                    modifier = Modifier.size(12.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "${song.artist} | ${song.album}",
                    color = TextSecondary, fontSize = 12.sp,
                    maxLines = 1, overflow = TextOverflow.Ellipsis
                )
            }
        }

        // Quick Favorite Button
        IconButton(onClick = { onToggleFavorite() }) {
            Icon(
                imageVector = if (song.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                contentDescription = "Favorite",
                tint = if (song.isFavorite) Color.Red else TextSecondary
            )
        }

        // 3-dots menu
        IconButton(onClick = onMenuClick) {
            Icon(
                imageVector = Icons.Default.MoreVert,
                contentDescription = "Menu",
                tint = TextSecondary
            )
        }
    }
}

@Composable
fun SongGridItem(
    song: Song,
    isCurrentSong: Boolean,
    isPlaying: Boolean,
    onSongClick: () -> Unit,
    onMenuClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    modifier: Modifier = Modifier
) {
    val appTheme by ThemeManager.currentTheme.collectAsState()
    val tc = ThemeManager.getColors(appTheme)

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(tc.card.copy(alpha = 0.5f))
            .border(
                width = if (isCurrentSong) 1.5.dp else 0.dp,
                color = if (isCurrentSong) tc.primary else Color.Transparent,
                shape = RoundedCornerShape(16.dp)
            )
            .clickable { onSongClick() }
            .padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(RoundedCornerShape(12.dp))
                .background(Brush.linearGradient(listOf(tc.border, tc.accent.copy(alpha = 0.3f)))),
            contentAlignment = Alignment.Center
        ) {
            if (song.albumArtUri != null) {
                AsyncImage(
                    model = song.albumArtUri, contentDescription = song.title,
                    modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop
                )
            } else {
                Icon(Icons.Default.MusicNote, null, tint = TextSecondary, modifier = Modifier.size(36.dp))
            }
            if (isCurrentSong && isPlaying) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(Color.Black.copy(alpha = 0.5f))
                        .clip(RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) { EqualizerIndicator() }
            }
        }
        
        Spacer(Modifier.height(8.dp))
        
        Text(
            text = song.title, fontSize = 14.sp,
            color = if (isCurrentSong) tc.primary else TextPrimary,
            fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis
        )
        Text(
            text = song.artist, fontSize = 11.sp,
            color = TextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis
        )
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onToggleFavorite, modifier = Modifier.size(32.dp)) {
                Icon(
                    imageVector = if (song.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                    contentDescription = "Favorite",
                    tint = if (song.isFavorite) Color.Red else TextSecondary,
                    modifier = Modifier.size(18.dp)
                )
            }
            IconButton(onClick = onMenuClick, modifier = Modifier.size(32.dp)) {
                Icon(Icons.Default.MoreVert, "Menu", tint = TextSecondary, modifier = Modifier.size(18.dp))
            }
        }
    }
}

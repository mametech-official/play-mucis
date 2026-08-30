package com.example.modernmusic.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.modernmusic.data.model.Song
import com.example.modernmusic.theme.ThemeColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SongOptionsMenu(
    song: Song,
    tc: ThemeColors,
    onDismiss: () -> Unit,
    onAddToPlaylist: () -> Unit,
    onSleepTimer: () -> Unit,
    onPlaybackSpeed: () -> Unit,
    onEditSongInfo: () -> Unit,
    onShare: () -> Unit,
    onRemoveFromQueue: () -> Unit,
    onToggleFavorite: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = tc.background,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp, horizontal = 24.dp)
        ) {
            OptionItem(
                icon = if (song.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                label = if (song.isFavorite) "Favorilerden Çıkar" else "Favorilere Ekle",
                onClick = onToggleFavorite,
                tc = tc
            )
            OptionItem(icon = Icons.Default.PlaylistAdd, label = "Çalma listesine ekle", onClick = onAddToPlaylist, tc = tc)
            OptionItem(icon = Icons.Default.Timer, label = "Uyku zamanlayıcı", onClick = onSleepTimer, tc = tc)
            OptionItem(icon = Icons.Default.Speed, label = "Oynatma hızı", onClick = onPlaybackSpeed, tc = tc)
            OptionItem(icon = Icons.Default.Edit, label = "Şarkı bilgilerini düzenle", onClick = onEditSongInfo, tc = tc)
            OptionItem(icon = Icons.Default.Image, label = "Mevcut albüm kapağı", onClick = {}, tc = tc)
            OptionItem(icon = Icons.Default.Share, label = "Paylaş", onClick = onShare, tc = tc)
            OptionItem(icon = Icons.Default.Headphones, label = "Kulaklık", onClick = {}, tc = tc)
            OptionItem(icon = Icons.Default.RemoveCircleOutline, label = "Çalma sırasından kaldır", onClick = onRemoveFromQueue, tc = tc)
            OptionItem(icon = Icons.Default.Widgets, label = "Ana ekran aracı", onClick = {}, tc = tc)
            Spacer(modifier = Modifier.height(24.dp)) // Padding for bottom nav bar
        }
    }
}

@Composable
fun OptionItem(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    tc: ThemeColors
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 16.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = tc.primary,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(20.dp))
        Text(
            text = label,
            color = tc.primary,
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

package com.example.modernmusic.ui.components

import com.example.modernmusic.tr
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import com.example.modernmusic.theme.TextPrimary
import com.example.modernmusic.theme.TextSecondary
import com.example.modernmusic.theme.ThemeColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SongOptionsMenu(
    song: Song,
    tc: ThemeColors,
    speed: Float,
    onDismiss: () -> Unit,
    onPlayNext: () -> Unit,
    onSleepTimer: () -> Unit,
    onSpeed: (Float) -> Unit,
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
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 8.dp)
        ) {
            OptionItem(
                if (song.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                if (song.isFavorite) tr("Favorilerden çıkar") else tr("Favorilere ekle"), tc, onToggleFavorite
            )
            OptionItem(Icons.Default.QueuePlayNext, tr("Sıradaki olarak çal"), tc, onPlayNext)
            OptionItem(Icons.Default.RemoveCircleOutline, tr("Çalma sırasından kaldır"), tc, onRemoveFromQueue)
            OptionItem(Icons.Default.Timer, tr("Uyku zamanlayıcısı"), tc, onSleepTimer)
            OptionItem(Icons.Default.Share, tr("Paylaş"), tc, onShare)
            Text(tr("Oynatma hızı"), color = TextSecondary, fontSize = 13.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(0.75f, 1f, 1.25f, 1.5f, 2f).forEach { value ->
                    FilterChip(
                        selected = speed == value,
                        onClick = { onSpeed(value) },
                        label = { Text("${value}x", fontSize = 12.sp) }
                    )
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun OptionItem(icon: ImageVector, label: String, tc: ThemeColors, onClick: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth().clickable { onClick() }.padding(vertical = 14.dp)
    ) {
        Icon(icon, null, tint = tc.primary, modifier = Modifier.size(24.dp))
        Spacer(Modifier.width(20.dp))
        Text(label, color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Medium)
    }
}

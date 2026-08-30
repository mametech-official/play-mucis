package com.example.modernmusic.ui.screens

import androidx.compose.foundation.*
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
import androidx.compose.ui.graphics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.modernmusic.data.model.Song
import com.example.modernmusic.theme.*

@Composable
fun RingtoneCutterScreen(
    song: Song,
    onClose: () -> Unit,
    onSaveRingtone: (Song, Long, Long) -> Unit
) {
    val appTheme by ThemeManager.currentTheme.collectAsState()
    val tc = ThemeManager.getColors(appTheme)

    val totalDuration   = song.duration * 1000L  // ms
    var startMs         by remember { mutableLongStateOf(0L) }
    var endMs           by remember { mutableLongStateOf(minOf(30_000L, totalDuration)) }

    fun formatTime(ms: Long): String {
        val s = ms / 1000
        return "%02d:%02d".format(s / 60, s % 60)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(tc.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onClose) {
                Icon(Icons.Default.ArrowBack, null, tint = TextPrimary)
            }
            Text("✂️ Zil Sesi Yap", color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Box {}
        }

        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Song info
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(tc.card)
                    .border(1.dp, tc.border, RoundedCornerShape(16.dp))
                    .padding(16.dp)
            ) {
                Column {
                    Text(song.title, color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Text(song.artist, color = TextSecondary, fontSize = 13.sp)
                    Text("Toplam süre: ${formatTime(totalDuration)}", color = TextMuted, fontSize = 12.sp)
                }
            }

            // Waveform placeholder
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(tc.card)
                    .border(1.dp, tc.border, RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text("〰️ Dalga görünümü", color = TextMuted, fontSize = 13.sp)
            }

            // Start time slider
            Column {
                Text("▶️ Başlangıç: ${formatTime(startMs)}", color = TextSecondary, fontSize = 13.sp)
                Slider(
                    value    = startMs.toFloat(),
                    onValueChange = { v ->
                        startMs = v.toLong().coerceAtMost(endMs - 1000L)
                    },
                    valueRange = 0f..totalDuration.toFloat(),
                    colors    = SliderDefaults.colors(thumbColor = tc.secondary, activeTrackColor = tc.secondary),
                    modifier  = Modifier.fillMaxWidth()
                )
            }

            // End time slider
            Column {
                Text("⏹️ Bitiş: ${formatTime(endMs)}", color = TextSecondary, fontSize = 13.sp)
                Slider(
                    value    = endMs.toFloat(),
                    onValueChange = { v ->
                        endMs = v.toLong().coerceAtLeast(startMs + 1000L)
                    },
                    valueRange = 0f..totalDuration.toFloat(),
                    colors    = SliderDefaults.colors(thumbColor = tc.primary, activeTrackColor = tc.primary),
                    modifier  = Modifier.fillMaxWidth()
                )
            }

            // Duration info
            val cutDuration = endMs - startMs
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(tc.primary.copy(alpha = 0.12f))
                    .border(1.dp, tc.primary.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                    .padding(12.dp)
            ) {
                Text(
                    "📎 Seçilen: ${formatTime(cutDuration)} (${startMs/1000}s - ${endMs/1000}s)",
                    color = tc.primary, fontSize = 13.sp, fontWeight = FontWeight.Medium
                )
            }

            Button(
                onClick = { onSaveRingtone(song, startMs, endMs) },
                colors  = ButtonDefaults.buttonColors(containerColor = tc.primary),
                shape   = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().height(52.dp)
            ) {
                Icon(Icons.Default.Save, null, tint = Color.White, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Zil Sesi Olarak Kaydet", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    }
}

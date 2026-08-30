package com.example.modernmusic.ui.screens

import androidx.compose.foundation.*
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.modernmusic.theme.*

data class ListenStat(
    val songTitle: String,
    val artist: String,
    val playCount: Int,
    val totalMinutes: Int
)

@Composable
fun StatsScreen(viewModel: com.example.modernmusic.viewmodel.MusicViewModel, onClose: () -> Unit) {
    val appTheme by ThemeManager.currentTheme.collectAsState()
    val tc = ThemeManager.getColors(appTheme)
    
    val totalMs by viewModel.totalListeningMs.collectAsState()
    val playCounts by viewModel.playCounts.collectAsState()
    val songs by viewModel.songs.collectAsState()

    val totalMinutes = (totalMs / 60000).toInt()

    val sortedStats = playCounts.entries.sortedByDescending { it.value }.take(5).mapNotNull { entry ->
        val song = songs.find { it.id == entry.key }
        if (song != null) {
            ListenStat(song.title, song.artist, entry.value, (entry.value * 3)) // Approx 3 min per song
        } else null
    }

    // Fallback if empty
    val displayStats = if (sortedStats.isEmpty()) {
        listOf(ListenStat("Henüz şarkı dinlenmedi", "", 0, 0))
    } else sortedStats

    com.example.modernmusic.ui.components.ThemedBackground(
        tc = tc,
        modifier = Modifier
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
            IconButton(onClick = onClose) { Icon(Icons.Default.ArrowBack, null, tint = TextPrimary) }
            Text("📊 İstatistikler", color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Box {}
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Total stats card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(Brush.linearGradient(listOf(tc.primary, tc.accent)))
                    .padding(20.dp)
            ) {
                Column {
                    Text("🎵 Bu Ay", color = Color.White.copy(alpha = 0.8f), fontSize = 13.sp)
                    Spacer(Modifier.height(4.dp))
                    Text("$totalMinutes Dakika", color = Color.White, fontSize = 32.sp, fontWeight = FontWeight.Black)
                    Text("müzik dinlediniz", color = Color.White.copy(alpha = 0.8f), fontSize = 14.sp)
                }
            }

            Text("🏆 En Çok Çalınanlar", color = TextSecondary, fontSize = 14.sp, fontWeight = FontWeight.Bold)

            displayStats.forEachIndexed { i, stat ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(tc.card)
                        .border(1.dp, tc.border, RoundedCornerShape(14.dp))
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Rank badge
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                when (i) {
                                    0 -> Color(0xFFFFD700)
                                    1 -> Color(0xFFC0C0C0)
                                    2 -> Color(0xFFCD7F32)
                                    else -> tc.border
                                }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("#${i + 1}", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Black)
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(stat.songTitle, color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                        Text(stat.artist, color = TextSecondary, fontSize = 12.sp)
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text("${stat.playCount}x", color = tc.primary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        Text("${stat.totalMinutes} dk", color = TextMuted, fontSize = 11.sp)
                    }
                }

                // Play bar
                LinearProgressIndicator(
                    progress     = { if (displayStats.first().playCount > 0) stat.playCount.toFloat() / displayStats.first().playCount else 0f },
                    modifier     = Modifier.fillMaxWidth().height(3.dp).clip(RoundedCornerShape(2.dp)),
                    color        = tc.primary,
                    trackColor   = tc.border
                )
            }

            Spacer(Modifier.height(8.dp))

            // Wrapped card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(Brush.linearGradient(listOf(tc.accent, tc.secondary)))
                    .padding(20.dp)
            ) {
                Column {
                    Text("🌟 Yıllık Özet", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(4.dp))
                    Text("Dinleme geçmişinizi kaydetmeye devam edin,\naralık ayında 'Yıllık Özet' hazırlanacak!",
                        color = Color.White.copy(alpha = 0.9f), fontSize = 13.sp, lineHeight = 18.sp)
                }
            }

            Spacer(Modifier.height(8.dp))

            // License Badge
            val context = androidx.compose.ui.platform.LocalContext.current
            val androidId = android.provider.Settings.Secure.getString(context.contentResolver, android.provider.Settings.Secure.ANDROID_ID) ?: "BİLİNMİYOR"

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(tc.card)
                    .border(1.dp, tc.primary.copy(alpha = 0.5f), RoundedCornerShape(20.dp))
                    .padding(20.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Icon(Icons.Default.VerifiedUser, contentDescription = null, tint = tc.primary, modifier = Modifier.size(40.dp))
                    Column {
                        Text("Premium Lisans", color = tc.primary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Text("Cihaz ID: $androidId", color = TextMuted, fontSize = 11.sp)
                        Spacer(Modifier.height(4.dp))
                        
                        val licType = com.example.modernmusic.ui.screens.LicenseManager.licenseType(context)
                        val days = com.example.modernmusic.ui.screens.LicenseManager.daysRemaining(context)
                        val durationText = if (days == Long.MAX_VALUE) "Sınırsız / Ömür Boyu" else "$days gün kaldı"
                        
                        Text("$licType ($durationText)", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}
}

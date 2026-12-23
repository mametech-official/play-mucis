package com.example.modernmusic.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.modernmusic.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SleepTimerSheet(
    onDismiss: () -> Unit,
    onTimer: (Long) -> Unit,
    onAfterSong: () -> Unit,
    onSmartSleep: (Long) -> Unit,
    onCancelTimer: () -> Unit
) {
    val appTheme by ThemeManager.currentTheme.collectAsState()
    val tc = ThemeManager.getColors(appTheme)
    var minutes by remember { mutableIntStateOf(30) }

    @Composable
    fun Choice(label: String, action: () -> Unit) {
        Text(
            label, color = TextPrimary, fontSize = 15.sp,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(tc.card)
                .border(1.dp, tc.border, RoundedCornerShape(14.dp))
                .clickable { action(); onDismiss() }
                .padding(horizontal = 20.dp, vertical = 14.dp)
        )
        Spacer(Modifier.height(8.dp))
    }

    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = tc.surface) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("😴 Uyku Zamanlayıcısı", color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(12.dp))
            listOf(15, 30, 45, 60).forEach { m -> Choice("$m dakika") { onTimer(m * 60_000L) } }
            Choice("Şarkı bitince") { onAfterSong() }
            Text("Özel: $minutes dakika", color = TextSecondary, fontSize = 13.sp)
            Slider(value = minutes.toFloat(), onValueChange = { minutes = it.toInt() }, valueRange = 1f..120f)
            Choice("$minutes dakika sonra kapat") { onTimer(minutes * 60_000L) }
            Choice("🤖 Akıllı uyku ($minutes dk hareketsizlikte)") { onSmartSleep(minutes * 60_000L) }
            TextButton(onClick = { onCancelTimer(); onDismiss() }) {
                Text("Zamanlayıcıyı iptal et", color = TextMuted)
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

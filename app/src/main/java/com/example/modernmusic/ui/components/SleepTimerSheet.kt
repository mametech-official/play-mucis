package com.example.modernmusic.ui.components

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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.modernmusic.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SleepTimerSheet(
    onDismiss: () -> Unit,
    onSetTimer: (Long) -> Unit   // milliseconds, 0 = cancel
) {
    val appTheme by ThemeManager.currentTheme.collectAsState()
    val tc = ThemeManager.getColors(appTheme)

    var customMinutes by remember { mutableIntStateOf(30) }

    val options = listOf(
        "15 dk"   to 15L * 60 * 1000,
        "30 dk"   to 30L * 60 * 1000,
        "45 dk"   to 45L * 60 * 1000,
        "60 dk"   to 60L * 60 * 1000,
        "Şarkı bitince" to -1L
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor   = tc.surface,
        shape            = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 8.dp)
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("😴 Uyku Zamanlayıcısı", color = TextPrimary,
                fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            Text("Müzik otomatik kapanacak", color = TextSecondary, fontSize = 13.sp)

            Spacer(Modifier.height(16.dp))

            options.forEach { (label, ms) ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(tc.card)
                        .border(1.dp, tc.border, RoundedCornerShape(14.dp))
                        .clickable {
                            onSetTimer(ms)
                            onDismiss()
                        }
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("⏱️ $label", color = TextPrimary, fontSize = 15.sp, modifier = Modifier.weight(1f))
                    Icon(Icons.Default.ChevronRight, null, tint = TextMuted, modifier = Modifier.size(18.dp))
                }
                Spacer(Modifier.height(8.dp))
            }

            // Custom slider
            Spacer(Modifier.height(8.dp))
            Text("Özel: $customMinutes dakika", color = TextSecondary, fontSize = 13.sp)
            Slider(
                value = customMinutes.toFloat(),
                onValueChange = { customMinutes = it.toInt() },
                valueRange = 1f..120f,
                colors = SliderDefaults.colors(thumbColor = tc.primary, activeTrackColor = tc.primary),
                modifier = Modifier.fillMaxWidth()
            )
            Button(
                onClick = {
                    onSetTimer(customMinutes.toLong() * 60 * 1000)
                    onDismiss()
                },
                colors  = ButtonDefaults.buttonColors(containerColor = tc.primary),
                shape   = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) {
                Text("$customMinutes Dakika Sonra Kapat", color = Color.White, fontWeight = FontWeight.Bold)
            }

            Spacer(Modifier.height(16.dp))
            HorizontalDivider(color = tc.border)
            Spacer(Modifier.height(16.dp))

            // Smart Sleep Option
            var isSmartSleepEnabled by remember { mutableStateOf(false) }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(tc.card)
                    .border(1.dp, tc.primary.copy(alpha=0.5f), RoundedCornerShape(14.dp))
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("🤖 Akıllı Uyku", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Text("Hareketsizlik algılandığında ($customMinutes dk) müziği durdurur", color = TextSecondary, fontSize = 12.sp)
                }
                Switch(
                    checked = isSmartSleepEnabled,
                    onCheckedChange = { 
                        isSmartSleepEnabled = it 
                        if (it) {
                            onSetTimer(-(customMinutes.toLong() * 60 * 1000)) // Hacky way to send smart sleep flag
                            onDismiss()
                        }
                    },
                    colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = tc.primary)
                )
            }

            Spacer(Modifier.height(8.dp))

            TextButton(onClick = { onSetTimer(0L); onDismiss() }) {
                Text("İptal Et", color = TextMuted)
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}

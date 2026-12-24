package com.example.modernmusic.ui.screens

import com.example.modernmusic.tr
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.modernmusic.audio.AudioFx
import com.example.modernmusic.theme.*
import com.example.modernmusic.ui.components.ThemedBackground

@Composable
fun EqualizerScreen(onClose: () -> Unit) {
    val appTheme by ThemeManager.currentTheme.collectAsState()
    val tc = ThemeManager.getColors(appTheme)
    var enabled by remember { mutableStateOf(AudioFx.isEnabled) }
    var preset by remember { mutableIntStateOf(AudioFx.preset) }
    var levels by remember { mutableStateOf(AudioFx.bandLevels()) }
    var bass by remember { mutableIntStateOf(AudioFx.bass) }
    var surround by remember { mutableIntStateOf(AudioFx.surround) }
    val count = AudioFx.bandCount()

    ThemedBackground(tc = tc) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onClose) { Icon(Icons.Default.ArrowBack, "Geri", tint = TextPrimary) }
                Text(tr("Ekolayzır"), color = TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Switch(checked = enabled, onCheckedChange = { enabled = it; AudioFx.updateEnabled(it) })
            }

            var leveling by remember { mutableStateOf(AudioFx.leveling) }
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(tr("Ses eşitleme"), color = TextPrimary, fontSize = 15.sp, modifier = Modifier.weight(1f))
                Switch(checked = leveling, onCheckedChange = { leveling = it; AudioFx.updateLeveling(it) })
            }

            if (count == 0) {
                Text(
                    tr("Ekolayzır için önce bir şarkı başlatın. Bazı cihazlar desteklemeyebilir."),
                    color = TextSecondary, fontSize = 14.sp
                )
                return@Column
            }

            Row(
                Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AudioFx.presetNames.forEachIndexed { i, name ->
                    FilterChip(
                        selected = preset == i,
                        onClick = {
                            AudioFx.applyPreset(i)
                            preset = i
                            levels = AudioFx.bandLevels()
                        },
                        label = { Text(tr(name)) }
                    )
                }
            }
            Spacer(Modifier.height(12.dp))

            levels.forEachIndexed { i, level ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(AudioFx.bandLabel(i), color = TextSecondary, fontSize = 12.sp, modifier = Modifier.width(60.dp))
                    Slider(
                        value = level.toFloat(),
                        onValueChange = {
                            AudioFx.setBandLevel(i, it.toInt())
                            levels = AudioFx.bandLevels()
                        },
                        valueRange = AudioFx.minLevel().toFloat()..AudioFx.maxLevel().toFloat(),
                        enabled = enabled,
                        modifier = Modifier.weight(1f)
                    )
                    Text("${level / 100} dB", color = TextMuted, fontSize = 11.sp, modifier = Modifier.width(44.dp))
                }
            }

            Spacer(Modifier.height(12.dp))
            Text("Bass Boost: ${bass / 10}%", color = TextSecondary, fontSize = 13.sp)
            Slider(
                value = bass.toFloat(),
                onValueChange = { bass = it.toInt(); AudioFx.updateBass(bass) },
                valueRange = 0f..1000f,
                enabled = enabled
            )
            Text("Surround: ${surround / 10}%", color = TextSecondary, fontSize = 13.sp)
            Slider(
                value = surround.toFloat(),
                onValueChange = { surround = it.toInt(); AudioFx.updateSurround(surround) },
                valueRange = 0f..1000f,
                enabled = enabled
            )
        }
    }
}

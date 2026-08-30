package com.example.modernmusic.ui.screens

import androidx.compose.animation.core.*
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.modernmusic.audio.EqualizerManager
import com.example.modernmusic.theme.*

@Composable
fun EqualizerScreen(
    eqManager: EqualizerManager,
    onClose: () -> Unit
) {
    val appTheme by ThemeManager.currentTheme.collectAsState()
    val tc = ThemeManager.getColors(appTheme)

    var isEnabled      by remember { mutableStateOf(eqManager.isEnabled) }
    var selectedPreset by remember { mutableIntStateOf(eqManager.currentPreset) }
    var bandLevels     by remember { mutableStateOf(eqManager.bandLevels.toList()) }
    var bassBoost      by remember { mutableIntStateOf(0) }
    var virtualizer    by remember { mutableIntStateOf(0) }

    val minLevel = eqManager.getMinBandLevel()
    val maxLevel = eqManager.getMaxBandLevel()
    val range    = (maxLevel - minLevel).toFloat()

    com.example.modernmusic.ui.components.ThemedBackground(
        tc = tc,
        modifier = Modifier
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onClose) {
                Icon(Icons.Default.ArrowBack, null, tint = TextPrimary)
            }
            Text("Ekolayzır", color = TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Switch(
                checked = isEnabled,
                onCheckedChange = { en ->
                    isEnabled = en
                    eqManager.setEnabled(en)
                },
                colors = SwitchDefaults.colors(checkedThumbColor = tc.primary, checkedTrackColor = tc.primary.copy(alpha = 0.4f))
            )
        }

        // EQ Visualizer (bar chart)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
                .padding(horizontal = 20.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(tc.card)
                .border(1.dp, tc.border, RoundedCornerShape(16.dp))
        ) {
            androidx.compose.foundation.Canvas(modifier = Modifier.fillMaxSize()) {
                val bands   = bandLevels.size
                val barW    = size.width / (bands * 2f)
                val center  = size.height / 2f

                // Center line
                drawLine(tc.border, Offset(0f, center), Offset(size.width, center), 1.dp.toPx())

                bandLevels.forEachIndexed { i, level ->
                    val normalized = (level - minLevel) / range
                    val barH       = size.height * 0.45f * (2 * normalized - 1)
                    val x          = i * barW * 2f + barW * 0.2f

                    val color = when {
                        normalized > 0.65f -> tc.primary
                        normalized > 0.35f -> tc.secondary
                        else               -> tc.accent
                    }

                    if (barH > 0) {
                        drawRect(color.copy(alpha = if (isEnabled) 0.9f else 0.3f),
                            Offset(x, center - barH), Size(barW * 0.7f, barH))
                    } else {
                        drawRect(color.copy(alpha = if (isEnabled) 0.7f else 0.2f),
                            Offset(x, center), Size(barW * 0.7f, -barH))
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        // 10-band sliders
        LazyColumnBandSliders(
            bandLevels = bandLevels,
            minLevel   = minLevel,
            maxLevel   = maxLevel,
            isEnabled  = isEnabled,
            eqManager  = eqManager,
            tc         = tc,
            onLevelChange = { idx, lvl ->
                val updated = bandLevels.toMutableList()
                updated[idx] = lvl
                bandLevels = updated
            }
        )

        Spacer(Modifier.height(8.dp))

        // Glassmorphic Preset Cards
        Text("  Hazır Profiller", color = TextSecondary, fontSize = 13.sp, fontWeight = FontWeight.Medium)
        Spacer(Modifier.height(10.dp))

        // Preset metadata: name → (icon, color, frequency shape)
        val presetMeta = listOf(
            Triple(Icons.Default.Equalizer,  Color(0xFF6B48FF), listOf(0.3f, 0.5f, 0.7f, 0.6f, 0.5f)),  // Normal
            Triple(Icons.Default.ElectricBolt, Color(0xFFFF4874), listOf(0.8f, 0.7f, 0.3f, 0.5f, 0.9f)), // Rock
            Triple(Icons.Default.MusicNote,  Color(0xFFFF9D00), listOf(0.5f, 0.7f, 0.6f, 0.7f, 0.5f)),  // Pop
            Triple(Icons.Default.Piano,      Color(0xFF10B981), listOf(0.4f, 0.6f, 0.8f, 0.6f, 0.4f)),  // Caz
            Triple(Icons.Default.GraphicEq,  Color(0xFF488DFF), listOf(0.9f, 0.6f, 0.3f, 0.6f, 0.9f)),  // Klasik
            Triple(Icons.Default.GraphicEq,  Color(0xFFF953C6), listOf(0.7f, 0.8f, 0.5f, 0.4f, 0.7f)),  // Hip-Hop
            Triple(Icons.Default.GraphicEq,  Color(0xFF00FFFF), listOf(0.5f, 0.4f, 0.6f, 0.8f, 0.6f)),  // Elektronik
            Triple(Icons.Default.VolumeUp,   Color(0xFFFFC371), listOf(0.6f, 0.5f, 0.6f, 0.5f, 0.6f))   // Flat
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            eqManager.presetNames.forEachIndexed { i, name ->
                val (icon, color, curve) = presetMeta.getOrElse(i) {
                    Triple(Icons.Default.MusicNote, tc.primary, listOf(0.5f, 0.5f, 0.5f, 0.5f, 0.5f))
                }
                val isSelected = selectedPreset == i
                val glowAlpha by rememberInfiniteTransition(label = "glow").animateFloat(
                    initialValue = 0.3f, targetValue = 0.7f,
                    animationSpec = infiniteRepeatable(tween(1000), RepeatMode.Reverse),
                    label = "glowAlpha"
                )

                Box(
                    modifier = Modifier
                        .width(110.dp)
                        .height(90.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            if (isSelected)
                                Brush.verticalGradient(listOf(color.copy(alpha = 0.5f), color.copy(alpha = 0.2f)))
                            else
                                Brush.verticalGradient(listOf(tc.card.copy(alpha = 0.7f), tc.card.copy(alpha = 0.4f)))
                        )
                        .border(
                            width = if (isSelected) 1.5.dp else 0.5.dp,
                            color = if (isSelected) color.copy(alpha = if (isSelected) glowAlpha else 0.3f)
                                    else tc.border.copy(alpha = 0.5f),
                            shape = RoundedCornerShape(16.dp)
                        )
                        .clickable {
                            selectedPreset = i
                            eqManager.applyPreset(i)
                            bandLevels = eqManager.bandLevels.toList()
                        }
                        .padding(10.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(icon, null, tint = if (isSelected) color else TextSecondary, modifier = Modifier.size(14.dp))
                            Text(name, color = if (isSelected) Color.White else TextSecondary,
                                fontSize = 11.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal)
                        }
                        // Mini frequency curve preview
                        androidx.compose.foundation.Canvas(
                            modifier = Modifier.fillMaxWidth().height(30.dp)
                        ) {
                            val w = size.width
                            val h = size.height
                            val pts = curve.size
                            val path = androidx.compose.ui.graphics.Path()
                            curve.forEachIndexed { j, v ->
                                val x = j * w / (pts - 1)
                                val y = h - v * h * 0.8f
                                if (j == 0) path.moveTo(x, y) else path.lineTo(x, y)
                            }
                            drawPath(path, color = if (isSelected) color else TextSecondary.copy(alpha = 0.5f),
                                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.dp.toPx()))
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        // Bass Boost & Virtualizer
        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Icon(Icons.Default.VolumeUp, null, tint = tc.primary, modifier = Modifier.size(14.dp))
                    Text("Bass Boost: $bassBoost", color = TextSecondary, fontSize = 12.sp)
                }
                Slider(
                    value = bassBoost.toFloat(), onValueChange = { v ->
                        bassBoost = v.toInt()
                        eqManager.setBassBoost(bassBoost)
                    },
                    valueRange = 0f..1000f,
                    colors = SliderDefaults.colors(thumbColor = tc.primary, activeTrackColor = tc.primary)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Icon(Icons.Default.Headset, null, tint = tc.secondary, modifier = Modifier.size(14.dp))
                    Text("Virtualizer: $virtualizer", color = TextSecondary, fontSize = 12.sp)
                }
                Slider(
                    value = virtualizer.toFloat(), onValueChange = { v ->
                        virtualizer = v.toInt()
                        eqManager.setVirtualizer(virtualizer)
                    },
                    valueRange = 0f..1000f,
                    colors = SliderDefaults.colors(thumbColor = tc.secondary, activeTrackColor = tc.secondary)
                )
            }
        }
    }
}
}

@Composable
private fun LazyColumnBandSliders(
    bandLevels: List<Int>,
    minLevel: Int,
    maxLevel: Int,
    isEnabled: Boolean,
    eqManager: EqualizerManager,
    tc: com.example.modernmusic.theme.ThemeColors,
    onLevelChange: (Int, Int) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp)
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        bandLevels.forEachIndexed { i, level ->
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.width(28.dp)
            ) {
                Text("+${maxLevel / 100}", color = TextMuted, fontSize = 8.sp)
                Slider(
                    value    = level.toFloat(),
                    onValueChange = { v ->
                        val lvl = v.toInt()
                        eqManager.setBandLevel(i, lvl)
                        onLevelChange(i, lvl)
                    },
                    valueRange = minLevel.toFloat()..maxLevel.toFloat(),
                    enabled = isEnabled,
                    colors = SliderDefaults.colors(
                        thumbColor        = tc.primary,
                        activeTrackColor  = tc.primary,
                        inactiveTrackColor = tc.border
                    ),
                    modifier = Modifier.height(160.dp)
                )
                Text(eqManager.getBandFrequencyLabel(i), color = TextMuted, fontSize = 8.sp, textAlign = TextAlign.Center)
            }
        }
    }
}

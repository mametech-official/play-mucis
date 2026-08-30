package com.example.modernmusic.ui.components

import android.media.audiofx.Visualizer
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import com.example.modernmusic.theme.ThemeManager

@Composable
fun AudioVisualizer(
    audioSessionId: Int,
    isPlaying: Boolean,
    modifier: Modifier = Modifier
) {
    var waveformBytes by remember { mutableStateOf(ByteArray(0)) }
    val appTheme by ThemeManager.currentTheme.collectAsState()
    val tc = ThemeManager.getColors(appTheme)
    val context = LocalContext.current

    DisposableEffect(audioSessionId, isPlaying) {
        var visualizer: Visualizer? = null
        try {
            if (audioSessionId != 0 && isPlaying) {
                // Requires RECORD_AUDIO permission
                visualizer = Visualizer(audioSessionId).apply {
                    captureSize = Visualizer.getCaptureSizeRange()[1]
                    setDataCaptureListener(object : Visualizer.OnDataCaptureListener {
                        override fun onWaveFormDataCapture(v: Visualizer, waveform: ByteArray, samplingRate: Int) {
                            waveformBytes = waveform.clone()
                        }
                        override fun onFftDataCapture(v: Visualizer, fft: ByteArray, samplingRate: Int) {}
                    }, Visualizer.getMaxCaptureRate() / 2, true, false)
                    enabled = true
                }
            }
        } catch (e: Exception) {
            // Permission denied or session invalid
        }

        onDispose {
            visualizer?.enabled = false
            visualizer?.release()
        }
    }

    Canvas(modifier = modifier) {
        if (waveformBytes.isEmpty()) {
            // Draw a flat line
            drawLine(
                color = tc.primary.copy(alpha = 0.5f),
                start = Offset(0f, size.height / 2f),
                end   = Offset(size.width, size.height / 2f),
                strokeWidth = 4f
            )
            return@Canvas
        }

        val step = size.width / waveformBytes.size
        val centerY = size.height / 2f

        for (i in 0 until waveformBytes.size - 1) {
            val startX = i * step
            val startY = centerY + ((waveformBytes[i] + 128).toByte() * (size.height / 256f))
            
            val endX = (i + 1) * step
            val endY = centerY + ((waveformBytes[i + 1] + 128).toByte() * (size.height / 256f))

            drawLine(
                color = tc.primary,
                start = Offset(startX, startY),
                end   = Offset(endX, endY),
                strokeWidth = 6f,
                cap = StrokeCap.Round
            )
        }
    }
}

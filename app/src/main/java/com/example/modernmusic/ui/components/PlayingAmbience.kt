package com.example.modernmusic.ui.components

import com.example.modernmusic.tr
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val names = listOf("Işık parçacıkları", "Kar yağışı", "Kuzey ışıkları", "Neon dalgalar", "Yıldızlı gece", "Ses halkaları", "Samanyolu", "Bas patlaması", "Kapalı")
private var selected by mutableIntStateOf(0)

private fun prefs(context: Context) = context.getSharedPreferences("ambience", Context.MODE_PRIVATE)

/** Her dokunuşta sıradaki ambiyansa geçer ve seçimi saklar. */
@Composable
fun AmbiencePickerButton() {
    val context = LocalContext.current
    LaunchedEffect(Unit) { selected = prefs(context).getInt("style", 0).coerceIn(0, names.lastIndex) }
    IconButton(onClick = {
        selected = (selected + 1) % names.size
        prefs(context).edit().putInt("style", selected).apply()
        Toast.makeText(context, tr(names[selected]), Toast.LENGTH_SHORT).show()
    }) {
        Icon(Icons.Default.AutoAwesome, tr("Ambiyans değiştir"), tint = Color.White)
    }
}

@Composable
fun PlayingAmbience(isPlaying: Boolean, color: Color) {
    var time by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(isPlaying) {
        var last = 0L
        while (isPlaying) {
            withFrameMillis { now ->
                if (last != 0L) time += (now - last) / 1000f
                last = now
            }
        }
    }

    Canvas(Modifier.fillMaxSize().pointerInput(Unit) {
        detectTapGestures(onPress = {
            seekHold = true
            try { tryAwaitRelease() } finally { seekHold = false }
        })
    }) {
        val w = size.width
        val h = size.height
        val t = time
        val center = Offset(w / 2f, h * 0.34f)
        fun seed(i: Int) = (i * 0.618034f) % 1f
        fun glow(c: Color, at: Offset, r: Float) =
            drawCircle(Brush.radialGradient(listOf(c, Color.Transparent), at, r), r, at)

        when (selected) {
            0 -> {
                glow(color.copy(alpha = 0.35f), center, w * (0.7f + 0.06f * sin(t * 1.6f)))
                for (i in 0 until 40) {
                    val rise = (i * 0.37f + t * (0.02f + 0.03f * seed(i))) % 1f
                    val at = Offset(seed(i) * w + sin(t * 0.6f + i) * 24f, h * (1f - rise))
                    val a = 0.55f * sin(rise * PI.toFloat()).coerceAtLeast(0f)
                    drawCircle(Color.White.copy(alpha = a), 2f + 4f * seed(i), at)
                }
            }
            1 -> for (i in 0 until 70) {
                val fall = (i * 0.29f + t * (0.04f + 0.05f * seed(i))) % 1f
                val at = Offset(seed(i) * w + sin(t + i) * 30f, h * fall)
                drawCircle(Color.White.copy(alpha = 0.3f + 0.4f * seed(i)), 2f + 5f * seed(i), at)
            }
            2 -> listOf(Color(0xFF00E5A8), Color(0xFF3D8BFF), Color(0xFFB04DFF)).forEachIndexed { i, c ->
                val at = Offset(w * (0.5f + 0.4f * sin(t * 0.25f + i * 2.1f)), h * (0.18f + 0.14f * i + 0.05f * sin(t * 0.4f + i)))
                glow(c.copy(alpha = 0.35f), at, w * 0.85f)
            }
            3 -> listOf(Color(0xFFFF2D95), Color(0xFF00E5FF), color).forEachIndexed { i, c ->
                var previous = Offset(0f, h * 0.82f)
                for (step in 0..60) {
                    val x = w * step / 60f
                    val y = h * (0.82f + 0.035f * i) + sin(step * 0.22f + t * (1.5f + i * 0.5f) + i) * h * 0.025f
                    val point = Offset(x, y)
                    if (step > 0) drawLine(c.copy(alpha = 0.6f), previous, point, strokeWidth = 5f)
                    previous = point
                }
            }
            4 -> {
                for (i in 0 until 90) {
                    val a = 0.15f + 0.7f * (0.5f + 0.5f * sin(t * (0.8f + seed(i)) + i))
                    drawCircle(Color.White.copy(alpha = a), 1.5f + 2.5f * seed(i), Offset(seed(i) * w, ((i * 0.3819f) % 1f) * h))
                }
                val shot = (t % 6f) / 1.2f
                if (shot < 1f) {
                    val head = Offset(w * (0.1f + 0.8f * shot), h * (0.08f + 0.2f * shot))
                    drawLine(Color.White.copy(alpha = 1f - shot), head - Offset(w * 0.12f, h * 0.03f), head, strokeWidth = 4f)
                }
            }
            5 -> for (i in 0 until 5) {
                val grow = (t * 0.25f + i / 5f) % 1f
                drawCircle(color.copy(alpha = 0.55f * (1f - grow)), w * (0.35f + 0.55f * grow), center, style = Stroke(width = 4f))
            }
            6 -> {
                glow(Color(0xFF6A3DFF).copy(alpha = 0.35f), center, w * 0.9f)
                glow(Color(0xFFFFD9A0).copy(alpha = 0.55f), center, w * 0.28f)
                // Yavaşça dönen iki sarmal kol
                for (i in 0 until 320) {
                    val far = (i / 2) / 160f
                    val angle = far * 9f + (i % 2) * PI.toFloat() + t * 0.12f + (seed(i) - 0.5f) * 0.7f
                    val r = far * w * 0.85f + seed(i * 7) * 30f
                    val at = center + Offset(cos(angle) * r, sin(angle) * r * 0.62f)
                    val c = if (i % 5 == 0) Color(0xFF9FD8FF) else Color.White
                    drawCircle(c.copy(alpha = 0.85f - 0.55f * far), 1.5f + 3f * seed(i * 3), at)
                }
                for (i in 0 until 80) {
                    val a = 0.2f + 0.4f * (0.5f + 0.5f * sin(t + i))
                    drawCircle(Color.White.copy(alpha = a), 1.5f, Offset(seed(i) * w, ((i * 0.3819f) % 1f) * h))
                }
            }
            7 -> {
                // Saniyede iki vuruş: sert yükselir, yumuşak söner
                val beat = (1f - (t * 2f) % 1f).let { it * it }
                glow(Color(0xFFFF1E56).copy(alpha = 0.2f + 0.4f * beat), center, w * (0.6f + 0.3f * beat))
                for (i in 0 until 3) {
                    val grow = ((t * 2f + i) % 3f) / 3f
                    drawCircle(Color(0xFFFF7A18).copy(alpha = 0.7f * (1f - grow)), w * (0.3f + 0.7f * grow), center, style = Stroke(width = 14f * (1f - grow) + 2f))
                }
                val bar = w / 24f
                for (i in 0 until 24) {
                    val height = h * (0.03f + 0.14f * beat * (0.35f + 0.65f * seed(i + 3)) + 0.02f * sin(t * 9f + i))
                    drawLine(Color(0xFFFF3D6E).copy(alpha = 0.55f), Offset(bar * (i + 0.5f), h), Offset(bar * (i + 0.5f), h - height), strokeWidth = bar * 0.6f)
                }
            }
        }
    }
}

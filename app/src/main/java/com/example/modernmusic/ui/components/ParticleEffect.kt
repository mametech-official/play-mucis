package com.example.modernmusic.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import com.example.modernmusic.theme.CyberViolet
import com.example.modernmusic.theme.NeonOrange
import com.example.modernmusic.theme.CyberCyan
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private data class Particle(
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    var alpha: Float,
    var radius: Float,
    val color: Color
)

@Composable
fun ParticleExplosion(
    trigger: Int,           // increment to trigger a new explosion
    centerX: Float,
    centerY: Float,
    modifier: Modifier = Modifier
) {
    val particles = remember { mutableStateListOf<Particle>() }
    val particleColors = listOf(NeonOrange, CyberViolet, CyberCyan, Color.White, Color(0xFFFFD700))

    LaunchedEffect(trigger) {
        if (trigger == 0) return@LaunchedEffect
        // spawn 30 particles
        repeat(30) {
            val angle  = Random.nextFloat() * 360f
            val speed  = Random.nextFloat() * 14f + 5f
            val rads   = Math.toRadians(angle.toDouble())
            particles.add(
                Particle(
                    x      = centerX,
                    y      = centerY,
                    vx     = (cos(rads) * speed).toFloat(),
                    vy     = (sin(rads) * speed).toFloat(),
                    alpha  = 1f,
                    radius = Random.nextFloat() * 7f + 3f,
                    color  = particleColors.random()
                )
            )
        }
        // animate ~40 frames
        repeat(40) {
            delay(16L)
            val iter = particles.iterator()
            while (iter.hasNext()) {
                val p = iter.next()
                p.x     += p.vx
                p.y     += p.vy
                p.vy    += 0.5f   // gravity
                p.alpha -= 0.025f
                if (p.alpha <= 0f) iter.remove()
            }
        }
        particles.clear()
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        particles.forEach { p ->
            drawCircle(
                color  = p.color.copy(alpha = p.alpha.coerceIn(0f, 1f)),
                radius = p.radius,
                center = Offset(p.x, p.y)
            )
        }
    }
}

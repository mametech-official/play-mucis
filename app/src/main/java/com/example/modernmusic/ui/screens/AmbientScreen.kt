package com.example.modernmusic.ui.screens

import com.example.modernmusic.Lang
import com.example.modernmusic.tr
import android.app.Activity
import android.graphics.drawable.BitmapDrawable
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.palette.graphics.Palette
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.modernmusic.data.model.Song
import com.example.modernmusic.ui.components.KeepScreenOn
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private data class Star(val x: Float, val y: Float, val radius: Float, val speed: Float)

@Composable
fun AmbientScreen(
    currentSong: Song?,
    isPlaying: Boolean,
    currentPosition: Long,
    duration: Long,
    onPlayPauseClick: () -> Unit,
    onNextClick: () -> Unit,
    onPreviousClick: () -> Unit,
    onExitAmbient: () -> Unit
) {
    val context = LocalContext.current
    val view = LocalView.current
    val next by rememberUpdatedState(onNextClick)
    val previous by rememberUpdatedState(onPreviousClick)
    val playPause by rememberUpdatedState(onPlayPauseClick)

    KeepScreenOn()

    // Tam ekran: sistem çubukları gizlenir, çıkışta geri gelir.
    DisposableEffect(view) {
        val window = (view.context as? Activity)?.window
        val insets = window?.let { WindowCompat.getInsetsController(it, view) }
        insets?.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        insets?.hide(WindowInsetsCompat.Type.systemBars())
        onDispose { insets?.show(WindowInsetsCompat.Type.systemBars()) }
    }

    var time by remember { mutableStateOf("") }
    var date by remember { mutableStateOf("") }
    var burnShift by remember { mutableStateOf(0) }
    LaunchedEffect(Unit) {
        val turkish = Locale(Lang.code)
        var tick = 0
        while (true) {
            val now = Date()
            time = SimpleDateFormat("HH:mm", turkish).format(now)
            date = SimpleDateFormat("d MMMM EEEE", turkish).format(now)
            if (tick % 60 == 59) burnShift = Random.nextInt(-10, 11) // ekran yanmasını önler
            tick++
            delay(1000)
        }
    }

    // Kontroller dokununca görünür, 5 saniye sonra gizlenir.
    var controlsVisible by remember { mutableStateOf(true) }
    var interaction by remember { mutableStateOf(0) }
    LaunchedEffect(interaction, controlsVisible) {
        if (controlsVisible) {
            delay(5000)
            controlsVisible = false
        }
    }

    // Kapaktan renk al
    var accent by remember { mutableStateOf(Color(0xFF6B48FF)) }
    val color by animateColorAsState(accent, tween(1500), label = "accent")
    LaunchedEffect(currentSong?.id) { accent = Color(0xFF6B48FF) }

    // Animasyon zamanı yalnızca müzik çalarken ilerler
    var seconds by remember { mutableStateOf(0f) }
    var drift by remember { mutableStateOf(0f) }
    val energy by animateFloatAsState(if (isPlaying) 1f else 0f, tween(900), label = "energy")
    val playing by rememberUpdatedState(isPlaying)
    LaunchedEffect(Unit) {
        var last = 0L
        while (true) {
            withFrameNanos { now ->
                if (last != 0L) {
                    val delta = (now - last) / 1_000_000_000f
                    drift += delta
                    if (playing) seconds += delta
                }
                last = now
            }
        }
    }

    val stars = remember {
        List(45) {
            Star(Random.nextFloat(), Random.nextFloat(), Random.nextFloat() * 3f + 1f, Random.nextFloat() * 0.025f + 0.008f)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .pointerInput(Unit) {
                detectTapGestures(
                    onTap = { controlsVisible = !controlsVisible; interaction++ },
                    onDoubleTap = { playPause() }
                )
            }
            .pointerInput(Unit) {
                var drag = 0f
                detectHorizontalDragGestures(
                    onDragStart = { drag = 0f },
                    onDragEnd = { if (drag < -150f) next() else if (drag > 150f) previous() }
                ) { change, amount ->
                    change.consume()
                    drag += amount
                }
            }
    ) {
        // Arka plan: yavaş dolaşan renk ışıkları ve yükselen yıldızlar
        Canvas(Modifier.fillMaxSize()) {
            val pulse = 1f + 0.08f * sin(seconds * 2.2f) * energy
            val glows = listOf(
                Offset(size.width * (0.3f + 0.2f * sin(drift * 0.13f)), size.height * (0.25f + 0.1f * cos(drift * 0.17f))),
                Offset(size.width * (0.75f + 0.2f * cos(drift * 0.11f)), size.height * (0.72f + 0.1f * sin(drift * 0.19f)))
            )
            glows.forEach { center ->
                val radius = size.maxDimension * 0.45f * pulse
                drawCircle(
                    brush = Brush.radialGradient(listOf(color.copy(alpha = 0.28f), Color.Transparent), center, radius),
                    radius = radius,
                    center = center
                )
            }
            stars.forEach { star ->
                val y = ((star.y - drift * star.speed) % 1f + 1f) % 1f
                val twinkle = 0.25f + 0.25f * sin(drift * 2f + star.x * 20f)
                drawCircle(Color.White.copy(alpha = twinkle.coerceIn(0f, 1f)), star.radius, Offset(star.x * size.width, y * size.height))
            }
        }

        BoxWithConstraints(Modifier.fillMaxSize().offset(burnShift.dp, burnShift.dp)) {
            val landscape = maxWidth > maxHeight
            val discSize = if (landscape) minOf(maxHeight * 0.75f, maxWidth * 0.4f)
            else minOf(maxWidth * 0.82f, maxHeight * 0.42f)

            val disc: @Composable () -> Unit = {
                Box(Modifier.size(discSize), contentAlignment = Alignment.Center) {
                    // Dairesel ses dalgası (görsel efekt)
                    Canvas(Modifier.fillMaxSize()) {
                        val bars = 72
                        val inner = size.minDimension * 0.37f
                        for (i in 0 until bars) {
                            val angle = 2.0 * PI * i / bars
                            val wave = abs(sin(seconds * 3.1f + i * 0.55f) * cos(seconds * 1.7f + i * 0.21f))
                            val length = size.minDimension * (0.012f + 0.1f * wave * energy)
                            val dx = cos(angle).toFloat()
                            val dy = sin(angle).toFloat()
                            drawLine(
                                color = color.copy(alpha = 0.85f),
                                start = Offset(center.x + dx * inner, center.y + dy * inner),
                                end = Offset(center.x + dx * (inner + length), center.y + dy * (inner + length)),
                                strokeWidth = size.minDimension * 0.012f,
                                cap = StrokeCap.Round
                            )
                        }
                        drawCircle(color.copy(alpha = 0.35f), inner - 6f, style = Stroke(3f))
                    }
                    // Dönen albüm kapağı
                    Box(
                        modifier = Modifier
                            .fillMaxSize(0.68f)
                            .graphicsLayer { rotationZ = (seconds * 12f) % 360f }
                            .clip(CircleShape)
                            .background(Color(0xFF17171F)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.MusicNote, null, tint = color, modifier = Modifier.size(64.dp))
                        Crossfade(currentSong?.albumArtUri, animationSpec = tween(900), label = "art") { art ->
                            AsyncImage(
                                model = ImageRequest.Builder(context).data(art).allowHardware(false).build(),
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                                onSuccess = { state ->
                                    val bitmap = (state.result.drawable as? BitmapDrawable)?.bitmap
                                    if (bitmap != null) {
                                        Palette.from(bitmap).generate { palette ->
                                            val rgb = palette?.vibrantSwatch?.rgb ?: palette?.lightVibrantSwatch?.rgb
                                            if (rgb != null) accent = Color(rgb)
                                        }
                                    }
                                }
                            )
                        }
                        Box(Modifier.size(18.dp).clip(CircleShape).background(Color.Black))
                    }
                }
            }

            val info: @Composable () -> Unit = {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(horizontal = 24.dp)
                ) {
                    Text(time, color = Color.White, fontSize = if (landscape) 56.sp else 76.sp, fontWeight = FontWeight.Thin)
                    Text(date, color = Color.White.copy(alpha = 0.6f), fontSize = 15.sp)
                    Spacer(Modifier.height(20.dp))
                    Crossfade(currentSong, animationSpec = tween(700), label = "song") { song ->
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                            Text(
                                song?.title ?: tr("Müzik seçilmedi"),
                                color = Color.White, fontSize = 20.sp, lineHeight = 26.sp,
                                fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center,
                                maxLines = 2, overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                song?.artist ?: "", color = color, fontSize = 15.sp,
                                maxLines = 1, overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    val progress = if (duration > 0) (currentPosition.toFloat() / duration).coerceIn(0f, 1f) else 0f
                    Canvas(Modifier.fillMaxWidth(0.8f).height(4.dp)) {
                        val round = CornerRadius(size.height / 2f)
                        drawRoundRect(Color.White.copy(alpha = 0.15f), cornerRadius = round)
                        drawRoundRect(color, size = Size(size.width * progress, size.height), cornerRadius = round)
                    }
                }
            }

            if (landscape) {
                Row(Modifier.fillMaxSize().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.weight(1f), contentAlignment = Alignment.Center) { disc() }
                    Box(Modifier.weight(1f), contentAlignment = Alignment.Center) { info() }
                }
            } else {
                Column(
                    Modifier.fillMaxSize().padding(bottom = 90.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    disc()
                    Spacer(Modifier.height(20.dp))
                    info()
                }
            }
        }

        AnimatedVisibility(
            visible = controlsVisible,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 24.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onExitAmbient) {
                    Icon(Icons.Default.Close, tr("Çıkış"), tint = Color.White.copy(alpha = 0.6f))
                }
                IconButton(onClick = { interaction++; onPreviousClick() }) {
                    Icon(Icons.Default.SkipPrevious, tr("Önceki"), tint = Color.White, modifier = Modifier.size(32.dp))
                }
                IconButton(
                    onClick = { interaction++; onPlayPauseClick() },
                    modifier = Modifier.size(64.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.15f))
                ) {
                    Icon(
                        if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                        tr("Oynat veya duraklat"), tint = Color.White, modifier = Modifier.size(34.dp)
                    )
                }
                IconButton(onClick = { interaction++; onNextClick() }) {
                    Icon(Icons.Default.SkipNext, "Sonraki", tint = Color.White, modifier = Modifier.size(32.dp))
                }
                Spacer(Modifier.size(48.dp))
            }
        }
    }
}

package com.example.modernmusic.ui.components

import android.content.Context
import android.content.SharedPreferences
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.media.AudioDeviceInfo
import android.media.AudioManager
import android.os.Build
import android.os.SystemClock
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import com.example.modernmusic.playback.SleepController
import com.example.modernmusic.viewmodel.MusicViewModel
import kotlin.math.abs
import kotlin.math.sqrt
import kotlinx.coroutines.delay

var showMotionSettings by mutableStateOf(false)

private val options = listOf(
    "flip" to "Ters çevir, sustur",
    "pocket" to "Cepte ekran kilidi",
    "wave" to "El salla, geç (telefon masadayken)",
    "tilt" to "Düğmeye basıp yatır, sar",
    "tap" to "Arkaya iki kez vur, favorile",
    "ear" to "Kulağa götür, gizli dinle",
    "walk" to "Yürüyünce sesi yükselt"
)

private class MotionListener(
    private val context: Context,
    private val prefs: SharedPreferences,
    private val viewModel: MusicViewModel,
    private val onLock: (Boolean) -> Unit
) : SensorEventListener {
    private val audio = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    private val gravity = floatArrayOf(0f, 0f, 9.8f)
    var tiltX = 0f
        private set
    private var faceDownSince = 0L
    private var pausedByFlip = false
    private var near = false
    private var nearSince = 0L
    private var coveredFlat = false
    private var lastTap = 0L
    private var motion = 0f
    private var movingSince = 0L
    private var stillSince = 0L
    private var raised = 0
    private var earOn = false

    private fun on(key: String) = prefs.getBoolean(key, false)

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}

    override fun onSensorChanged(event: SensorEvent) {
        val now = SystemClock.elapsedRealtime()
        if (event.sensor.type == Sensor.TYPE_PROXIMITY) {
            proximity(event.values[0] < minOf(event.sensor.maximumRange, 5f), now)
            return
        }
        val (x, y, z) = event.values
        val dx = x - gravity[0]
        val dy = y - gravity[1]
        val dz = z - gravity[2]
        for (i in 0..2) gravity[i] = 0.9f * gravity[i] + 0.1f * event.values[i]
        tiltX = gravity[0]

        if (on("flip")) {
            if (gravity[2] < -8.5f) {
                if (faceDownSince == 0L) faceDownSince = now
                if (now - faceDownSince > 600 && viewModel.isPlaying.value) {
                    viewModel.pauseMusic()
                    pausedByFlip = true
                }
            } else {
                faceDownSince = 0L
                if (pausedByFlip && gravity[2] > 3f) {
                    pausedByFlip = false
                    if (!viewModel.isPlaying.value) viewModel.togglePlayPause()
                }
            }
        }

        if (on("tap") && abs(dz) > 3.5f && abs(dx) < 1.5f && abs(dy) < 1.5f) {
            val gap = now - lastTap
            if (gap in 120..500) {
                viewModel.currentSong.value?.let { viewModel.toggleFavorite(it) }
                lastTap = 0L
            } else if (gap > 500) lastTap = now
        }

        motion = 0.98f * motion + 0.02f * sqrt(dx * dx + dy * dy + dz * dz)
        if (motion > 1.3f) {
            stillSince = 0L
            if (movingSince == 0L) movingSince = now
            if (on("walk") && raised == 0 && now - movingSince > 4000 && viewModel.isPlaying.value) {
                val before = audio.getStreamVolume(AudioManager.STREAM_MUSIC)
                val target = minOf(before + 2, audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC))
                audio.setStreamVolume(AudioManager.STREAM_MUSIC, target, 0)
                raised = target - before
            }
        } else if (motion < 0.6f) {
            movingSince = 0L
            if (stillSince == 0L) stillSince = now
            if (now - stillSince > 4000) lowerVolume()
        }
    }

    private fun proximity(isNear: Boolean, now: Long) {
        if (isNear == near) return
        near = isNear
        if (isNear) {
            nearSince = now
            coveredFlat = gravity[2] > 8f
            if (coveredFlat) return
            if (on("ear") && gravity[1] > 6f && viewModel.isPlaying.value && !headphones()) earpiece(true)
            else if (on("pocket")) onLock(true)
        } else {
            if (coveredFlat && on("wave") && now - nearSince < 700) viewModel.skipToNext()
            onLock(false)
            earpiece(false)
        }
    }

    private fun headphones() = audio.getDevices(AudioManager.GET_DEVICES_OUTPUTS).any {
        it.type == AudioDeviceInfo.TYPE_WIRED_HEADSET || it.type == AudioDeviceInfo.TYPE_WIRED_HEADPHONES ||
            it.type == AudioDeviceInfo.TYPE_BLUETOOTH_A2DP || it.type == AudioDeviceInfo.TYPE_USB_HEADSET
    }

    @Suppress("DEPRECATION")
    private fun earpiece(enable: Boolean) {
        if (enable == earOn) return
        val player = SleepController.player ?: return
        earOn = enable
        val attributes = AudioAttributes.Builder()
            .setContentType(if (enable) C.AUDIO_CONTENT_TYPE_SPEECH else C.AUDIO_CONTENT_TYPE_MUSIC)
            .setUsage(if (enable) C.USAGE_VOICE_COMMUNICATION else C.USAGE_MEDIA)
            .build()
        player.setAudioAttributes(attributes, !enable)
        audio.mode = if (enable) AudioManager.MODE_IN_COMMUNICATION else AudioManager.MODE_NORMAL
        if (Build.VERSION.SDK_INT >= 31) {
            if (enable) {
                audio.availableCommunicationDevices
                    .firstOrNull { it.type == AudioDeviceInfo.TYPE_BUILTIN_EARPIECE }
                    ?.let { audio.setCommunicationDevice(it) }
            } else audio.clearCommunicationDevice()
        } else audio.isSpeakerphoneOn = false
    }

    private fun lowerVolume() {
        if (raised == 0) return
        val current = audio.getStreamVolume(AudioManager.STREAM_MUSIC)
        audio.setStreamVolume(AudioManager.STREAM_MUSIC, maxOf(current - raised, 0), 0)
        raised = 0
    }

    fun reset() {
        near = false
        onLock(false)
        earpiece(false)
        lowerVolume()
    }
}

/** Hareket kontrolleri yalnızca uygulama ekrandayken çalışır. */
@Composable
fun MotionControls(viewModel: MusicViewModel) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("motion", Context.MODE_PRIVATE) }
    val enabled = remember { mutableStateMapOf<String, Boolean>().apply { options.forEach { put(it.first, prefs.getBoolean(it.first, false)) } } }
    var locked by remember { mutableStateOf(false) }
    val listener = remember { MotionListener(context, prefs, viewModel) { locked = it } }
    val any = enabled.values.any { it }

    DisposableEffect(any) {
        val sensors = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val lifecycle = (context as ComponentActivity).lifecycle
        fun stop() {
            sensors.unregisterListener(listener)
            listener.reset()
        }
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME && any) {
                listOf(Sensor.TYPE_ACCELEROMETER, Sensor.TYPE_PROXIMITY).forEach { type ->
                    sensors.getDefaultSensor(type)?.let { sensors.registerListener(listener, it, SensorManager.SENSOR_DELAY_GAME) }
                }
            } else if (event == Lifecycle.Event.ON_PAUSE) stop()
        }
        lifecycle.addObserver(observer)
        onDispose {
            lifecycle.removeObserver(observer)
            stop()
        }
    }

    Box(Modifier.fillMaxSize()) {
        if (enabled["tilt"] == true) {
            var holding by remember { mutableStateOf(false) }
            LaunchedEffect(holding) {
                while (holding) {
                    val step = if (listener.tiltX < -3f) 2000L else if (listener.tiltX > 3f) -2000L else 0L
                    if (step != 0L) viewModel.seekTo((viewModel.currentPosition.value + step).coerceIn(0L, viewModel.duration.value))
                    delay(300)
                }
            }
            Box(
                Modifier
                    .align(Alignment.CenterStart)
                    .background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(topEnd = 24.dp, bottomEnd = 24.dp))
                    .pointerInput(Unit) {
                        detectTapGestures(onPress = {
                            holding = true
                            tryAwaitRelease()
                            holding = false
                        })
                    }
                    .padding(horizontal = 12.dp, vertical = 20.dp)
            ) { Text("⇆", color = Color.White) }
        }
        if (locked) {
            Box(Modifier.fillMaxSize().background(Color.Black).blockTouches())
        }
    }

    if (showMotionSettings) {
        AlertDialog(
            onDismissRequest = { showMotionSettings = false },
            confirmButton = { TextButton(onClick = { showMotionSettings = false }) { Text("Tamam") } },
            title = { Text("Hareket kontrolleri") },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    options.forEach { (key, label) ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(label, Modifier.weight(1f))
                            Switch(checked = enabled[key] == true, onCheckedChange = {
                                enabled[key] = it
                                prefs.edit().putBoolean(key, it).apply()
                                listener.reset()
                            })
                        }
                    }
                }
            }
        )
    }
}

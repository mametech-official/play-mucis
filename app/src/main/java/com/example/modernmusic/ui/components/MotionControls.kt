package com.example.modernmusic.ui.components

import com.example.modernmusic.tr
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
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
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

/** Dinleme ekranında boş yere basılı tutuluyor mu. */
var seekHold by mutableStateOf(false)

private val options = listOf(
    "flip" to "Ters çevir, sustur",
    "pocket" to "Cepte ekran kilidi",
    "wave" to "El salla, geç (telefon masadayken)",
    "tilt" to "Boş yere basılı tut, yatır, sar",
    "tap" to "Arkaya üç kez vur, favorile",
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
    private var taps = 0
    private var previousZ = 9.8f
    private var lux = 0f
    private var darkSince = 0L
    private var lastWave = 0L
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
        if (event.sensor.type == Sensor.TYPE_LIGHT) {
            light(event.values[0], now)
            return
        }
        val (x, y, z) = event.values
        val dx = x - gravity[0]
        val dy = y - gravity[1]
        val dz = z - gravity[2]
        for (i in 0..2) gravity[i] = 0.95f * gravity[i] + 0.05f * event.values[i]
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

        // Yürürken veya sallanırken vuruş sayılmaz.
        val jerk = abs(z - previousZ)
        previousZ = z
        if (on("tap") && motion < 1f && jerk > 1.3f && abs(dx) < 3f && abs(dy) < 3f) {
            val gap = now - lastTap
            if (gap > 120) {
                taps = if (gap < 600) taps + 1 else 1
                lastTap = now
                if (taps == 3) {
                    taps = 0
                    viewModel.currentSong.value?.let {
                        val fresh = viewModel.songs.value.firstOrNull { song -> song.id == it.id } ?: it
                        if (!fresh.isFavorite) viewModel.toggleFavorite(fresh)
                        else Toast.makeText(context, tr("Zaten favorilerde"), Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }

        motion = 0.99f * motion + 0.01f * sqrt(dx * dx + dy * dy + dz * dz)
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
            if (coveredFlat && now - nearSince < 900) wave(now)
            onLock(false)
            earpiece(false)
        }
    }

    private fun wave(now: Long) {
        if (!on("wave") || now - lastWave < 1500) return
        lastWave = now
        viewModel.skipToNext()
    }

    /** Yakınlık sensörü tepki vermeyen telefonlar için: elin gölgesi. */
    private fun light(value: Float, now: Long) {
        if (lux > 10f && value < lux * 0.4f) {
            if (darkSince == 0L) darkSince = now
            if (now - darkSince > 1500) lux = value
            return
        }
        if (darkSince != 0L && now - darkSince < 900 && gravity[2] > 8f) wave(now)
        darkSince = 0L
        lux = if (lux == 0f) value else 0.7f * lux + 0.3f * value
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
fun MotionControls(viewModel: MusicViewModel, shakeEnabled: Boolean, onShakeChange: (Boolean) -> Unit) {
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
                listOf(Sensor.TYPE_ACCELEROMETER, Sensor.TYPE_PROXIMITY, Sensor.TYPE_LIGHT).forEach { type ->
                    sensors.getDefaultSensor(type)?.let { sensors.registerListener(listener, it, 10_000) }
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
            LaunchedEffect(seekHold) {
                if (seekHold) delay(500)
                while (seekHold) {
                    val step = if (listener.tiltX < -3f) 2000L else if (listener.tiltX > 3f) -2000L else 0L
                    if (step != 0L) viewModel.seekTo((viewModel.currentPosition.value + step).coerceIn(0L, viewModel.duration.value))
                    delay(300)
                }
            }
        }
        if (locked) {
            Box(Modifier.fillMaxSize().background(Color.Black).blockTouches())
        }
    }

    if (showMotionSettings) {
        AlertDialog(
            onDismissRequest = { showMotionSettings = false },
            confirmButton = { TextButton(onClick = { showMotionSettings = false }) { Text(tr("Tamam")) } },
            title = { Text(tr("Hareket kontrolleri")) },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(tr("Sallayarak şarkı geç"), Modifier.weight(1f))
                        Switch(checked = shakeEnabled, onCheckedChange = onShakeChange)
                    }
                    options.forEach { (key, label) ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(tr(label), Modifier.weight(1f))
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

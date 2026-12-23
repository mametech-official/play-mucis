package com.example.modernmusic.playback

import com.example.modernmusic.tr
import android.content.Context
import android.widget.Toast
import androidx.annotation.OptIn
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import com.example.modernmusic.sensors.SmartSleepManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** Uyku zamanlayıcısı servis tarafında çalışır; uygulama ekranı kapansa da devam eder. */
@OptIn(UnstableApi::class)
object SleepController {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private var job: Job? = null
    private var smart: SmartSleepManager? = null
    var player: ExoPlayer? = null

    fun startTimer(ms: Long) {
        cancel()
        job = scope.launch {
            delay(ms)
            player?.pause()
        }
    }

    fun stopAfterCurrentSong() {
        cancel()
        player?.pauseAtEndOfMediaItems = true
    }

    fun startSmart(context: Context, inactivityMs: Long) {
        cancel()
        val app = context.applicationContext
        smart = SmartSleepManager(app) {
            player?.pause()
            Toast.makeText(app, tr("Uyku algılandı, müzik duraklatıldı."), Toast.LENGTH_LONG).show()
        }.also { it.start(inactivityMs) }
    }

    fun cancel() {
        job?.cancel()
        job = null
        smart?.stop()
        smart = null
        player?.pauseAtEndOfMediaItems = false
    }
}

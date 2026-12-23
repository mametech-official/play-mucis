package com.example.modernmusic.service

import android.app.PendingIntent
import android.content.Intent
import androidx.annotation.OptIn
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService
import com.example.modernmusic.MainActivity
import com.example.modernmusic.audio.AudioFx
import com.example.modernmusic.playback.SleepController
import com.example.modernmusic.playback.Stats
import com.example.modernmusic.widget.MusicWidgetProvider
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

@OptIn(UnstableApi::class)
class MusicService : MediaSessionService() {

    private var mediaSession: MediaSession? = null
    private lateinit var player: ExoPlayer
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private var tickJob: Job? = null

    override fun onCreate() {
        super.onCreate()
        com.example.modernmusic.Lang.init(this)
        Stats.init(this)

        val audioAttributes = AudioAttributes.Builder()
            .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
            .setUsage(C.USAGE_MEDIA)
            .build()

        player = ExoPlayer.Builder(this)
            .setAudioAttributes(audioAttributes, true)
            .setHandleAudioBecomingNoisy(true)
            .setWakeMode(C.WAKE_MODE_LOCAL)
            .build()

        AudioFx.init(this)
        AudioFx.attach(player.audioSessionId)
        SleepController.player = player
        player.addListener(listener)

        val pendingIntent = PendingIntent.getActivity(
            this, 0, Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        mediaSession = MediaSession.Builder(this, player)
            .setSessionActivity(pendingIntent)
            .build()
    }

    private val listener = object : Player.Listener {
        override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
            mediaItem?.mediaId?.toLongOrNull()?.let { Stats.onSongStarted(it) }
            updateWidget()
        }

        override fun onIsPlayingChanged(isPlaying: Boolean) {
            tickJob?.cancel()
            if (isPlaying) {
                tickJob = scope.launch {
                    while (isActive) {
                        applyFade()
                        Stats.addListeningTime(100L)
                        delay(100)
                    }
                }
            } else {
                player.volume = 1f
                Stats.save()
            }
            updateWidget()
        }

        override fun onPlayWhenReadyChanged(playWhenReady: Boolean, reason: Int) {
            if (reason == Player.PLAY_WHEN_READY_CHANGE_REASON_END_OF_MEDIA_ITEM) {
                player.pauseAtEndOfMediaItems = false
            }
        }

        override fun onAudioSessionIdChanged(audioSessionId: Int) {
            AudioFx.attach(audioSessionId)
        }
    }

    /** Şarkı başında ve sonunda 3 saniyelik yumuşak ses geçişi. */
    private fun applyFade() {
        val duration = player.duration
        if (duration == C.TIME_UNSET || duration < 8_000L) {
            player.volume = 1f
            return
        }
        val position = player.currentPosition
        val edge = minOf(position, duration - position)
        player.volume = (edge / 3000f).coerceIn(0.05f, 1f)
    }

    private fun updateWidget() {
        val meta = player.currentMediaItem?.mediaMetadata
        MusicWidgetProvider.render(
            this,
            meta?.title?.toString(),
            meta?.artist?.toString(),
            player.isPlaying,
            meta?.artworkUri
        )
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaSession? = mediaSession

    override fun onTaskRemoved(rootIntent: Intent?) {
        if (!player.playWhenReady || player.mediaItemCount == 0) stopSelf()
    }

    override fun onDestroy() {
        scope.cancel()
        Stats.save()
        SleepController.cancel()
        SleepController.player = null
        MusicWidgetProvider.render(this, null, null, false, null)
        AudioFx.release()
        mediaSession?.release()
        mediaSession = null
        player.release()
        super.onDestroy()
    }
}

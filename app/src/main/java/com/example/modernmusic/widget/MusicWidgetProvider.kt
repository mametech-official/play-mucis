package com.example.modernmusic.widget

import com.example.modernmusic.tr
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.widget.RemoteViews
import androidx.core.content.ContextCompat
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.example.modernmusic.MainActivity
import com.example.modernmusic.R
import com.example.modernmusic.service.MusicService
import com.example.modernmusic.ui.screens.LicenseManager

class MusicWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        com.example.modernmusic.Lang.init(context)
        render(context, null, null, false, null)
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        val action = intent.action ?: return
        if (action != ACTION_TOGGLE_PLAY && action != ACTION_NEXT && action != ACTION_PREV) return
        if (!LicenseManager.isActivated(context)) {
            openApp(context)
            return
        }

        val app = context.applicationContext
        val pending = goAsync()
        val future = MediaController.Builder(app, SessionToken(app, ComponentName(app, MusicService::class.java)))
            .buildAsync()
        future.addListener({
            try {
                val controller = future.get()
                if (controller.mediaItemCount == 0) {
                    openApp(app)
                } else when (action) {
                    ACTION_TOGGLE_PLAY -> if (controller.isPlaying) controller.pause() else {
                        controller.prepare()
                        controller.play()
                    }
                    ACTION_NEXT -> controller.seekToNextMediaItem()
                    ACTION_PREV -> controller.seekToPreviousMediaItem()
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
            Handler(Looper.getMainLooper()).postDelayed({
                MediaController.releaseFuture(future)
                pending.finish()
            }, 1000)
        }, ContextCompat.getMainExecutor(app))
    }

    private fun openApp(context: Context) {
        try {
            context.startActivity(
                Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    companion object {
        const val ACTION_TOGGLE_PLAY = "com.example.modernmusic.TOGGLE_PLAY"
        const val ACTION_NEXT = "com.example.modernmusic.NEXT"
        const val ACTION_PREV = "com.example.modernmusic.PREV"

        fun render(context: Context, title: String?, artist: String?, isPlaying: Boolean, art: Uri?) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(ComponentName(context, MusicWidgetProvider::class.java))
            if (ids.isEmpty()) return

            val views = RemoteViews(context.packageName, R.layout.widget_music_player)
            views.setTextViewText(R.id.widget_title, title ?: "Modern Music")
            views.setTextViewText(R.id.widget_artist, artist ?: tr("Müzik çalınmıyor"))
            views.setImageViewResource(
                R.id.btn_widget_play,
                if (isPlaying) R.drawable.ic_widget_pause else R.drawable.ic_widget_play
            )

            // Büyük kapaklar widget'ı çökertmesin diye küçültülür.
            val bitmap = art?.let { uri ->
                try {
                    val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                    context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, options) }
                    var sample = 1
                    while (maxOf(options.outWidth, options.outHeight) / sample > 256) sample *= 2
                    val decode = BitmapFactory.Options().apply { inSampleSize = sample }
                    context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, decode) }
                } catch (_: Exception) {
                    null
                }
            }
            if (bitmap != null) views.setImageViewBitmap(R.id.widget_album_art, bitmap)
            else views.setImageViewResource(R.id.widget_album_art, R.drawable.ic_widget_music)

            views.setOnClickPendingIntent(R.id.btn_widget_play, broadcast(context, ACTION_TOGGLE_PLAY))
            views.setOnClickPendingIntent(R.id.btn_widget_next, broadcast(context, ACTION_NEXT))
            views.setOnClickPendingIntent(R.id.btn_widget_prev, broadcast(context, ACTION_PREV))
            val open = PendingIntent.getActivity(
                context, 0, Intent(context, MainActivity::class.java),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_album_art, open)
            views.setOnClickPendingIntent(R.id.widget_title, open)

            ids.forEach { manager.updateAppWidget(it, views) }
        }

        private fun broadcast(context: Context, action: String): PendingIntent =
            PendingIntent.getBroadcast(
                context, action.hashCode(),
                Intent(context, MusicWidgetProvider::class.java).setAction(action),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
    }
}

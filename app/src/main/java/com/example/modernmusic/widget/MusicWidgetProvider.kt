package com.example.modernmusic.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.widget.RemoteViews
import com.example.modernmusic.R
import com.example.modernmusic.MainActivity

class MusicWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        // Ana ekrandaki tüm widget'ları güncelleyelim
        for (appWidgetId in appWidgetIds) {
            updateAppWidget(context, appWidgetManager, appWidgetId)
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        val action = intent.action ?: return
        
        // Eğer dışarıdan bir veri geldiyse, widget'ı güncelliyoruz (ViewModel tarafından gönderilecek)
        if (action == ACTION_UPDATE_WIDGET) {
            val title = intent.getStringExtra(EXTRA_TITLE) ?: "Modern Music"
            val artist = intent.getStringExtra(EXTRA_ARTIST) ?: "Müzik Çalınmıyor"
            val isPlaying = intent.getBooleanExtra(EXTRA_IS_PLAYING, false)
            val albumUriString = intent.getStringExtra(EXTRA_ALBUM_URI)
            
            val appWidgetManager = AppWidgetManager.getInstance(context)
            val thisWidget = ComponentName(context, MusicWidgetProvider::class.java)
            val appWidgetIds = appWidgetManager.getAppWidgetIds(thisWidget)
            
            for (appWidgetId in appWidgetIds) {
                val views = RemoteViews(context.packageName, R.layout.widget_music_player)
                
                views.setTextViewText(R.id.widget_title, title)
                views.setTextViewText(R.id.widget_artist, artist)
                
                // İkon güncellemesi
                val playRes = if (isPlaying) R.drawable.ic_widget_pause else R.drawable.ic_widget_play
                views.setImageViewResource(R.id.btn_widget_play, playRes)
                
                // Albüm kapağı yükleme
                if (albumUriString != null) {
                    try {
                        val uri = Uri.parse(albumUriString)
                        val inputStream = context.contentResolver.openInputStream(uri)
                        val bitmap = BitmapFactory.decodeStream(inputStream)
                        inputStream?.close()
                        if (bitmap != null) {
                            views.setImageViewBitmap(R.id.widget_album_art, bitmap)
                        } else {
                            views.setImageViewResource(R.id.widget_album_art, R.drawable.ic_widget_music)
                        }
                    } catch (e: Exception) {
                        views.setImageViewResource(R.id.widget_album_art, R.drawable.ic_widget_music)
                    }
                } else {
                    views.setImageViewResource(R.id.widget_album_art, R.drawable.ic_widget_music)
                }

                // Tıklama olaylarını yeniden bağlayalım
                setupClickListeners(context, views)
                
                appWidgetManager.updateAppWidget(appWidgetId, views)
            }
        } else if (action == ACTION_TOGGLE_PLAY || action == ACTION_NEXT || action == ACTION_PREV) {
            // Widget butonlarına tıklandığında MainActivity'ye bildirelim
            val relayIntent = Intent(context, MainActivity::class.java).apply {
                this.action = action
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
            }
            context.startActivity(relayIntent)
        }
    }

    private fun updateAppWidget(context: Context, appWidgetManager: AppWidgetManager, appWidgetId: Int) {
        val views = RemoteViews(context.packageName, R.layout.widget_music_player)
        setupClickListeners(context, views)
        
        // Widget arka planına tıklanırsa uygulamayı açsın
        val appIntent = Intent(context, MainActivity::class.java)
        val appPendingIntent = PendingIntent.getActivity(context, 0, appIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        views.setOnClickPendingIntent(R.id.widget_album_art, appPendingIntent)
        
        appWidgetManager.updateAppWidget(appWidgetId, views)
    }

    private fun setupClickListeners(context: Context, views: RemoteViews) {
        views.setOnClickPendingIntent(R.id.btn_widget_play, getPendingIntent(context, ACTION_TOGGLE_PLAY))
        views.setOnClickPendingIntent(R.id.btn_widget_next, getPendingIntent(context, ACTION_NEXT))
        views.setOnClickPendingIntent(R.id.btn_widget_prev, getPendingIntent(context, ACTION_PREV))
    }

    private fun getPendingIntent(context: Context, action: String): PendingIntent {
        val intent = Intent(context, MusicWidgetProvider::class.java).apply { this.action = action }
        return PendingIntent.getBroadcast(context, action.hashCode(), intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
    }

    companion object {
        const val ACTION_UPDATE_WIDGET = "com.example.modernmusic.UPDATE_WIDGET"
        const val ACTION_TOGGLE_PLAY = "com.example.modernmusic.TOGGLE_PLAY"
        const val ACTION_NEXT = "com.example.modernmusic.NEXT"
        const val ACTION_PREV = "com.example.modernmusic.PREV"
        
        const val EXTRA_TITLE = "extra_title"
        const val EXTRA_ARTIST = "extra_artist"
        const val EXTRA_IS_PLAYING = "extra_is_playing"
        const val EXTRA_ALBUM_URI = "extra_album_uri"
    }
}

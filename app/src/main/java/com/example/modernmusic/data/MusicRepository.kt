package com.example.modernmusic.data

import android.content.ContentUris
import android.content.Context
import android.content.SharedPreferences
import android.net.Uri
import android.provider.MediaStore
import com.example.modernmusic.data.model.Song
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class MusicRepository(private val context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("modern_music_prefs", Context.MODE_PRIVATE)

    suspend fun loadSongs(): List<Song> = withContext(Dispatchers.IO) {
        val songList = mutableListOf<Song>()
        val favoriteIds = getFavoriteIds()

        val collection = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
        val projection = arrayOf(
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.TITLE,
            MediaStore.Audio.Media.ARTIST,
            MediaStore.Audio.Media.ALBUM,
            MediaStore.Audio.Media.DURATION,
            MediaStore.Audio.Media.ALBUM_ID,
            MediaStore.Audio.Media.SIZE
        )

        // Filter out short notification/ringtone sounds (duration > 10s)
        val selection = "${MediaStore.Audio.Media.IS_MUSIC} != 0 AND ${MediaStore.Audio.Media.DURATION} >= 10000"
        val sortOrder = "${MediaStore.Audio.Media.TITLE} ASC"

        try {
            context.contentResolver.query(
                collection,
                projection,
                selection,
                null,
                sortOrder
            )?.use { cursor ->
                val idColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
                val titleColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
                val artistColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
                val albumColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM)
                val durationColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)
                val albumIdColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM_ID)
                val sizeColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.SIZE)

                while (cursor.moveToNext()) {
                    val id = cursor.getLong(idColumn)
                    val title = cleanTitle(cursor.getString(titleColumn) ?: "Unknown Title")
                    val artist = cleanArtist(cursor.getString(artistColumn) ?: "Unknown Artist")
                    val album = cleanTitle(cursor.getString(albumColumn) ?: "Unknown Album")
                    val duration = cursor.getLong(durationColumn)
                    val albumId = cursor.getLong(albumIdColumn)
                    val size = cursor.getLong(sizeColumn)

                    val contentUri = ContentUris.withAppendedId(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, id)
                    val albumArtUri = ContentUris.withAppendedId(
                        Uri.parse("content://media/external/audio/albumart"),
                        albumId
                    )

                    songList.add(
                        Song(
                            id = id,
                            title = title,
                            artist = if (artist == "<unknown>") "Unknown Artist" else artist,
                            album = if (album == "<unknown>") "Unknown Album" else album,
                            duration = duration,
                            contentUri = contentUri,
                            albumArtUri = albumArtUri,
                            size = size,
                            isFavorite = favoriteIds.contains(id)
                        )
                    )
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        // If no songs found on device/emulator, provide high quality demo tracks so user can test immediately
        if (songList.isEmpty()) {
            songList.addAll(getDemoSongs(favoriteIds))
        }

        songList
    }

    private fun getDemoSongs(favoriteIds: Set<Long>): List<Song> {
        return listOf(
            Song(
                id = -1L,
                title = "Midnight City Lights",
                artist = "Neon Dreams",
                album = "Cyber Synthwave 2026",
                duration = 215000,
                contentUri = Uri.parse("https://www.soundhelix.com/examples/mp3/SoundHelix-Song-1.mp3"),
                isFavorite = favoriteIds.contains(-1L)
            ),
            Song(
                id = -2L,
                title = "Sunset Chill Beats",
                artist = "Lofi Lounge",
                album = "Coffee & Rain",
                duration = 184000,
                contentUri = Uri.parse("https://www.soundhelix.com/examples/mp3/SoundHelix-Song-2.mp3"),
                isFavorite = favoriteIds.contains(-2L)
            ),
            Song(
                id = -3L,
                title = "Starlight Odyssey",
                artist = "Cosmic Wave",
                album = "Interstellar Horizons",
                duration = 246000,
                contentUri = Uri.parse("https://www.soundhelix.com/examples/mp3/SoundHelix-Song-3.mp3"),
                isFavorite = favoriteIds.contains(-3L)
            ),
            Song(
                id = -4L,
                title = "Electro Euphoria",
                artist = "Pulse Motion",
                album = "Future Bass Vol. 4",
                duration = 198000,
                contentUri = Uri.parse("https://www.soundhelix.com/examples/mp3/SoundHelix-Song-4.mp3"),
                isFavorite = favoriteIds.contains(-4L)
            )
        )
    }

    fun toggleFavorite(songId: Long): Boolean {
        val favorites = getFavoriteIds().toMutableSet()
        val isNowFavorite = if (favorites.contains(songId)) {
            favorites.remove(songId)
            false
        } else {
            favorites.add(songId)
            true
        }
        prefs.edit().putStringSet("favorites", favorites.map { it.toString() }.toSet()).apply()
        return isNowFavorite
    }

    private fun getFavoriteIds(): Set<Long> {
        return prefs.getStringSet("favorites", emptySet())
            ?.mapNotNull { it.toLongOrNull() }
            ?.toSet() ?: emptySet()
    }

    /**
     * Cleans up messy song/album titles from YouTube, TikTok, etc.
     * Removes: #hashtags, .mp3/.m4a/.flac extensions, leading/trailing underscores & spaces
     */
    private fun cleanTitle(raw: String): String {
        return raw
            .replace(Regex("(19|20)\\d{6}_?"), "")   // remove dates like 20260406
            .replace(Regex("\\[.*?\\]|\\(.*?\\)"), "") // remove [Official Video], (Lyrics), etc
            .replace(Regex("#\\S+"), "")           // remove #hashtags
            .replace(Regex("\\.(mp3|m4a|flac|ogg|wav|aac|opus)$", RegexOption.IGNORE_CASE), "")
            .replace(Regex("[-_]+"), " ")           // dash/underscore → space
            .replace(Regex("\\s{2,}"), " ")         // collapse multiple spaces
            .trim()
            .ifBlank { "Unknown Title" }
    }

    private fun cleanArtist(raw: String): String {
        if (raw == "<unknown>" || raw.isBlank()) return "Unknown Artist"
        return raw
            .replace(Regex("(19|20)\\d{6}_?"), "")
            .replace(Regex("\\[.*?\\]|\\(.*?\\)"), "")
            .replace(Regex("#\\S+"), "")
            .replace(Regex("[-_]+"), " ")
            .replace(Regex("\\s{2,}"), " ")
            .trim()
            .ifBlank { "Unknown Artist" }
    }
}

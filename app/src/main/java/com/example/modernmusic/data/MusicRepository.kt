package com.example.modernmusic.data

import com.example.modernmusic.tr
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
                    val title = cleanTitle(cursor.getString(titleColumn) ?: tr("Bilinmeyen şarkı"))
                    val artist = cleanArtist(cursor.getString(artistColumn) ?: tr("Bilinmeyen sanatçı"))
                    val album = cleanTitle(cursor.getString(albumColumn) ?: tr("Bilinmeyen albüm"))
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
                            artist = if (artist == "<unknown>") tr("Bilinmeyen sanatçı") else artist,
                            album = if (album == "<unknown>") tr("Bilinmeyen albüm") else album,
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

        songList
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

    private val noiseTag = Regex(
        "[\\[(][^\\])]*(official|video|lyrics?|audio|klip|hd|4k|kbps)[^\\])]*[\\])]",
        RegexOption.IGNORE_CASE
    )

    /**
     * Cleans up messy song/album titles from YouTube, TikTok, etc.
     * Removes: #hashtags, .mp3/.m4a/.flac extensions, leading/trailing underscores & spaces
     */
    private fun cleanTitle(raw: String): String {
        return raw
            .replace(Regex("(19|20)\\d{6}_?"), "")   // remove dates like 20260406
            .replace(noiseTag, "")
            .replace(Regex("#\\S+"), "")           // remove #hashtags
            .replace(Regex("\\.(mp3|m4a|flac|ogg|wav|aac|opus)$", RegexOption.IGNORE_CASE), "")
            .replace(Regex("[-_]+"), " ")           // dash/underscore → space
            .replace(Regex("\\s{2,}"), " ")         // collapse multiple spaces
            .trim()
            .ifBlank { tr("Bilinmeyen şarkı") }
    }

    private fun cleanArtist(raw: String): String {
        if (raw == "<unknown>" || raw.isBlank()) return tr("Bilinmeyen sanatçı")
        return raw
            .replace(Regex("(19|20)\\d{6}_?"), "")
            .replace(noiseTag, "")
            .replace(Regex("#\\S+"), "")
            .replace(Regex("[-_]+"), " ")
            .replace(Regex("\\s{2,}"), " ")
            .trim()
            .ifBlank { tr("Bilinmeyen sanatçı") }
    }
}

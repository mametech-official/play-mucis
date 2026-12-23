package com.example.modernmusic.viewmodel

import com.example.modernmusic.tr
import android.app.Application
import android.content.ComponentName
import android.widget.Toast
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.example.modernmusic.audio.AudioFx
import com.example.modernmusic.data.MusicRepository
import com.example.modernmusic.data.model.Song
import com.example.modernmusic.playback.SleepController
import com.example.modernmusic.playback.Stats
import com.example.modernmusic.service.MusicService
import com.google.common.util.concurrent.ListenableFuture
import com.google.common.util.concurrent.MoreExecutors
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.Collator
import java.util.Locale

class MusicViewModel(application: Application) : AndroidViewModel(application) {

    enum class SortOrder(val label: String) {
        DATE("Tarih"),
        DURATION("Süre"),
        ARTIST("Sanatçı A-Z"),
        ALBUM("Albüm"),
        PLAY_COUNT("Dinlenme Sayısı"),
        TITLE("İsim A-Z")
    }

    private val repository = MusicRepository(application)
    private var controllerFuture: ListenableFuture<MediaController>? = null
    private var mediaController: MediaController? = null

    init {
        Stats.init(application)
        AudioFx.init(application)
    }

    private val _songs = MutableStateFlow<List<Song>>(emptyList())
    val songs: StateFlow<List<Song>> = _songs.asStateFlow()

    private val _currentId = MutableStateFlow<Long?>(null)
    val currentSong: StateFlow<Song?> = combine(_currentId, _songs) { id, list -> list.find { it.id == id } }
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    val recentSongs: StateFlow<List<Song>> = combine(Stats.recentIds, _songs) { ids, list ->
        val byId = list.associateBy { it.id }
        ids.mapNotNull { byId[it] }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val playCounts = Stats.playCounts
    val totalListeningMs = Stats.totalMs

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying = _isPlaying.asStateFlow()
    private val _currentPosition = MutableStateFlow(0L)
    val currentPosition = _currentPosition.asStateFlow()
    private val _duration = MutableStateFlow(0L)
    val duration = _duration.asStateFlow()
    private val _isShuffle = MutableStateFlow(false)
    val isShuffle = _isShuffle.asStateFlow()
    private val _repeatMode = MutableStateFlow(Player.REPEAT_MODE_OFF)
    val repeatMode = _repeatMode.asStateFlow()
    private val _speed = MutableStateFlow(1f)
    val speed = _speed.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()
    private val _sortOrder = MutableStateFlow(SortOrder.DATE)
    val sortOrder = _sortOrder.asStateFlow()

    private val _isNowPlayingExpanded = MutableStateFlow(false)
    val isNowPlayingExpanded = _isNowPlayingExpanded.asStateFlow()
    private val _showCarMode = MutableStateFlow(false)
    val showCarMode = _showCarMode.asStateFlow()
    private val _showAmbient = MutableStateFlow(false)
    val showAmbient = _showAmbient.asStateFlow()
    private val _showEqualizer = MutableStateFlow(false)
    val showEqualizer = _showEqualizer.asStateFlow()
    private val _showSleepTimer = MutableStateFlow(false)
    val showSleepTimer = _showSleepTimer.asStateFlow()
    private val _showStats = MutableStateFlow(false)
    val showStats = _showStats.asStateFlow()

    val filteredSongs: StateFlow<List<Song>> = combine(_songs, _searchQuery, _sortOrder) { list, query, order ->
        val result = if (query.isBlank()) list else list.filter {
            it.title.contains(query, ignoreCase = true) ||
                it.artist.contains(query, ignoreCase = true) ||
                it.album.contains(query, ignoreCase = true)
        }
        val turkish = Collator.getInstance(Locale("tr", "TR"))
        when (order) {
            SortOrder.TITLE -> result.sortedWith { a, b -> turkish.compare(a.title, b.title) }
            SortOrder.ARTIST -> result.sortedWith { a, b -> turkish.compare(a.artist, b.artist) }
            SortOrder.ALBUM -> result.sortedWith { a, b -> turkish.compare(a.album, b.album) }
            SortOrder.DURATION -> result.sortedByDescending { it.duration }
            SortOrder.DATE -> result.sortedByDescending { it.id }
            SortOrder.PLAY_COUNT -> result.sortedByDescending { Stats.playCounts.value[it.id] ?: 0 }
        }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    init {
        connect()
        loadMusic()
        viewModelScope.launch {
            while (true) {
                mediaController?.let { if (it.isPlaying) readProgress(it) }
                delay(250)
            }
        }
    }

    private fun connect() {
        val context = getApplication<Application>()
        val token = SessionToken(context, ComponentName(context, MusicService::class.java))
        val future = MediaController.Builder(context, token).buildAsync()
        controllerFuture = future
        future.addListener({
            try {
                val controller = future.get()
                mediaController = controller
                controller.addListener(object : Player.Listener {
                    override fun onEvents(player: Player, events: Player.Events) = sync(player)
                })
                sync(controller) // müzik zaten çalıyorsa ekrana yansıt
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }, MoreExecutors.directExecutor())
    }

    private fun sync(player: Player) {
        _currentId.value = player.currentMediaItem?.mediaId?.toLongOrNull()
        _isPlaying.value = player.isPlaying
        _isShuffle.value = player.shuffleModeEnabled
        _repeatMode.value = player.repeatMode
        _speed.value = player.playbackParameters.speed
        readProgress(player)
    }

    private fun readProgress(player: Player) {
        _currentPosition.value = player.currentPosition.coerceAtLeast(0L)
        _duration.value = player.duration.coerceAtLeast(0L)
    }

    fun loadMusic() {
        viewModelScope.launch { _songs.value = repository.loadSongs() }
    }

    private fun Song.toMediaItem() = MediaItem.Builder()
        .setMediaId(id.toString())
        .setUri(contentUri)
        .setMediaMetadata(
            MediaMetadata.Builder()
                .setTitle(title)
                .setArtist(artist)
                .setAlbumTitle(album)
                .setArtworkUri(albumArtUri)
                .build()
        )
        .build()

    /** queue: ekranda görünen liste; sıradaki şarkılar bu sırayla çalar. */
    fun playSong(song: Song, queue: List<Song> = filteredSongs.value) {
        val controller = mediaController ?: return
        val list = if (queue.any { it.id == song.id }) queue else _songs.value
        val start = list.indexOfFirst { it.id == song.id }.coerceAtLeast(0)
        controller.setMediaItems(list.map { it.toMediaItem() }, start, 0L)
        controller.prepare()
        controller.play()
    }

    fun shuffleAll(queue: List<Song>) {
        val controller = mediaController ?: return
        if (queue.isEmpty()) return
        controller.shuffleModeEnabled = true
        playSong(queue.random(), queue)
    }

    fun togglePlayPause() {
        val controller = mediaController ?: return
        when {
            controller.isPlaying -> controller.pause()
            controller.mediaItemCount == 0 -> filteredSongs.value.firstOrNull()?.let { playSong(it) }
            else -> {
                controller.prepare()
                controller.play()
            }
        }
    }

    fun pauseMusic() { mediaController?.pause() }
    fun skipToNext() { mediaController?.seekToNextMediaItem() }
    fun skipToPrevious() { mediaController?.seekToPreviousMediaItem() }

    fun seekTo(positionMs: Long) {
        mediaController?.seekTo(positionMs)
        _currentPosition.value = positionMs
    }

    fun toggleShuffle() {
        mediaController?.let { it.shuffleModeEnabled = !it.shuffleModeEnabled }
    }

    fun toggleRepeat() {
        mediaController?.let {
            it.repeatMode = when (it.repeatMode) {
                Player.REPEAT_MODE_OFF -> Player.REPEAT_MODE_ALL
                Player.REPEAT_MODE_ALL -> Player.REPEAT_MODE_ONE
                else -> Player.REPEAT_MODE_OFF
            }
        }
    }

    fun setSpeed(value: Float) { mediaController?.setPlaybackSpeed(value) }

    fun playNext(song: Song) {
        val controller = mediaController ?: return
        if (controller.mediaItemCount == 0) {
            playSong(song, listOf(song))
            return
        }
        controller.addMediaItem(controller.currentMediaItemIndex + 1, song.toMediaItem())
        toast(tr("Sıradaki olarak eklendi"))
    }

    fun removeFromQueue(song: Song) {
        val controller = mediaController ?: return
        for (i in controller.mediaItemCount - 1 downTo 0) {
            if (controller.getMediaItemAt(i).mediaId == song.id.toString()) controller.removeMediaItem(i)
        }
        toast(tr("Çalma sırasından kaldırıldı"))
    }

    fun toggleFavorite(song: Song) {
        val isFavorite = repository.toggleFavorite(song.id)
        _songs.value = _songs.value.map { if (it.id == song.id) it.copy(isFavorite = isFavorite) else it }
        toast(if (isFavorite) tr("Favorilere eklendi") else tr("Favorilerden çıkarıldı"))
    }

    fun startSleepTimer(ms: Long) = SleepController.startTimer(ms)
    fun sleepAfterSong() = SleepController.stopAfterCurrentSong()
    fun startSmartSleep(ms: Long) = SleepController.startSmart(getApplication(), ms)
    fun cancelSleep() = SleepController.cancel()

    fun setSearchQuery(query: String) { _searchQuery.value = query }
    fun setSortOrder(order: SortOrder) { _sortOrder.value = order }
    fun setNowPlayingExpanded(value: Boolean) { _isNowPlayingExpanded.value = value }
    fun setShowCarMode(value: Boolean) { _showCarMode.value = value }
    fun setShowAmbient(value: Boolean) { _showAmbient.value = value }
    fun setShowEqualizer(value: Boolean) { _showEqualizer.value = value }
    fun setShowSleepTimer(value: Boolean) { _showSleepTimer.value = value }
    fun setShowStats(value: Boolean) { _showStats.value = value }

    private fun toast(message: String) {
        Toast.makeText(getApplication(), message, Toast.LENGTH_SHORT).show()
    }

    override fun onCleared() {
        super.onCleared()
        controllerFuture?.let { MediaController.releaseFuture(it) }
    }
}

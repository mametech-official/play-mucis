package com.example.modernmusic.viewmodel

import android.app.Application
import android.content.ComponentName
import android.net.Uri
import androidx.annotation.OptIn
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.example.modernmusic.data.MusicRepository
import com.example.modernmusic.data.model.Song
import com.example.modernmusic.service.MusicService
import com.google.common.util.concurrent.ListenableFuture
import com.google.common.util.concurrent.MoreExecutors
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class MusicViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = MusicRepository(application)
    private var controllerFuture: ListenableFuture<MediaController>? = null
    private var mediaController: MediaController? = null

    private val _songs = MutableStateFlow<List<Song>>(emptyList())
    val songs: StateFlow<List<Song>> = _songs.asStateFlow()

    private val _currentSong = MutableStateFlow<Song?>(null)
    val currentSong: StateFlow<Song?> = _currentSong.asStateFlow()

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    private val _currentPosition = MutableStateFlow(0L)
    val currentPosition: StateFlow<Long> = _currentPosition.asStateFlow()

    private val _duration = MutableStateFlow(0L)
    val duration: StateFlow<Long> = _duration.asStateFlow()

    private val _isShuffle = MutableStateFlow(false)
    val isShuffle: StateFlow<Boolean> = _isShuffle.asStateFlow()

    private val _repeatMode = MutableStateFlow(Player.REPEAT_MODE_OFF)
    val repeatMode: StateFlow<Int> = _repeatMode.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedTab = MutableStateFlow("All") // "All", "Favorites"
    val selectedTab: StateFlow<String> = _selectedTab.asStateFlow()

    private val _recentSongs = MutableStateFlow<List<com.example.modernmusic.data.model.Song>>(emptyList())
    val recentSongs: StateFlow<List<com.example.modernmusic.data.model.Song>> = _recentSongs.asStateFlow()

    private val _isNowPlayingExpanded = MutableStateFlow(false)
    val isNowPlayingExpanded: StateFlow<Boolean> = _isNowPlayingExpanded.asStateFlow()

    private val _showCarMode = MutableStateFlow(false)
    val showCarMode: StateFlow<Boolean> = _showCarMode.asStateFlow()

    private val _showEqualizer = MutableStateFlow(false)
    val showEqualizer: StateFlow<Boolean> = _showEqualizer.asStateFlow()

    private val _showSleepTimer = MutableStateFlow(false)
    val showSleepTimer: StateFlow<Boolean> = _showSleepTimer.asStateFlow()

    private val _showStats = MutableStateFlow(false)
    val showStats: StateFlow<Boolean> = _showStats.asStateFlow()

    private val _showTagEditor = MutableStateFlow<Song?>(null)
    val showTagEditor: StateFlow<Song?> = _showTagEditor.asStateFlow()

    private val _showRingtoneCutter = MutableStateFlow<Song?>(null)
    val showRingtoneCutter: StateFlow<Song?> = _showRingtoneCutter.asStateFlow()

    val equalizerManager = com.example.modernmusic.audio.EqualizerManager()

    private val smartSleepManager = com.example.modernmusic.sensors.SmartSleepManager(application) {
        mediaController?.pause()
        android.widget.Toast.makeText(application, "Uyku algılandı, müzik duraklatıldı.", android.widget.Toast.LENGTH_LONG).show()
    }

    init {
        equalizerManager.attach(0) // Global session
    }

    private var progressJob: Job? = null

    enum class SortOrder(val label: String) {
        DATE("Tarih"),
        DURATION("Süre (Uzun/Kısa)"),
        ARTIST("Sanatçı A-Z"),
        ALBUM("Albüm"),
        PLAY_COUNT("Dinlenme Sayısı"),
        TITLE("İsim A-Z")
    }
    private val _sortOrder = MutableStateFlow(SortOrder.DATE)
    val sortOrder = _sortOrder.asStateFlow()

    fun setSortOrder(order: SortOrder) {
        _sortOrder.value = order
    }

    val filteredSongs: StateFlow<List<Song>> = combine(_songs, _searchQuery, _selectedTab, _sortOrder) { list, query, tab, order ->
        var result = list
        if (tab == "Favorites") {
            result = result.filter { it.isFavorite }
        }
        if (query.isNotBlank()) {
            result = result.filter {
                it.title.contains(query, ignoreCase = true) ||
                it.artist.contains(query, ignoreCase = true) ||
                it.album.contains(query, ignoreCase = true)
            }
        }
        result = when (order) {
            SortOrder.TITLE -> result.sortedBy { it.title }
            SortOrder.ARTIST -> result.sortedBy { it.artist }
            SortOrder.DURATION -> result.sortedByDescending { it.duration }
            SortOrder.DATE -> result.sortedByDescending { it.id }
            SortOrder.ALBUM -> result.sortedBy { it.album }
            SortOrder.PLAY_COUNT -> {
                val counts = playCounts.value
                result.sortedByDescending { counts[it.id] ?: 0 }
            }
        }
        result
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), _songs.value)

    init {
        initMediaController()
        loadMusic()
    }

    private fun initMediaController() {
        val context = getApplication<Application>()
        val sessionToken = SessionToken(context, ComponentName(context, MusicService::class.java))
        controllerFuture = MediaController.Builder(context, sessionToken).buildAsync()
        controllerFuture?.addListener({
            try {
                mediaController = controllerFuture?.get()
                setupPlayerListener()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }, MoreExecutors.directExecutor())
    }

    private fun setupPlayerListener() {
        mediaController?.addListener(object : Player.Listener {
            override fun onIsPlayingChanged(playing: Boolean) {
                _isPlaying.value = playing
                if (playing) {
                    updateProgress()
                } else {
                    progressJob?.cancel()
                }
            }

            override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                mediaItem?.let { item ->
                    val id = item.mediaId.toLongOrNull()
                    val matchedSong = _songs.value.find { it.id == id }
                    _currentSong.value = matchedSong
                    _duration.value = mediaController?.duration?.coerceAtLeast(0L) ?: 0L
                    
                    if (id != null) {
                        val currentCounts = _playCounts.value.toMutableMap()
                        currentCounts[id] = (currentCounts[id] ?: 0) + 1
                        _playCounts.value = currentCounts
                    }
                    
                    // Track recent songs (max 20, no duplicates, newest first)
                    if (matchedSong != null) {
                        val current = _recentSongs.value.toMutableList()
                        current.removeAll { it.id == matchedSong.id }
                        current.add(0, matchedSong)
                        _recentSongs.value = current.take(20)
                    }
                }
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                if (playbackState == Player.STATE_READY) {
                    _duration.value = mediaController?.duration?.coerceAtLeast(0L) ?: 0L
                }
            }

            override fun onShuffleModeEnabledChanged(shuffleModeEnabled: Boolean) {
                _isShuffle.value = shuffleModeEnabled
            }

            override fun onRepeatModeChanged(mode: Int) {
                _repeatMode.value = mode
            }
        })
    }

    fun loadMusic() {
        viewModelScope.launch {
            val list = repository.loadSongs()
            _songs.value = list
        }
    }

    fun pauseMusic() {
        mediaController?.pause()
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setSelectedTab(tab: String) {
        _selectedTab.value = tab
    }

    fun setNowPlayingExpanded(expanded: Boolean) {
        _isNowPlayingExpanded.value = expanded
    }

    fun setShowCarMode(show: Boolean) {
        _showCarMode.value = show
    }

    fun setShowEqualizer(show: Boolean) {
        _showEqualizer.value = show
    }

    fun setShowSleepTimer(show: Boolean) {
        _showSleepTimer.value = show
    }

    fun setShowStats(show: Boolean) {
        _showStats.value = show
    }

    fun setShowTagEditor(song: Song?) {
        _showTagEditor.value = song
    }

    fun setShowRingtoneCutter(song: Song?) {
        _showRingtoneCutter.value = song
    }

    private var sleepTimerJob: Job? = null
    fun startSleepTimer(ms: Long) {
        sleepTimerJob?.cancel()
        smartSleepManager.stop()
        if (ms <= 0L) return // Cancelled
        sleepTimerJob = viewModelScope.launch {
            delay(ms)
            // Pause music when timer expires
            mediaController?.pause()
        }
    }

    fun startSmartSleep(inactivityMs: Long) {
        sleepTimerJob?.cancel()
        smartSleepManager.start(inactivityMs)
    }

    @OptIn(UnstableApi::class)
    fun playSong(song: Song) {
        val controller = mediaController ?: return
        val currentList = filteredSongs.value.ifEmpty { _songs.value }

        val mediaItems = currentList.map { s ->
            MediaItem.Builder()
                .setMediaId(s.id.toString())
                .setUri(s.contentUri)
                .setMediaMetadata(
                    MediaMetadata.Builder()
                        .setTitle(s.title)
                        .setArtist(s.artist)
                        .setAlbumTitle(s.album)
                        .setArtworkUri(s.albumArtUri)
                        .build()
                )
                .build()
        }

        val startIndex = currentList.indexOfFirst { it.id == song.id }.coerceAtLeast(0)

        controller.setMediaItems(mediaItems, startIndex, 0L)
        controller.prepare()
        controller.play()

        _currentSong.value = song
        _isPlaying.value = true
        updateProgress()
    }

    fun togglePlayPause() {
        val controller = mediaController ?: return
        if (controller.isPlaying) {
            controller.pause()
        } else {
            if (_currentSong.value == null && _songs.value.isNotEmpty()) {
                playSong(_songs.value.first())
            } else {
                controller.play()
            }
        }
    }

    fun playRandomSong() {
        if (_songs.value.isNotEmpty()) {
            val randomSong = _songs.value.random()
            playSong(randomSong)
        }
    }

    fun skipToNext() {
        mediaController?.seekToNextMediaItem()
    }

    fun skipToPrevious() {
        mediaController?.seekToPreviousMediaItem()
    }

    fun seekTo(positionMs: Long) {
        mediaController?.seekTo(positionMs)
        _currentPosition.value = positionMs
    }

    fun toggleShuffle() {
        val controller = mediaController ?: return
        val newShuffle = !controller.shuffleModeEnabled
        controller.shuffleModeEnabled = newShuffle
        _isShuffle.value = newShuffle
    }

    fun toggleRepeat() {
        val controller = mediaController ?: return
        val nextMode = when (controller.repeatMode) {
            Player.REPEAT_MODE_OFF -> Player.REPEAT_MODE_ALL
            Player.REPEAT_MODE_ALL -> Player.REPEAT_MODE_ONE
            else -> Player.REPEAT_MODE_OFF
        }
        controller.repeatMode = nextMode
        _repeatMode.value = nextMode
    }

    fun toggleFavorite(song: Song) {
        val isFav = repository.toggleFavorite(song.id)
        _songs.value = _songs.value.map {
            if (it.id == song.id) it.copy(isFavorite = isFav) else it
        }
        if (_currentSong.value?.id == song.id) {
            _currentSong.value = _currentSong.value?.copy(isFavorite = isFav)
        }
        val msg = if (isFav) "Favorilere eklendi" else "Favorilerden çıkarıldı"
        android.widget.Toast.makeText(getApplication(), msg, android.widget.Toast.LENGTH_SHORT).show()
    }
    private val _totalListeningMs = MutableStateFlow(0L)
    val totalListeningMs: StateFlow<Long> = _totalListeningMs.asStateFlow()

    private val _playCounts = MutableStateFlow<Map<Long, Int>>(emptyMap())
    val playCounts: StateFlow<Map<Long, Int>> = _playCounts.asStateFlow()

    private fun updateProgress() {
        progressJob?.cancel()
        progressJob = viewModelScope.launch {
            while (true) {
                val controller = mediaController
                if (controller != null && controller.isPlaying) {
                    val pos = controller.currentPosition
                    val dur = controller.duration
                    _currentPosition.value = pos
                    _duration.value = if (dur < 0) 0 else dur
                    
                    // Stats calculation
                    _totalListeningMs.value += 100L

                    // ── Crossfade Logic (3 seconds) ──
                    if (dur > 0) {
                        val remaining = dur - pos
                        when {
                            remaining < 3000L -> {
                                // Fade out at the end
                                val volume = (remaining.toFloat() / 3000f).coerceIn(0f, 1f)
                                controller.volume = volume
                            }
                            pos < 3000L -> {
                                // Fade in at the start
                                val volume = (pos.toFloat() / 3000f).coerceIn(0f, 1f)
                                controller.volume = volume
                            }
                            else -> {
                                // Normal volume
                                if (controller.volume < 1f) controller.volume = 1f
                            }
                        }
                    }
                }
                delay(100)
            }
        }
    }

    private fun stopProgressTracker() {
        progressJob?.cancel()
    }

    override fun onCleared() {
        super.onCleared()
        stopProgressTracker()
        controllerFuture?.let {
            MediaController.releaseFuture(it)
        }
    }
}

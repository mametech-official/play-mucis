package com.example.modernmusic.playback

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/** Kalıcı dinleme istatistikleri. */
object Stats {
    private var prefs: SharedPreferences? = null
    private val _playCounts = MutableStateFlow<Map<Long, Int>>(emptyMap())
    val playCounts: StateFlow<Map<Long, Int>> = _playCounts
    private val _totalMs = MutableStateFlow(0L)
    val totalMs: StateFlow<Long> = _totalMs
    private val _recentIds = MutableStateFlow<List<Long>>(emptyList())
    val recentIds: StateFlow<List<Long>> = _recentIds
    private var unsavedMs = 0L

    fun init(context: Context) {
        if (prefs != null) return
        val p = context.applicationContext.getSharedPreferences("music_stats", Context.MODE_PRIVATE)
        prefs = p
        _totalMs.value = p.getLong("total_ms", 0L)
        _recentIds.value = p.getString("recent", "").orEmpty()
            .split(",").mapNotNull { it.toLongOrNull() }
        _playCounts.value = p.getString("counts", "").orEmpty().split(",").mapNotNull {
            val parts = it.split(":")
            val id = parts.getOrNull(0)?.toLongOrNull()
            val count = parts.getOrNull(1)?.toIntOrNull()
            if (id != null && count != null) id to count else null
        }.toMap()
    }

    fun onSongStarted(id: Long) {
        _playCounts.value = _playCounts.value + (id to (_playCounts.value[id] ?: 0) + 1)
        _recentIds.value = (listOf(id) + _recentIds.value.filter { it != id }).take(30)
        save()
    }

    fun addListeningTime(ms: Long) {
        _totalMs.value += ms
        unsavedMs += ms
        if (unsavedMs >= 10_000L) save()
    }

    fun save() {
        unsavedMs = 0L
        prefs?.edit()
            ?.putLong("total_ms", _totalMs.value)
            ?.putString("recent", _recentIds.value.joinToString(","))
            ?.putString("counts", _playCounts.value.entries.joinToString(",") { "${it.key}:${it.value}" })
            ?.apply()
    }
}

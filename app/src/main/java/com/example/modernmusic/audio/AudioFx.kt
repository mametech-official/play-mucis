package com.example.modernmusic.audio

import android.content.Context
import android.content.SharedPreferences
import android.media.audiofx.BassBoost
import android.media.audiofx.Equalizer
import android.media.audiofx.LoudnessEnhancer
import android.media.audiofx.Virtualizer
import android.util.Log

/** Oynatıcının ses oturumuna bağlı ekolayzır. Ayarlar kalıcıdır. */
object AudioFx {
    private var equalizer: Equalizer? = null
    private var bassBoost: BassBoost? = null
    private var virtualizer: Virtualizer? = null
    private var loudness: LoudnessEnhancer? = null
    var leveling = false
        private set
    private var prefs: SharedPreferences? = null

    var isEnabled = false
        private set
    var preset = 0
        private set
    var bass = 0
        private set
    var surround = 0
        private set
    private var levels = IntArray(0)

    val presetNames = listOf("Normal", "Bass", "Rock", "Pop", "Caz", "Klasik", "Dans", "Hip-Hop", "Metal", "Vokal")

    // 10 noktalı eğriler (milibel); cihazın bant sayısına göre örneklenir.
    private val curves = arrayOf(
        intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
        intArrayOf(600, 500, 300, 100, 0, 0, 0, 0, 0, 0),
        intArrayOf(400, 200, 0, -100, -100, 0, 100, 300, 400, 300),
        intArrayOf(0, 100, 200, 300, 200, 0, -100, -100, 0, 0),
        intArrayOf(0, 0, 100, 200, 300, 200, 100, 0, 0, 0),
        intArrayOf(300, 200, 100, 0, 0, 0, 0, 0, 200, 300),
        intArrayOf(400, 300, 0, 100, 200, 300, 200, 100, 0, 0),
        intArrayOf(500, 400, 200, 100, 0, 0, -100, 0, 200, 300),
        intArrayOf(400, 200, 0, -200, -100, 0, 200, 300, 400, 400),
        intArrayOf(-200, -100, 0, 200, 400, 500, 300, 100, 0, -100)
    )

    fun init(context: Context) {
        if (prefs != null) return
        val p = context.applicationContext.getSharedPreferences("audio_fx", Context.MODE_PRIVATE)
        prefs = p
        isEnabled = p.getBoolean("enabled", false)
        preset = p.getInt("preset", 0)
        bass = p.getInt("bass", 0)
        leveling = p.getBoolean("leveling", false)
        surround = p.getInt("surround", 0)
        levels = p.getString("levels", "").orEmpty().split(",")
            .mapNotNull { it.toIntOrNull() }.toIntArray()
    }

    fun attach(sessionId: Int) {
        release()
        if (sessionId == 0) return
        try { equalizer = Equalizer(0, sessionId) } catch (e: Exception) { Log.e("AudioFx", "Equalizer: ${e.message}") }
        try { bassBoost = BassBoost(0, sessionId) } catch (e: Exception) { Log.e("AudioFx", "BassBoost: ${e.message}") }
        try { virtualizer = Virtualizer(0, sessionId) } catch (e: Exception) { Log.e("AudioFx", "Virtualizer: ${e.message}") }
        try { loudness = LoudnessEnhancer(sessionId) } catch (e: Exception) { Log.e("AudioFx", "Loudness: ${e.message}") }
        val count = bandCount()
        if (count > 0 && levels.size != count) levels = sample(preset, count)
        apply()
    }

    fun bandCount(): Int = try { equalizer?.numberOfBands?.toInt() ?: 0 } catch (_: Exception) { 0 }
    fun bandLevels(): List<Int> = levels.toList()
    fun minLevel(): Int = try { equalizer?.bandLevelRange?.get(0)?.toInt() ?: -1500 } catch (_: Exception) { -1500 }
    fun maxLevel(): Int = try { equalizer?.bandLevelRange?.get(1)?.toInt() ?: 1500 } catch (_: Exception) { 1500 }

    fun bandLabel(band: Int): String = try {
        val hz = (equalizer?.getCenterFreq(band.toShort()) ?: 0) / 1000
        if (hz >= 1000) "${hz / 1000} kHz" else "$hz Hz"
    } catch (_: Exception) { "" }

    fun updateEnabled(value: Boolean) { isEnabled = value; apply(); save() }

    fun applyPreset(index: Int) {
        preset = index.coerceIn(0, curves.lastIndex)
        levels = sample(preset, bandCount())
        apply(); save()
    }

    fun setBandLevel(band: Int, value: Int) {
        if (band !in levels.indices) return
        levels[band] = value
        apply(); save()
    }

    fun updateLeveling(value: Boolean) { leveling = value; apply(); save() }
    fun updateBass(value: Int) { bass = value; apply(); save() }
    fun updateSurround(value: Int) { surround = value; apply(); save() }

    private fun sample(index: Int, count: Int): IntArray {
        val curve = curves[index.coerceIn(0, curves.lastIndex)]
        return IntArray(count) { i ->
            curve[if (count <= 1) 0 else i * (curve.size - 1) / (count - 1)]
        }
    }

    private fun apply() {
        try {
            equalizer?.let { eq ->
                levels.forEachIndexed { i, level ->
                    // Bas ayarı alçak bantları da güçlendirir.
                    val hz = eq.getCenterFreq(i.toShort()) / 1000
                    val extra = if (hz < 120) bass * 2 / 5 else if (hz < 400) bass / 4 else 0
                    eq.setBandLevel(i.toShort(), (level + extra).coerceIn(minLevel(), maxLevel()).toShort())
                }
                eq.enabled = isEnabled
            }
            bassBoost?.let {
                if (bass > 0) it.setStrength(bass.toShort())
                it.enabled = isEnabled && bass > 0
            }
            virtualizer?.let {
                if (surround > 0) it.setStrength(surround.toShort())
                it.enabled = isEnabled && surround > 0
            }
            // Bass ve surround'un düşürdüğü sesi geri verir; ses eşitleme kısık yerleri yükseltir.
            loudness?.let {
                val compensation = if (isEnabled) bass * 2 / 5 + surround * 3 / 20 else 0
                val gain = (compensation + if (leveling) 600 else 0).coerceAtMost(1000)
                it.setTargetGain(gain)
                it.enabled = gain > 0
            }
        } catch (e: Exception) {
            Log.e("AudioFx", "apply: ${e.message}")
        }
    }

    private fun save() {
        prefs?.edit()
            ?.putBoolean("enabled", isEnabled)
            ?.putInt("preset", preset)
            ?.putInt("bass", bass)
            ?.putBoolean("leveling", leveling)
            ?.putInt("surround", surround)
            ?.putString("levels", levels.joinToString(","))
            ?.apply()
    }

    fun release() {
        try { equalizer?.release() } catch (_: Exception) {}
        try { bassBoost?.release() } catch (_: Exception) {}
        try { virtualizer?.release() } catch (_: Exception) {}
        try { loudness?.release() } catch (_: Exception) {}
        loudness = null
        equalizer = null
        bassBoost = null
        virtualizer = null
    }
}

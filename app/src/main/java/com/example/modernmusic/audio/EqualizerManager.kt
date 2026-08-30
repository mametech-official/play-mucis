package com.example.modernmusic.audio

import android.media.audiofx.*
import android.util.Log

class EqualizerManager {
    private var equalizer: Equalizer? = null
    private var bassBoost: BassBoost? = null
    private var virtualizer: Virtualizer? = null
    private var loudness: LoudnessEnhancer? = null

    private var _isEnabled = false
    val isEnabled get() = _isEnabled

    private var _currentPreset = 0
    val currentPreset get() = _currentPreset

    // Band levels stored as millibels (mB): range typically -1500 to 1500
    private val _bandLevels = IntArray(10) { 0 }
    val bandLevels: IntArray get() = _bandLevels.copyOf()

    val presetNames = listOf(
        "Normal", "Bass Boost", "Rock", "Pop", "Jazz",
        "Classical", "Dance", "Hip-Hop", "Metal", "Vokal Netleştirme (Clarity)"
    )

    // Each preset has 10 band values in millibels
    private val presets = arrayOf(
        intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 0, 0),            // Normal
        intArrayOf(600, 500, 300, 100, 0, 0, 0, 0, 0, 0),     // Bass Boost
        intArrayOf(400, 200, 0, -100, -100, 0, 100, 300, 400, 300),  // Rock
        intArrayOf(0, 100, 200, 300, 200, 0, -100, -100, 0, 0),      // Pop
        intArrayOf(0, 0, 100, 200, 300, 200, 100, 0, 0, 0),          // Jazz
        intArrayOf(300, 200, 100, 0, 0, 0, 0, 0, 200, 300),          // Classical
        intArrayOf(400, 300, 0, 100, 200, 300, 200, 100, 0, 0),      // Dance
        intArrayOf(500, 400, 200, 100, 0, 0, -100, 0, 200, 300),     // Hip-Hop
        intArrayOf(400, 200, 0, -200, -100, 0, 200, 300, 400, 400),  // Metal
        intArrayOf(-200, -100, 0, 200, 400, 500, 300, 100, 0, -100)  // Vokal Netleştirme (Bass cut, Mid boost)
    )

    private var dynamicsProcessing: android.media.audiofx.DynamicsProcessing? = null

    fun attach(audioSessionId: Int) {
        try {
            release()
            equalizer  = Equalizer(0, audioSessionId).apply { enabled = _isEnabled }
            bassBoost  = BassBoost(0, audioSessionId).apply { enabled = false }
            virtualizer = Virtualizer(0, audioSessionId).apply { enabled = false }
            loudness   = LoudnessEnhancer(audioSessionId).apply { enabled = false }
            
            // Limitör (Compressor) for DSP limiters
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.P) {
                try {
                    val config = android.media.audiofx.DynamicsProcessing.Config.Builder(
                        android.media.audiofx.DynamicsProcessing.VARIANT_FAVOR_FREQUENCY_RESOLUTION,
                        2, true, 10, true, 10, true, 10, true
                    ).build()
                    dynamicsProcessing = android.media.audiofx.DynamicsProcessing(0, audioSessionId, config).apply {
                        enabled = _isEnabled
                    }
                } catch (e: Exception) {
                    Log.e("EqManager", "DynamicsProcessing failed: ${e.message}")
                }
            }
            
            applyPreset(_currentPreset)
        } catch (e: Exception) {
            Log.e("EqManager", "attach failed: ${e.message}")
        }
    }

    fun setEnabled(enabled: Boolean) {
        _isEnabled = enabled
        equalizer?.enabled = enabled
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.P) {
            dynamicsProcessing?.enabled = enabled
        }
    }

    fun applyPreset(index: Int) {
        _currentPreset = index.coerceIn(0, presets.lastIndex)
        val levels = presets[_currentPreset]
        levels.forEachIndexed { i, level ->
            _bandLevels[i] = level
            try {
                equalizer?.setBandLevel(i.toShort(), level.toShort())
            } catch (_: Exception) {}
        }
    }

    fun setBandLevel(band: Int, levelMb: Int) {
        _bandLevels[band] = levelMb
        try {
            equalizer?.setBandLevel(band.toShort(), levelMb.toShort())
        } catch (_: Exception) {}
    }

    fun setBassBoost(strength: Int) {
        try {
            if (strength > 0) {
                bassBoost?.setStrength(strength.toShort())
                bassBoost?.enabled = true
            } else {
                bassBoost?.enabled = false
            }
        } catch (_: Exception) {}
    }

    fun setVirtualizer(strength: Int) {
        try {
            if (strength > 0) {
                virtualizer?.setStrength(strength.toShort())
                virtualizer?.enabled = true
            } else {
                virtualizer?.enabled = false
            }
        } catch (_: Exception) {}
    }

    fun setLoudnessGain(gainMb: Int) {
        try {
            if (gainMb > 0) {
                loudness?.setTargetGain(gainMb)
                loudness?.enabled = true
            } else {
                loudness?.enabled = false
            }
        } catch (_: Exception) {}
    }

    fun getBandFrequencyLabel(band: Int): String {
        val eq = equalizer ?: return ""
        return try {
            val hz = eq.getCenterFreq(band.toShort()) / 1000
            if (hz >= 1000) "${hz / 1000}kHz" else "${hz}Hz"
        } catch (_: Exception) { "" }
    }

    fun getMinBandLevel(): Int = try { equalizer?.bandLevelRange?.get(0)?.toInt() ?: -1500 } catch (_: Exception) { -1500 }
    fun getMaxBandLevel(): Int = try { equalizer?.bandLevelRange?.get(1)?.toInt() ?: 1500 }  catch (_: Exception) { 1500 }

    fun release() {
        try { equalizer?.release() }   catch (_: Exception) {}
        try { bassBoost?.release() }   catch (_: Exception) {}
        try { virtualizer?.release() } catch (_: Exception) {}
        try { loudness?.release() }    catch (_: Exception) {}
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.P) {
            try { dynamicsProcessing?.release() } catch (_: Exception) {}
        }
        equalizer   = null
        bassBoost   = null
        virtualizer = null
        loudness    = null
        dynamicsProcessing = null
    }
}

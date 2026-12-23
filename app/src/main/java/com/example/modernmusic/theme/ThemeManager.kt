package com.example.modernmusic.theme

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import android.content.Context
import android.content.SharedPreferences
import androidx.compose.ui.graphics.Color
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class AppTheme(val displayName: String) {
    PREMIUM_DARK("Premium Dark"),
    AMOLED_BLACK("Pure AMOLED Black"),
    MIDNIGHT_BLUE("Midnight Blue"),
    NEON_CYBERPUNK("Neon Cyberpunk"),
    SUNSET_GLOW("Sunset Glow"),
    BUZUL_BEYAZI("Buzul Beyazı"),
    MATTE_EMERALD("Matte Emerald"),
    PASTEL_MOR("Pastel Mor")
}

enum class BackgroundStyle {
    SOLID, GRADIENT_LINEAR, GRADIENT_RADIAL, GLOW, MESH
}

enum class CardStyle {
    FLAT, GLASSMORPHIC, NEON_BORDER
}

enum class PlayerStyle(val displayName: String) {
    DEFAULT("Varsayılan"),
    MODERN_VINYL("Modern vinil"),
    CLASSIC_VINYL("Klasik vinil"),
    CD("CD"),
    CASSETTE("Kaset")
}

data class ThemeColors(
    val background: Color,
    val surface: Color,
    val card: Color,
    val border: Color,
    val primary: Color,
    val secondary: Color,
    val accent: Color,
    val backgroundStyle: BackgroundStyle = BackgroundStyle.SOLID,
    val cardStyle: CardStyle = CardStyle.FLAT,
    val glowEnabled: Boolean = false
)

object ThemeManager {
    /** Compose durumu: açık temada yazı renkleri kendiliğinden güncellenir. */
    var isLight by mutableStateOf(false)
        private set

    private val _currentTheme = MutableStateFlow(AppTheme.PREMIUM_DARK)
    val currentTheme: StateFlow<AppTheme> = _currentTheme.asStateFlow()

    private val _currentPlayerStyle = MutableStateFlow(PlayerStyle.DEFAULT)
    val currentPlayerStyle: StateFlow<PlayerStyle> = _currentPlayerStyle.asStateFlow()

    fun setTheme(theme: AppTheme) {
        _currentTheme.value = theme
        isLight = theme == AppTheme.BUZUL_BEYAZI
    }
    
    fun setPlayerStyle(style: PlayerStyle) {
        _currentPlayerStyle.value = style
    }

    fun saveTheme(prefs: SharedPreferences, theme: AppTheme) {
        prefs.edit().putString("app_theme", theme.name).apply()
    }
    
    fun savePlayerStyle(prefs: SharedPreferences, style: PlayerStyle) {
        prefs.edit().putString("player_style", style.name).apply()
    }

    fun loadTheme(prefs: SharedPreferences) {
        val saved = prefs.getString("app_theme", AppTheme.PREMIUM_DARK.name)
        _currentTheme.value = AppTheme.values().find { it.name == saved } ?: AppTheme.PREMIUM_DARK
        isLight = _currentTheme.value == AppTheme.BUZUL_BEYAZI
        
        val savedStyle = prefs.getString("player_style", PlayerStyle.DEFAULT.name)
        _currentPlayerStyle.value = PlayerStyle.values().find { it.name == savedStyle } ?: PlayerStyle.DEFAULT
    }

    fun getColors(theme: AppTheme): ThemeColors = when (theme) {
        AppTheme.PREMIUM_DARK -> ThemeColors(
            background = Color(0xFF141419),
            surface    = Color(0xFF1E1E26),
            card       = Color(0xFF23232D),
            border     = Color(0xFF323242),
            primary    = Color(0xFF6B48FF),
            secondary  = Color(0xFFFF4874),
            accent     = Color(0xFF488DFF),
            backgroundStyle = BackgroundStyle.GLOW,
            cardStyle = CardStyle.GLASSMORPHIC,
            glowEnabled = true
        )
        AppTheme.AMOLED_BLACK -> ThemeColors(
            background = Color(0xFF000000),
            surface    = Color(0xFF0A0A0A),
            card       = Color(0xFF121212),
            border     = Color(0xFF222222),
            primary    = Color(0xFFFFFFFF),
            secondary  = Color(0xFFAAAAAA),
            accent     = Color(0xFFFFFFFF),
            backgroundStyle = BackgroundStyle.SOLID,
            cardStyle = CardStyle.FLAT,
            glowEnabled = false
        )
        AppTheme.MIDNIGHT_BLUE -> ThemeColors(
            background = Color(0xFF0A0F1A),
            surface    = Color(0xFF111827),
            card       = Color(0xFF1F2937),
            border     = Color(0xFF374151),
            primary    = Color(0xFF3B82F6),
            secondary  = Color(0xFF60A5FA),
            accent     = Color(0xFF93C5FD),
            backgroundStyle = BackgroundStyle.GLOW,
            cardStyle = CardStyle.GLASSMORPHIC,
            glowEnabled = true
        )
        AppTheme.NEON_CYBERPUNK -> ThemeColors(
            background = Color(0xFF0D0221),
            surface    = Color(0xFF170438),
            card       = Color(0xFF260B5B),
            border     = Color(0xFF431692),
            primary    = Color(0xFF00FFFF),
            secondary  = Color(0xFFFF00FF),
            accent     = Color(0xFF00FF9D),
            backgroundStyle = BackgroundStyle.MESH,
            cardStyle = CardStyle.NEON_BORDER,
            glowEnabled = true
        )
        AppTheme.SUNSET_GLOW -> ThemeColors(
            background = Color(0xFF1A0B14),
            surface    = Color(0xFF291220),
            card       = Color(0xFF3D1B2F),
            border     = Color(0xFF5C2946),
            primary    = Color(0xFFFF7E67),
            secondary  = Color(0xFFFFC371),
            accent     = Color(0xFFF953C6),
            backgroundStyle = BackgroundStyle.GRADIENT_LINEAR,
            cardStyle = CardStyle.GLASSMORPHIC,
            glowEnabled = true
        )
        AppTheme.BUZUL_BEYAZI -> ThemeColors(
            background = Color(0xFFF8FAFC),
            surface    = Color(0xFFF1F5F9),
            card       = Color(0xFFE2E8F0),
            border     = Color(0xFFCBD5E1),
            primary    = Color(0xFF0F172A),
            secondary  = Color(0xFF334155),
            accent     = Color(0xFF3B82F6),
            backgroundStyle = BackgroundStyle.SOLID,
            cardStyle = CardStyle.FLAT,
            glowEnabled = false
        )
        AppTheme.MATTE_EMERALD -> ThemeColors(
            background = Color(0xFF061411),
            surface    = Color(0xFF0B211C),
            card       = Color(0xFF11352D),
            border     = Color(0xFF1B4E43),
            primary    = Color(0xFF10B981),
            secondary  = Color(0xFF34D399),
            accent     = Color(0xFF6EE7B7),
            backgroundStyle = BackgroundStyle.GRADIENT_RADIAL,
            cardStyle = CardStyle.FLAT,
            glowEnabled = false
        )
        AppTheme.PASTEL_MOR -> ThemeColors(
            background = Color(0xFF171321),
            surface    = Color(0xFF221C31),
            card       = Color(0xFF312845),
            border     = Color(0xFF473A60),
            primary    = Color(0xFFA78BFA),
            secondary  = Color(0xFFC4B5FD),
            accent     = Color(0xFFDDD6FE),
            backgroundStyle = BackgroundStyle.GRADIENT_LINEAR,
            cardStyle = CardStyle.GLASSMORPHIC,
            glowEnabled = true
        )
    }
}

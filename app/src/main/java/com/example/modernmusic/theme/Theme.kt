package com.example.modernmusic.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

@Composable
fun ModernMusicTheme(content: @Composable () -> Unit) {
    val appTheme by ThemeManager.currentTheme.collectAsState()
    val tc = ThemeManager.getColors(appTheme)

    val colorScheme = darkColorScheme(
        primary            = tc.primary,
        onPrimary          = TextPrimary,
        primaryContainer   = tc.primary.copy(alpha = 0.25f),
        secondary          = tc.secondary,
        onSecondary        = tc.background,
        background         = tc.background,
        onBackground       = TextPrimary,
        surface            = tc.surface,
        onSurface          = TextPrimary,
        surfaceVariant     = tc.card,
        onSurfaceVariant   = TextSecondary,
        outline            = tc.border
    )

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor     = tc.background.toArgb()
            window.navigationBarColor = tc.background.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars     = false
            WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = false
        }
    }

    MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}

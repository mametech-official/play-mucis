package com.example.modernmusic.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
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

    val base = if (ThemeManager.isLight) lightColorScheme() else darkColorScheme()
    val colorScheme = base.copy(
        primary            = tc.primary,
        onPrimary          = contentOn(tc.primary),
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
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars     = ThemeManager.isLight
            WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = ThemeManager.isLight
        }
    }

    MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}

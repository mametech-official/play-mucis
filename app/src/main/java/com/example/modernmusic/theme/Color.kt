package com.example.modernmusic.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance

// ─── COMMON ────────────────────────────────────────────────────────────────
val HeartRed      = Color(0xFFEF4444)
val TextPrimary: Color get() = if (ThemeManager.isLight) Color(0xFF0F172A) else Color(0xFFF8FAFC)
val TextSecondary: Color get() = if (ThemeManager.isLight) Color(0xFF475569) else Color(0xFF94A3B8)
val TextMuted: Color get() = Color(0xFF64748B)

/** Verilen zemin üzerinde okunacak yazı/ikon rengi. */
fun contentOn(background: Color): Color =
    if (background.luminance() > 0.45f) Color(0xFF0F172A) else Color.White

// ─── THEME 1: NEON ORANGE (Default / Google Play Music) ───────────────────
val NeonOrange      = Color(0xFFFF5722)
val NeonOrangeDark  = Color(0xFFE64A19)
val NeonOrangeLight = Color(0xFFFF8A65)
val CyberViolet     = Color(0xFF8B5CF6)
val CyberCyan       = Color(0xFF06D6A0)
val DarkBg          = Color(0xFF0B0B10)
val DarkSurface     = Color(0xFF13131D)
val DarkCard        = Color(0xFF1D1D2B)
val DarkCardHover   = Color(0xFF28283C)
val DarkBorder      = Color(0xFF2D2D44)
val WaveformActive  = Color(0xFFFF5722)
val WaveformInactive= Color(0xFF334155)

// ─── THEME 2: AMOLED Pure Black ────────────────────────────────────────────
val AmoledBg        = Color(0xFF000000)
val AmoledSurface   = Color(0xFF0A0A0A)
val AmoledCard      = Color(0xFF111111)
val AmoledBorder    = Color(0xFF222222)
val AmoledAccent    = Color(0xFFFFFFFF)
val AmoledSecondary = Color(0xFF888888)

// ─── THEME 3: CYBERPUNK NEON ───────────────────────────────────────────────
val CyberpunkBg       = Color(0xFF050510)
val CyberpunkSurface  = Color(0xFF0D0D25)
val CyberpunkCard     = Color(0xFF151530)
val CyberpunkBorder   = Color(0xFF2A2A6A)
val CyberpunkPrimary  = Color(0xFFFF006E)
val CyberpunkSecond   = Color(0xFF00F5FF)
val CyberpunkAccent   = Color(0xFFADFF2F)

// ─── THEME 4: RETRO VAPORWAVE ──────────────────────────────────────────────
val VaporBg       = Color(0xFF1A0533)
val VaporSurface  = Color(0xFF270845)
val VaporCard     = Color(0xFF331059)
val VaporBorder   = Color(0xFF6B21A8)
val VaporPrimary  = Color(0xFFFF71CE)
val VaporSecond   = Color(0xFF05D9E8)
val VaporAccent   = Color(0xFFFFD166)

// ─── THEME 5: PASTEL ROSE ─────────────────────────────────────────────────
val PastelBg      = Color(0xFF1C1016)
val PastelSurface = Color(0xFF2A1820)
val PastelCard    = Color(0xFF38212C)
val PastelBorder  = Color(0xFF5C3347)
val PastelPrimary = Color(0xFFFF8FAB)
val PastelSecond  = Color(0xFFF4BFDB)
val PastelAccent  = Color(0xFFFFB347)

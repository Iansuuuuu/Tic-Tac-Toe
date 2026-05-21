package com.example.tictactoe

import androidx.compose.ui.graphics.Color

data class CustomThemePalette(
    val background: Color,
    val surface: Color,
    val strokeColor: Color,
    val xColor: Color,
    val oColor: Color,
    val xGlow: Color,
    val oGlow: Color,
    val highlightColor: Color,
    val panelBg: Color
)

object TicTacToeThemes {
    fun getPalette(theme: GameTheme): CustomThemePalette {
        return when (theme) {
            GameTheme.ELEGANT_DARK -> CustomThemePalette(
                background = Color(0xFF1C1B1F),
                surface = Color(0xFF2B2930),
                strokeColor = Color(0xFF49454F),
                xColor = Color(0xFFD0BCFF),
                oColor = Color(0xFFEFB8C8),
                xGlow = Color(0x33D0BCFF),
                oGlow = Color(0x33EFB8C8),
                highlightColor = Color(0xFFD0BCFF),
                panelBg = Color(0xFF49454F)
            )
            GameTheme.CYBER_NEON -> CustomThemePalette(
                background = Color(0xFF0F0F1A),
                surface = Color(0xFF16152B),
                strokeColor = Color(0xFF322863),
                xColor = Color(0xFF00FFCC),
                oColor = Color(0xFFFF2A85),
                xGlow = Color(0x3300FFCC),
                oGlow = Color(0x33FF2A85),
                highlightColor = Color(0xFF8B5CF6),
                panelBg = Color(0xFF1E1C3D)
            )
            GameTheme.RETRO_ARCADE -> CustomThemePalette(
                background = Color(0xFF050B05),
                surface = Color(0xFF0E1A0F),
                strokeColor = Color(0xFF224422),
                xColor = Color(0xFF39FF14), // Neon green
                oColor = Color(0xFFFFB000), // Amber
                xGlow = Color(0x3339FF14),
                oGlow = Color(0x33FFB000),
                highlightColor = Color(0xFF00C853),
                panelBg = Color(0xFF152A17)
            )
            GameTheme.EMERALD_OASIS -> CustomThemePalette(
                background = Color(0xFF04190E),
                surface = Color(0xFF0B2D1C),
                strokeColor = Color(0xFF1A4C32),
                xColor = Color(0xFFFFD700), // Gold
                oColor = Color(0xFF00E5FF), // Cyan
                xGlow = Color(0x33FFD700),
                oGlow = Color(0x3300E5FF),
                highlightColor = Color(0xFF4CAF50),
                panelBg = Color(0xFF113D26)
            )
            GameTheme.CLASSIC_SLATE -> CustomThemePalette(
                background = Color(0xFF111827), // Slate-900
                surface = Color(0xFF1F2937), // Slate-800
                strokeColor = Color(0xFF374151), // Slate-700
                xColor = Color(0xFF3B82F6), // Blue-500
                oColor = Color(0xFFEF4444), // Red-500
                xGlow = Color(0x333B82F6),
                oGlow = Color(0x33EF4444),
                highlightColor = Color(0xFF6366F1), // Indigo-500
                panelBg = Color(0xFF1F2937)
            )
        }
    }
}

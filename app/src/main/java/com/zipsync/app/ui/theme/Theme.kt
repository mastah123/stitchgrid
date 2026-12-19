package com.zipsync.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.zipsync.app.model.ThemeMode

/** The app's own palette: near-black surfaces with a soft periwinkle accent, and a matching light version. */
@Composable
fun ZipSyncTheme(mode: ThemeMode = ThemeMode.SYSTEM, content: @Composable () -> Unit) {
    val dark = mode.isDark(isSystemInDarkTheme())
    MaterialTheme(colorScheme = if (dark) Palette.dark else Palette.light, content = content)
}

@Composable
fun isDarkTheme(mode: ThemeMode): Boolean = mode.isDark(isSystemInDarkTheme())

private object Palette {
    val dark: ColorScheme = darkColorScheme(
        primary = Color(0xFFAAB4FF),
        onPrimary = Color(0xFF14194F),
        primaryContainer = Color(0xFF2B3470),
        onPrimaryContainer = Color(0xFFDDE1FF),
        secondary = Color(0xFFC1C5EC),
        onSecondary = Color(0xFF2A2E4A),
        secondaryContainer = Color(0xFF2A2D45),
        onSecondaryContainer = Color(0xFFDFE0FF),
        tertiary = Color(0xFFE6B9E0),
        onTertiary = Color(0xFF45243F),
        background = Color(0xFF121318),
        onBackground = Color(0xFFE4E2EA),
        surface = Color(0xFF121318),
        onSurface = Color(0xFFE4E2EA),
        surfaceVariant = Color(0xFF2A2C36),
        onSurfaceVariant = Color(0xFFC6C7D3),
        surfaceDim = Color(0xFF0E0F13),
        surfaceBright = Color(0xFF34363F),
        surfaceContainerLowest = Color(0xFF0D0E12),
        surfaceContainerLow = Color(0xFF181A20),
        surfaceContainer = Color(0xFF1D1F26),
        surfaceContainerHigh = Color(0xFF252831),
        surfaceContainerHighest = Color(0xFF2C2F3A),
        outline = Color(0xFF8F91A0),
        outlineVariant = Color(0xFF3A3C48),
    )

    val light: ColorScheme = lightColorScheme(
        primary = Color(0xFF445E91),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFD8E2FF),
        onPrimaryContainer = Color(0xFF001A41),
        secondary = Color(0xFF575E71),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFDBE2F9),
        onSecondaryContainer = Color(0xFF141B2C),
        tertiary = Color(0xFF715573),
        onTertiary = Color.White,
        background = Color(0xFFF9F9FF),
        onBackground = Color(0xFF191B20),
        surface = Color(0xFFF9F9FF),
        onSurface = Color(0xFF191B20),
        surfaceVariant = Color(0xFFE0E2EC),
        onSurfaceVariant = Color(0xFF44474F),
        surfaceDim = Color(0xFFD9D9E0),
        surfaceBright = Color(0xFFF9F9FF),
        surfaceContainerLowest = Color.White,
        surfaceContainerLow = Color(0xFFF3F3FA),
        surfaceContainer = Color(0xFFEDEDF4),
        surfaceContainerHigh = Color(0xFFE7E8EE),
        surfaceContainerHighest = Color(0xFFE2E2E9),
        outline = Color(0xFF74777F),
        outlineVariant = Color(0xFFC4C6D0),
    )
}

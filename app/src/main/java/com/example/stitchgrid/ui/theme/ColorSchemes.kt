package com.example.stitchgrid.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

// Soft, warm palette: ink, cream, butter yellow, blush pink, mint and sky blue.
private val Ink = Color(0xFF111111)
private val Cream = Color(0xFFF7F3EF)
private val Butter = Color(0xFFFFE59A)
private val Blush = Color(0xFFFFB5C1)
private val Mint = Color(0xFFB7E1D1)
private val Sky = Color(0xFFA9D3FF)

internal val LightColorScheme = lightColorScheme(
    primary = Ink,
    onPrimary = Cream,
    primaryContainer = Butter,
    onPrimaryContainer = Ink,
    secondary = Color(0xFF3F6B5B),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Mint,
    onSecondaryContainer = Color(0xFF0E2A20),
    tertiary = Color(0xFF9A3B52),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Blush,
    onTertiaryContainer = Color(0xFF3A0A18),
    background = Cream,
    onBackground = Ink,
    surface = Cream,
    onSurface = Ink,
    surfaceVariant = Color(0xFFEDE6DE),
    onSurfaceVariant = Color(0xFF4A453F),
    surfaceTint = Ink,
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFFBF8F5),
    surfaceContainer = Color(0xFFF2ECE5),
    surfaceContainerHigh = Color(0xFFEDE6DE),
    surfaceContainerHighest = Color(0xFFE6DED5),
    outline = Color(0xFF8A837A),
    outlineVariant = Color(0xFFD9D1C7),
    inversePrimary = Butter,
    error = Color(0xFFC8374F),
)

internal val DarkColorScheme = darkColorScheme(
    primary = Butter,
    onPrimary = Ink,
    primaryContainer = Color(0xFF4D4118),
    onPrimaryContainer = Butter,
    secondary = Mint,
    onSecondary = Color(0xFF0E2A20),
    secondaryContainer = Color(0xFF2B4A3E),
    onSecondaryContainer = Mint,
    tertiary = Blush,
    onTertiary = Color(0xFF3A0A18),
    tertiaryContainer = Color(0xFF5A2432),
    onTertiaryContainer = Blush,
    background = Color(0xFF151311),
    onBackground = Cream,
    surface = Color(0xFF151311),
    onSurface = Cream,
    surfaceVariant = Color(0xFF2B2825),
    onSurfaceVariant = Color(0xFFCFC8BF),
    surfaceTint = Butter,
    surfaceContainerLowest = Color(0xFF0F0E0C),
    surfaceContainerLow = Color(0xFF1B1916),
    surfaceContainer = Color(0xFF211F1C),
    surfaceContainerHigh = Color(0xFF2B2825),
    surfaceContainerHighest = Color(0xFF36332F),
    outline = Color(0xFF9A938A),
    outlineVariant = Color(0xFF4A453F),
    inversePrimary = Ink,
    error = Color(0xFFFF9AAA),
)

/** The sky blue is kept for highlights such as the selection frame. */
val SkyHighlight = Sky

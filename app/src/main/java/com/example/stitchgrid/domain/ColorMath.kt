package com.example.stitchgrid.domain

import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

private const val OPAQUE = -0x1000000 // 0xFF000000

private fun isHexDigit(c: Char): Boolean = c in '0'..'9' || c in 'a'..'f' || c in 'A'..'F'

/** Pure color helpers shared by the picker, the thread palettes and the canvas. */
object ColorMath {

    /** Parses "RRGGBB" (with an optional leading #) into an opaque ARGB int, or null if invalid. */
    fun parseHex(text: String): Int? {
        val digits = text.trim().removePrefix("#")
        if (digits.length != 6 || !digits.all { isHexDigit(it) }) return null
        return OPAQUE or digits.toInt(16)
    }

    /** Formats the color as "RRGGBB" in upper case, without alpha. */
    fun toHex(argb: Int): String = "%06X".format(argb and 0xFFFFFF)

    /** [h] is in degrees (0..360), [s] and [v] are 0..1. The result is opaque. */
    fun hsvToArgb(h: Float, s: Float, v: Float): Int {
        val hue = ((h % 360f) + 360f) % 360f
        val sat = s.coerceIn(0f, 1f)
        val value = v.coerceIn(0f, 1f)
        val c = value * sat
        val x = c * (1f - abs((hue / 60f) % 2f - 1f))
        val m = value - c
        val r: Float
        val g: Float
        val b: Float
        when {
            hue < 60f -> { r = c; g = x; b = 0f }
            hue < 120f -> { r = x; g = c; b = 0f }
            hue < 180f -> { r = 0f; g = c; b = x }
            hue < 240f -> { r = 0f; g = x; b = c }
            hue < 300f -> { r = x; g = 0f; b = c }
            else -> { r = c; g = 0f; b = x }
        }
        return OPAQUE or (channel(r + m) shl 16) or (channel(g + m) shl 8) or channel(b + m)
    }

    /** Returns [hue in degrees, saturation 0..1, value 0..1]. */
    fun argbToHsv(argb: Int): FloatArray {
        val r = ((argb shr 16) and 0xFF) / 255f
        val g = ((argb shr 8) and 0xFF) / 255f
        val b = (argb and 0xFF) / 255f
        val maxC = max(r, max(g, b))
        val minC = min(r, min(g, b))
        val delta = maxC - minC
        val hue = when {
            delta == 0f -> 0f
            maxC == r -> 60f * (((g - b) / delta) % 6f)
            maxC == g -> 60f * (((b - r) / delta) + 2f)
            else -> 60f * (((r - g) / delta) + 4f)
        }
        val h = if (hue < 0f) hue + 360f else hue
        val s = if (maxC == 0f) 0f else delta / maxC
        return floatArrayOf(h, s, maxC)
    }

    /** True when dark text is the readable choice on top of this color. */
    fun isLight(argb: Int): Boolean {
        val r = (argb shr 16) and 0xFF
        val g = (argb shr 8) and 0xFF
        val b = argb and 0xFF
        return (299 * r + 587 * g + 114 * b) / 1000 >= 128
    }

    private fun channel(f: Float): Int = (f * 255f + 0.5f).toInt().coerceIn(0, 255)
}

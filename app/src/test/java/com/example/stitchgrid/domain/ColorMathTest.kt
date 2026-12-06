package com.example.stitchgrid.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ColorMathTest {

    private fun assertColorsClose(expected: Int, actual: Int) {
        for (shift in listOf(16, 8, 0)) {
            val e = (expected shr shift) and 0xFF
            val a = (actual shr shift) and 0xFF
            assertTrue("channel at shift $shift: expected $e but was $a", kotlin.math.abs(e - a) <= 1)
        }
    }

    @Test
    fun `parses hex with and without a hash`() {
        assertEquals(0xFFFF0000.toInt(), ColorMath.parseHex("FF0000"))
        assertEquals(0xFF00FF00.toInt(), ColorMath.parseHex("#00ff00"))
        assertEquals(0xFF0A0B0C.toInt(), ColorMath.parseHex(" 0A0B0C "))
    }

    @Test
    fun `rejects invalid hex`() {
        listOf("", "12345", "1234567", "GGGGGG", "+12345", "-12345", "12 456").forEach {
            assertNull("'$it' should be rejected", ColorMath.parseHex(it))
        }
    }

    @Test
    fun `formats hex in upper case without alpha`() {
        assertEquals("0A0B0C", ColorMath.toHex(0xFF0A0B0C.toInt()))
        assertEquals("00000F", ColorMath.toHex(0xFF00000F.toInt()))
    }

    @Test
    fun `converts primary colors from hsv`() {
        assertEquals(0xFFFF0000.toInt(), ColorMath.hsvToArgb(0f, 1f, 1f))
        assertEquals(0xFF00FF00.toInt(), ColorMath.hsvToArgb(120f, 1f, 1f))
        assertEquals(0xFF0000FF.toInt(), ColorMath.hsvToArgb(240f, 1f, 1f))
        assertEquals(0xFFFFFFFF.toInt(), ColorMath.hsvToArgb(0f, 0f, 1f))
        assertEquals(0xFF000000.toInt(), ColorMath.hsvToArgb(0f, 0f, 0f))
    }

    @Test
    fun `hue wraps around`() {
        assertEquals(ColorMath.hsvToArgb(0f, 1f, 1f), ColorMath.hsvToArgb(360f, 1f, 1f))
        assertEquals(ColorMath.hsvToArgb(350f, 1f, 1f), ColorMath.hsvToArgb(-10f, 1f, 1f))
    }

    @Test
    fun `converts primary colors to hsv`() {
        assertEquals(listOf(0f, 1f, 1f), ColorMath.argbToHsv(0xFFFF0000.toInt()).toList())
        assertEquals(listOf(120f, 1f, 1f), ColorMath.argbToHsv(0xFF00FF00.toInt()).toList())
        assertEquals(listOf(240f, 1f, 1f), ColorMath.argbToHsv(0xFF0000FF.toInt()).toList())
        assertEquals(listOf(0f, 0f, 0f), ColorMath.argbToHsv(0xFF000000.toInt()).toList())
    }

    @Test
    fun `hsv round trip stays within one step per channel`() {
        listOf(0xFF3366CC.toInt(), 0xFFC72B3B.toInt(), 0xFF808080.toInt(), 0xFFFFC840.toInt()).forEach { color ->
            val hsv = ColorMath.argbToHsv(color)
            assertColorsClose(color, ColorMath.hsvToArgb(hsv[0], hsv[1], hsv[2]))
        }
    }

    @Test
    fun `picks dark text on light colors and light text on dark colors`() {
        assertTrue(ColorMath.isLight(0xFFFFFFFF.toInt()))
        assertTrue(ColorMath.isLight(0xFFFFFF00.toInt()))
        assertFalse(ColorMath.isLight(0xFF000000.toInt()))
        assertFalse(ColorMath.isLight(0xFF0000FF.toInt()))
    }
}

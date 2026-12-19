package com.example.stitchgrid.domain.imaging

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class QuantizeTest {

    private fun opaque(r: Int, g: Int, b: Int) = (0xFF shl 24) or (r shl 16) or (g shl 8) or b

    @Test
    fun `few colors are kept exactly`() {
        val red = opaque(255, 0, 0)
        val blue = opaque(0, 0, 255)
        assertEquals(setOf(red, blue), MedianCut.palette(intArrayOf(red, blue, red), 5).toSet())
    }

    @Test
    fun `median cut never returns more than asked`() {
        val colors = IntArray(200) { opaque(it, 255 - it, (it * 7) % 256) }
        assertEquals(8, MedianCut.palette(colors, 8).size)
    }

    @Test
    fun `median cut separates clearly different groups`() {
        val dark = IntArray(50) { opaque(10 + it % 5, 10, 10) }
        val light = IntArray(50) { opaque(240, 240 + it % 5, 240) }
        val result = MedianCut.palette(dark + light, 2)
        assertEquals(2, result.size)
        assertTrue(result.any { ((it shr 16) and 0xFF) < 40 })
        assertTrue(result.any { ((it shr 16) and 0xFF) > 200 })
    }

    @Test
    fun `no colors or no room gives an empty palette`() {
        assertTrue(MedianCut.palette(IntArray(0), 4).isEmpty())
        assertTrue(MedianCut.palette(intArrayOf(1), 0).isEmpty())
    }

    @Test
    fun `lab distance is zero for the same color and larger for different ones`() {
        val a = ColorDistance.toLab(opaque(10, 20, 30))
        assertEquals(0.0, ColorDistance.distance(a, a), 1e-9)
        val white = ColorDistance.toLab(opaque(255, 255, 255))
        val black = ColorDistance.toLab(opaque(0, 0, 0))
        assertEquals(100.0, ColorDistance.distance(white, black), 0.5)
        val darkRed = ColorDistance.toLab(opaque(200, 0, 0))
        val red = ColorDistance.toLab(opaque(255, 0, 0))
        assertTrue(ColorDistance.distance(darkRed, red) < ColorDistance.distance(darkRed, ColorDistance.toLab(opaque(0, 0, 255))))
    }

    @Test
    fun `nearest index of an empty palette is minus one`() {
        assertEquals(-1, ColorDistance.nearestIndex(ColorDistance.toLab(0), emptyList()))
    }
}

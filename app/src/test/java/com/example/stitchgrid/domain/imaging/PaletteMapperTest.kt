package com.example.stitchgrid.domain.imaging

import com.example.stitchgrid.domain.ThreadColor
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PaletteMapperTest {

    private fun opaque(r: Int, g: Int, b: Int) = (0xFF shl 24) or (r shl 16) or (g shl 8) or b
    private val black = opaque(0, 0, 0)
    private val white = opaque(255, 255, 255)

    @Test
    fun `each pixel gets its nearest color`() {
        val img = RgbaImage(3, 1, intArrayOf(opaque(10, 10, 10), opaque(250, 240, 245), opaque(30, 30, 30)))
        val out = PaletteMapper.map(img, intArrayOf(black, white), dither = false, skip = BooleanArray(3))
        assertArrayEquals(shortArrayOf(1, 2, 1), out)
    }

    @Test
    fun `skipped pixels stay empty`() {
        val img = RgbaImage(2, 1, intArrayOf(black, black))
        val out = PaletteMapper.map(img, intArrayOf(black), false, booleanArrayOf(false, true))
        assertArrayEquals(shortArrayOf(1, 0), out)
    }

    @Test
    fun `an empty palette gives no stitches`() {
        val img = RgbaImage(1, 1, intArrayOf(black))
        assertArrayEquals(shortArrayOf(0), PaletteMapper.map(img, IntArray(0), true, BooleanArray(1)))
    }

    @Test
    fun `dithering mixes two colors for a mid gray`() {
        val gray = opaque(128, 128, 128)
        val img = RgbaImage(8, 8, IntArray(64) { gray })
        val out = PaletteMapper.map(img, intArrayOf(black, white), dither = true, skip = BooleanArray(64))
        val whites = out.count { it.toInt() == 2 }
        assertTrue("whites=$whites", whites in 20..44)
        val plain = PaletteMapper.map(img, intArrayOf(black, white), dither = false, skip = BooleanArray(64))
        assertEquals(1, plain.map { it.toInt() }.toSet().size)
    }

    @Test
    fun `dithering keeps flat areas of a palette color flat`() {
        val img = RgbaImage(4, 4, IntArray(16) { white })
        val out = PaletteMapper.map(img, intArrayOf(black, white), true, BooleanArray(16))
        assertTrue(out.all { it.toInt() == 2 })
    }

    @Test
    fun `thread matcher picks the nearest thread and drops repeats`() {
        val threads = listOf(
            ThreadColor("DMC", "310", "Black", opaque(0, 0, 0)),
            ThreadColor("DMC", "B5200", "Snow White", opaque(255, 255, 255)),
            ThreadColor("DMC", "666", "Red", opaque(227, 29, 66)),
        )
        assertEquals("666", ThreadMatcher.nearest(opaque(240, 20, 60), threads)!!.code)
        val snapped = ThreadMatcher.snap(listOf(opaque(5, 5, 5), opaque(10, 0, 0), opaque(250, 250, 250)), threads)
        assertEquals(listOf("310", "B5200"), snapped.map { it.code })
        assertTrue(ThreadMatcher.snap(listOf(1), emptyList()).isEmpty())
    }
}

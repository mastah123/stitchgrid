package com.example.stitchgrid.domain.imaging

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class KnotChartReaderTest {

    private val purple = 0xFFCCC8FF.toInt()
    private val white = 0xFFFFFFFF.toInt()
    private val gray = 0xFFDDDDDD.toInt()
    private val outline = 0xFF222222.toInt()

    /** Draws oval knots with dark outlines and a diagonal arrow at the given (slot, row) places. */
    private fun picture(knots: List<Triple<Int, Int, Int>>, width: Int = 300, height: Int = 260): RgbaImage {
        val pixels = IntArray(width * height) { gray }
        for ((slot, row, color) in knots) {
            val cx = 50 + slot * 40
            val cy = 40 + row * 50
            for (y in cy - 30..cy + 30) {
                for (x in cx - 28..cx + 28) {
                    val inner = sq((x - cx) / 24.0) + sq((y - cy) / 26.0)
                    val outer = sq((x - cx) / 27.0) + sq((y - cy) / 29.0)
                    if (inner <= 1.0) pixels[y * width + x] = color else if (outer <= 1.0) pixels[y * width + x] = outline
                }
            }
            for (d in -8..8) for (t in 0..2) pixels[(cy + d) * width + cx + d + t] = outline
        }
        return RgbaImage(width, height, pixels)
    }

    private fun sq(v: Double) = v * v

    @Test
    fun `knots are read into the brick layout`() {
        // Three knots in rows 1 and 3, two in rows 2 and 4.
        val knots = ArrayList<Triple<Int, Int, Int>>()
        for (row in 0 until 4) {
            val slots = if (row % 2 == 0) listOf(0, 2, 4) else listOf(1, 3)
            for (slot in slots) knots.add(Triple(slot, row, if ((slot + row) % 4 == 0) purple else white))
        }
        val result = KnotChartReader.read(picture(knots))
        assertNotNull(result)
        result!!
        assertEquals(3, result.width)
        assertEquals(4, result.height)
        assertEquals(2, result.palette.size)
        for (row in 0 until 4) {
            val slots = if (row % 2 == 0) listOf(0, 2, 4) else listOf(1, 3)
            for ((k, slot) in slots.withIndex()) {
                val value = result.cells[row * 3 + k].toInt()
                val expected = if ((slot + row) % 4 == 0) purple else white
                assertEquals("row $row knot $k", expected, result.palette[value - 1].argb)
            }
        }
        // The last cell of the odd rows has no knot.
        assertEquals(0, result.cells[1 * 3 + 2].toInt())
        assertEquals(0, result.cells[3 * 3 + 2].toInt())
    }

    @Test
    fun `a picture without knots gives nothing`() {
        assertNull(KnotChartReader.read(RgbaImage(40, 40, IntArray(1600) { gray })))
    }

    @Test
    fun `round areas without an arrow are not knots`() {
        val plain = picture(listOf(Triple(0, 0, purple)))
        // Paint over the arrow with the knot's own color.
        for (d in -8..8) for (t in 0..2) plain.pixels[(40 + d) * plain.width + 50 + d + t] = purple
        assertNull(KnotChartReader.read(plain))
    }
}

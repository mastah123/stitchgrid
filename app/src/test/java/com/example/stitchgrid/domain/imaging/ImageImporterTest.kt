package com.example.stitchgrid.domain.imaging

import com.example.stitchgrid.domain.ThreadColor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ImageImporterTest {

    private fun opaque(r: Int, g: Int, b: Int) = (0xFF shl 24) or (r shl 16) or (g shl 8) or b
    private val red = opaque(255, 0, 0)
    private val blue = opaque(0, 0, 255)
    private val white = opaque(255, 255, 255)

    @Test
    fun `a two color picture becomes two palette colors with symbols`() {
        val img = RgbaImage(4, 2, IntArray(8) { if (it % 4 < 2) red else blue })
        val result = ImageImporter.import(img, ImportOptions(longSide = 4, colorCount = 2))
        assertEquals(4, result.width)
        assertEquals(2, result.height)
        assertEquals(2, result.palette.size)
        assertEquals(2, result.palette.map { it.symbol }.toSet().size)
        assertEquals(listOf(1, 1, 2, 2, 1, 1, 2, 2), result.cells.map { it.toInt() }.map { if (it == result.cells[0].toInt()) 1 else 2 })
    }

    @Test
    fun `automatic size caps the long side`() {
        val img = RgbaImage(200, 100, IntArray(20000) { red })
        val result = ImageImporter.import(img, ImportOptions())
        assertEquals(ImageImporter.AUTO_LONG_SIDE, result.width)
        assertEquals(ImageImporter.AUTO_LONG_SIDE / 2, result.height)
    }

    @Test
    fun `a small picture is not enlarged by automatic size`() {
        val result = ImageImporter.import(RgbaImage(10, 5, IntArray(50) { red }), ImportOptions())
        assertEquals(10, result.width)
        assertEquals(5, result.height)
    }

    @Test
    fun `manual color count limits the palette`() {
        val img = RgbaImage(16, 16, IntArray(256) { opaque(it, 255 - it, (it * 3) % 256) })
        val result = ImageImporter.import(img, ImportOptions(longSide = 16, colorCount = 4))
        assertTrue(result.palette.size <= 4)
        assertTrue(result.cells.all { it.toInt() in 1..result.palette.size })
    }

    @Test
    fun `matching threads uses thread colors and details`() {
        val threads = listOf(
            ThreadColor("DMC", "666", "Bright Red", opaque(227, 29, 66)),
            ThreadColor("DMC", "796", "Royal Blue", opaque(17, 65, 109)),
            ThreadColor("DMC", "B5200", "Snow White", white),
        )
        val img = RgbaImage(2, 1, intArrayOf(opaque(250, 10, 10), opaque(10, 10, 120)))
        val result = ImageImporter.import(img, ImportOptions(longSide = 2, threads = threads))
        assertEquals(listOf("666", "796"), result.palette.map { it.code })
        assertEquals("DMC", result.palette[0].brand)
        assertEquals(threads[0].argb, result.palette[0].argb)
    }

    @Test
    fun `colors that end up unused are dropped`() {
        val threads = listOf(
            ThreadColor("DMC", "666", "Red", opaque(227, 29, 66)),
            ThreadColor("DMC", "310", "Black", opaque(0, 0, 0)),
        )
        val img = RgbaImage(2, 1, intArrayOf(red, opaque(250, 20, 60)))
        val result = ImageImporter.import(img, ImportOptions(longSide = 2, colorCount = 2, threads = threads))
        assertEquals(1, result.palette.size)
        assertEquals(listOf(1, 1), result.cells.map { it.toInt() })
    }

    @Test
    fun `remove background leaves only the subject`() {
        val img = RgbaImage(5, 5, IntArray(25) { if (it == 12) red else white })
        val result = ImageImporter.import(img, ImportOptions(longSide = 5, removeBackground = true))
        assertEquals(1, result.palette.size)
        assertEquals(1, result.cells.count { it.toInt() != 0 })
        assertEquals(1, result.cells[12].toInt())
    }

    @Test
    fun `transparent pixels are always empty`() {
        val img = RgbaImage(2, 1, intArrayOf(red, 0))
        val result = ImageImporter.import(img, ImportOptions(longSide = 2))
        assertEquals(listOf(1, 0), result.cells.map { it.toInt() })
    }

    @Test
    fun `a picture with nothing to stitch gives an empty design`() {
        val result = ImageImporter.import(RgbaImage(2, 2, IntArray(4)), ImportOptions())
        assertTrue(result.palette.isEmpty())
        assertTrue(result.cells.all { it.toInt() == 0 })
    }
}

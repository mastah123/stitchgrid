package com.example.stitchgrid.domain.imaging

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PixelGridDetectorTest {

    private fun assertGrid(image: RgbaImage) {
        val grid = PixelGridDetector.detect(image)
        assertNotNull(grid)
        assertEquals(PixelArtFixtures.COLUMNS, grid!!.columns)
        assertEquals(PixelArtFixtures.ROWS, grid.rows)
    }

    @Test
    fun `finds the grid of scaled up pixel art`() = assertGrid(PixelArtFixtures.picture(10))

    @Test
    fun `finds a grid with small cells`() = assertGrid(PixelArtFixtures.picture(7))

    @Test
    fun `finds a chart with grid lines`() = assertGrid(PixelArtFixtures.picture(20, gridLines = true))

    @Test
    fun `finds a grid in a noisy picture`() = assertGrid(PixelArtFixtures.picture(10, noise = 4))

    @Test
    fun `a flat picture has no grid`() {
        val flat = RgbaImage(60, 60, IntArray(3600) { 0xFF336699.toInt() })
        assertNull(PixelGridDetector.detect(flat))
    }

    @Test
    fun `too many cells gives no grid`() {
        assertNull(PixelGridDetector.detect(PixelArtFixtures.picture(10), maxCells = 8))
    }

    @Test
    fun `an axis without edges uses the cell size of the other axis`() {
        val w = 64
        val h = 40
        val pixels = IntArray(w * h) { i -> if ((i % w) / 8 % 2 == 0) 0xFF000000.toInt() else 0xFFFFFFFF.toInt() }
        val grid = PixelGridDetector.detect(RgbaImage(w, h, pixels))
        assertNotNull(grid)
        assertEquals(8, grid!!.columns)
        assertEquals(5, grid.rows)
    }

    @Test
    fun `sampling returns one color per cell`() {
        val image = PixelArtFixtures.picture(10, gridLines = true, noise = 3)
        val sampled = PixelGridDetector.sample(image, PixelGridDetector.detect(image)!!)
        assertEquals(PixelArtFixtures.COLUMNS, sampled.width)
        assertEquals(PixelArtFixtures.ROWS, sampled.height)
        for (row in 0 until sampled.height) {
            for (col in 0 until sampled.width) {
                assertClose(PixelArtFixtures.cellColor(col, row), sampled.pixels[row * sampled.width + col])
            }
        }
    }

    private fun assertClose(expected: Int, actual: Int) {
        for (shift in intArrayOf(16, 8, 0)) {
            val diff = Math.abs(((expected shr shift) and 0xFF) - ((actual shr shift) and 0xFF))
            assertTrue("channel $shift differs by $diff", diff <= 6)
        }
    }
}

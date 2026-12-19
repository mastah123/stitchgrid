package com.example.stitchgrid.domain.imaging

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class PixelGridDetectorTest {

    /** A [cols] x [rows] checker pattern where every cell is [block] pixels wide. */
    private fun scaledChecker(cols: Int, rows: Int, block: Int): RgbaImage {
        val w = cols * block
        val h = rows * block
        val pixels = IntArray(w * h) { i ->
            val cx = (i % w) / block
            val cy = (i / w) / block
            if ((cx + cy) % 2 == 0) 0xFF000000.toInt() else 0xFFFFFFFF.toInt()
        }
        return RgbaImage(w, h, pixels)
    }

    @Test
    fun `finds the grid of scaled up pixel art`() {
        val grid = PixelGridDetector.detect(scaledChecker(8, 6, 10))
        assertNotNull(grid)
        assertEquals(8, grid!!.columns)
        assertEquals(6, grid.rows)
        assertEquals(10, grid.cellSize)
    }

    @Test
    fun `a picture with one pixel per cell is its own grid`() {
        val grid = PixelGridDetector.detect(scaledChecker(5, 4, 1))
        assertEquals(5, grid!!.columns)
        assertEquals(4, grid.rows)
    }

    @Test
    fun `a flat picture has no grid`() {
        val flat = RgbaImage(10, 10, IntArray(100) { 0xFF336699.toInt() })
        assertNull(PixelGridDetector.detect(flat))
    }

    @Test
    fun `small color noise is ignored`() {
        val base = scaledChecker(4, 4, 6)
        val noisy = RgbaImage(base.width, base.height, IntArray(base.pixels.size) { i ->
            val p = base.pixels[i]
            if (i % 7 == 0) p and 0xFFFFFFFE.toInt() else p
        })
        assertEquals(4, PixelGridDetector.detect(noisy)!!.columns)
    }

    @Test
    fun `too many cells gives no grid`() {
        assertNull(PixelGridDetector.detect(scaledChecker(30, 30, 1), maxCells = 20))
    }

    @Test
    fun `an axis without edges uses the other axis`() {
        // Vertical stripes only: every row is the same.
        val w = 12
        val pixels = IntArray(w * 3) { i -> if ((i % w) / 4 % 2 == 0) 0xFF000000.toInt() else 0xFFFFFFFF.toInt() }
        val grid = PixelGridDetector.detect(RgbaImage(w, 3, pixels))
        assertEquals(4, grid!!.cellSize)
        assertEquals(3, grid.columns)
        assertEquals(1, grid.rows)
    }
}

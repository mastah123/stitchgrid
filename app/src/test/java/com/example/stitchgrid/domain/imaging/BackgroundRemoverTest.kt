package com.example.stitchgrid.domain.imaging

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BackgroundRemoverTest {

    private fun opaque(r: Int, g: Int, b: Int) = (0xFF shl 24) or (r shl 16) or (g shl 8) or b
    private val white = opaque(255, 255, 255)
    private val red = opaque(255, 0, 0)

    /** 5x5 white picture with a red 1x1 dot in the middle. */
    private fun dot() = RgbaImage(5, 5, IntArray(25) { if (it == 12) red else white })

    @Test
    fun `edge color connected to the edge is background`() {
        val mask = BackgroundRemover.mask(dot(), 10.0)
        assertEquals(24, mask.count { it })
        assertFalse(mask[12])
    }

    @Test
    fun `an enclosed area of the background color is kept`() {
        // A red ring around a white center: the center is not connected to the edge.
        val pixels = IntArray(25) { i ->
            val x = i % 5
            val y = i / 5
            if (x in 1..3 && y in 1..3 && !(x == 2 && y == 2)) red else white
        }
        val mask = BackgroundRemover.mask(RgbaImage(5, 5, pixels), 10.0)
        assertFalse(mask[12])
        assertTrue(mask[0])
    }

    @Test
    fun `tolerance decides which near colors count`() {
        val nearWhite = opaque(240, 240, 240)
        val pixels = IntArray(9) { if (it == 4) red else if (it == 1) nearWhite else white }
        val strict = BackgroundRemover.mask(RgbaImage(3, 3, pixels), 1.0)
        val loose = BackgroundRemover.mask(RgbaImage(3, 3, pixels), 15.0)
        assertFalse(strict[1])
        assertTrue(loose[1])
    }

    @Test
    fun `transparent edge pixels are not part of the mask`() {
        val img = RgbaImage(2, 1, intArrayOf(0, white))
        val mask = BackgroundRemover.mask(img, 5.0)
        assertFalse(mask[0])
        assertTrue(mask[1])
    }

    @Test
    fun `a fully transparent edge gives an empty mask`() {
        assertFalse(BackgroundRemover.mask(RgbaImage(2, 2, IntArray(4)), 5.0).any { it })
    }
}

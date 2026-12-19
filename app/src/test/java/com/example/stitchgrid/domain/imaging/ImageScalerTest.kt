package com.example.stitchgrid.domain.imaging

import org.junit.Assert.assertEquals
import org.junit.Test

class ImageScalerTest {

    private fun opaque(r: Int, g: Int, b: Int) = (0xFF shl 24) or (r shl 16) or (g shl 8) or b

    @Test
    fun `target size keeps the shape`() {
        assertEquals(100 to 50, ImageScaler.targetSize(400, 200, 100))
        assertEquals(25 to 100, ImageScaler.targetSize(200, 800, 100))
    }

    @Test
    fun `target size stays inside the allowed range`() {
        assertEquals(250 to 125, ImageScaler.targetSize(400, 200, 999))
        assertEquals(1 to 1, ImageScaler.targetSize(1, 1, 1))
        assertEquals(200 to 1, ImageScaler.targetSize(2000, 1, 200))
    }

    @Test
    fun `shrinking averages the covered pixels`() {
        val img = RgbaImage(2, 1, intArrayOf(opaque(0, 0, 0), opaque(200, 100, 50)))
        val out = ImageScaler.scale(img, 1, 1)
        assertEquals(opaque(100, 50, 25), out.pixels[0])
    }

    @Test
    fun `enlarging repeats pixels`() {
        val img = RgbaImage(2, 1, intArrayOf(opaque(255, 0, 0), opaque(0, 0, 255)))
        val out = ImageScaler.scale(img, 4, 2)
        assertEquals(listOf(opaque(255, 0, 0), opaque(255, 0, 0), opaque(0, 0, 255), opaque(0, 0, 255)), out.pixels.take(4))
        assertEquals(out.pixels.take(4), out.pixels.drop(4))
    }

    @Test
    fun `transparent pixels do not tint the color`() {
        val img = RgbaImage(2, 1, intArrayOf(opaque(200, 0, 0), 0))
        val out = ImageScaler.scale(img, 1, 1)
        assertEquals(opaque(200, 0, 0) and 0xFFFFFF, out.pixels[0] and 0xFFFFFF)
        assertEquals(128, (out.pixels[0] ushr 24) and 0xFF)
    }

    @Test
    fun `same size returns the image unchanged`() {
        val img = RgbaImage(1, 1, intArrayOf(5))
        assertEquals(img, ImageScaler.scale(img, 1, 1))
    }
}

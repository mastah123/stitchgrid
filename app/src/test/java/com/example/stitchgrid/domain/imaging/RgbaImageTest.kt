package com.example.stitchgrid.domain.imaging

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Test

class RgbaImageTest {

    private val image = RgbaImage(3, 2, intArrayOf(1, 2, 3, 4, 5, 6))

    @Test
    fun `crop copies the chosen part`() {
        val c = image.cropped(CropRect(1, 0, 2, 2))
        assertEquals(2, c.width)
        assertArrayEquals(intArrayOf(2, 3, 5, 6), c.pixels)
    }

    @Test
    fun `full crop returns the same image`() {
        assertSame(image, image.cropped(CropRect.full(3, 2)))
    }

    @Test(expected = IllegalArgumentException::class)
    fun `crop outside the image is rejected`() {
        image.cropped(CropRect(2, 0, 2, 1))
    }

    @Test
    fun `between orders the corners and clamps to the image`() {
        assertEquals(CropRect(1, 0, 2, 2), CropRect.between(3, 5, 1, -4, 3, 2))
    }

    @Test
    fun `between is null for a tiny rectangle`() {
        assertNull(CropRect.between(5, 5, 5, 9, 100, 100))
        assertNull(CropRect.between(5, 5, 6, 20, 100, 100))
    }

    @Test
    fun `between allows the whole of a very small image`() {
        assertEquals(CropRect(0, 0, 1, 1), CropRect.between(0, 0, 1, 1, 1, 1))
    }

    @Test(expected = IllegalArgumentException::class)
    fun `pixel count must match`() {
        RgbaImage(2, 2, IntArray(3))
    }
}

package com.example.stitchgrid.domain.imaging

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ImageImporterGridTest {

    @Test
    fun `a fixed grid size wins over the long side`() {
        val image = RgbaImage(40, 20, IntArray(800) { i -> if ((i % 40) / 10 % 2 == 0) 0xFF000000.toInt() else 0xFFFFFFFF.toInt() })
        val result = ImageImporter.import(image, ImportOptions(longSide = 64, gridSize = 4 to 2))
        assertEquals(4, result.width)
        assertEquals(2, result.height)
        assertEquals(2, result.palette.size)
    }

    @Test
    fun `a detected and sampled picture imports one cell per block`() {
        val image = PixelArtFixtures.picture(10, gridLines = true, noise = 3)
        val sampled = PixelGridDetector.sample(image, PixelGridDetector.detect(image)!!)
        val result = ImageImporter.import(sampled, ImportOptions(colorCount = 60, gridSize = sampled.width to sampled.height))
        assertEquals(PixelArtFixtures.COLUMNS, result.width)
        assertEquals(PixelArtFixtures.ROWS, result.height)
        assertEquals(3, result.palette.size)
        assertTrue(result.cells.all { it.toInt() != 0 })
    }
}

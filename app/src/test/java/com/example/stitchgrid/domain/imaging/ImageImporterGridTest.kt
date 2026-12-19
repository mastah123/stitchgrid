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
    fun `detected grid keeps every block color`() {
        val image = RgbaImage(20, 10, IntArray(200) { i -> if ((i % 20) / 10 == 0) 0xFFFF0000.toInt() else 0xFF0000FF.toInt() })
        val grid = PixelGridDetector.detect(image)!!
        val result = ImageImporter.import(image, ImportOptions(gridSize = grid.columns to grid.rows))
        assertEquals(2, result.width)
        assertEquals(1, result.height)
        assertEquals(2, result.palette.size)
        assertEquals(2, result.cells.map { it.toInt() }.toSet().size)
        assertTrue(result.cells.all { it.toInt() != 0 })
    }
}

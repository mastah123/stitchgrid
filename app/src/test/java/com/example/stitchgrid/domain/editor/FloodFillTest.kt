package com.example.stitchgrid.domain.editor

import org.junit.Assert.assertEquals
import org.junit.Test

class FloodFillTest {

    @Test
    fun `fills a whole empty grid`() {
        val region = FloodFill.region(ShortArray(9), 3, 3, 1, 1, 1)
        assertEquals((0..8).toList(), region.sorted())
    }

    @Test
    fun `stops at cells with a different value`() {
        val cells = shortArrayOf(0, 1, 0, 0, 1, 0, 0, 1, 0)
        assertEquals(listOf(0, 3, 6), FloodFill.region(cells, 3, 3, 0, 0, 2).sorted())
        assertEquals(listOf(2, 5, 8), FloodFill.region(cells, 3, 3, 2, 2, 2).sorted())
    }

    @Test
    fun `does nothing when the cell already has the new value`() {
        val cells = shortArrayOf(1, 1, 0, 0)
        assertEquals(0, FloodFill.region(cells, 2, 2, 0, 0, 1).size)
    }

    @Test
    fun `diagonal neighbours are not connected`() {
        val cells = shortArrayOf(0, 1, 1, 0)
        assertEquals(listOf(0), FloodFill.region(cells, 2, 2, 0, 0, 2).sorted())
    }

    @Test
    fun `handles the largest grid`() {
        val region = FloodFill.region(ShortArray(250 * 250), 250, 250, 0, 0, 1)
        assertEquals(250 * 250, region.size)
    }
}

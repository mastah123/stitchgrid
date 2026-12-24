package com.example.stitchgrid.domain.editor

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class OutlineTest {

    @Test
    fun `one cell gets eight neighbours`() {
        val cells = ShortArray(25)
        cells[12] = 1
        val around = Outline.around(cells, 5, 5) { _, _ -> true }
        assertEquals(8, around.size)
        assertTrue(6 in around && 18 in around)
    }

    @Test
    fun `edges of the grid and refused cells are skipped`() {
        val cells = ShortArray(25)
        cells[0] = 1
        assertEquals(3, Outline.around(cells, 5, 5) { _, _ -> true }.size)
        assertEquals(2, Outline.around(cells, 5, 5) { x, y -> !(x == 1 && y == 1) }.size)
    }

    @Test
    fun `an empty grid has no outline`() {
        assertTrue(Outline.around(ShortArray(25), 5, 5) { _, _ -> true }.isEmpty())
    }
}

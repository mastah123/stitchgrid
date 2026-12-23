package com.example.stitchgrid.domain.editor

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SelectionRegionTest {
    @Test
    fun `fromGrid finds the box and mask`() {
        // 3x3 grid, cells (1,0) and (2,1) marked.
        val grid = BooleanArray(9).also { it[1] = true; it[5] = true }
        val s = Selection.fromGrid(grid, 3, 3)!!
        assertEquals(1, s.x0)
        assertEquals(0, s.y0)
        assertEquals(2, s.x1)
        assertEquals(1, s.y1)
        assertTrue(s.contains(1, 0))
        assertTrue(s.contains(2, 1))
        assertFalse(s.contains(2, 0))
        assertEquals(2, s.count)
    }

    @Test
    fun `fromGrid gives no mask for a full rectangle and null for nothing`() {
        val full = BooleanArray(4) { true }
        assertNull(Selection.fromGrid(full, 2, 2)!!.mask)
        assertNull(Selection.fromGrid(BooleanArray(4), 2, 2))
    }

    @Test
    fun `toGrid and fromGrid round trip`() {
        val s = Selection(1, 1, 2, 2, booleanArrayOf(true, false, false, true))
        assertEquals(s, Selection.fromGrid(s.toGrid(4, 4), 4, 4))
    }

    @Test
    fun `selections with different masks are not equal`() {
        assertFalse(Selection(0, 0, 1, 0, booleanArrayOf(true, false)) == Selection(0, 0, 1, 0, booleanArrayOf(false, true)))
        assertEquals(Selection(0, 0, 1, 0), Selection(0, 0, 1, 0))
    }
}

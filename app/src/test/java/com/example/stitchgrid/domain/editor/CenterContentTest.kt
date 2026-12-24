package com.example.stitchgrid.domain.editor

import com.example.stitchgrid.domain.Backstitch
import com.example.stitchgrid.domain.PartialKind
import com.example.stitchgrid.domain.PartialStitch
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CenterContentTest {

    @Test
    fun `an empty layer has nothing to center`() {
        assertNull(CenterContent.shiftFor(ShortArray(25), 5, 5, emptyList(), emptyList()))
    }

    @Test
    fun `a corner block moves to the middle`() {
        val cells = ShortArray(25)
        cells[0] = 1
        cells[1] = 1
        val shift = CenterContent.shiftFor(cells, 5, 5, emptyList(), emptyList())!!
        assertEquals(1, shift.dx)
        assertEquals(2, shift.dy)
    }

    @Test
    fun `a centered block does not move`() {
        val cells = ShortArray(25)
        cells[12] = 1
        assertTrue(CenterContent.shiftFor(cells, 5, 5, emptyList(), emptyList())!!.isZero)
    }

    @Test
    fun `half stitches and lines count as content`() {
        val partials = listOf(PartialStitch(0, 0, PartialKind.HALF_SLASH, 0))
        val lines = listOf(Backstitch(0, 4, 1, 4, 0))
        val shift = CenterContent.shiftFor(ShortArray(25), 5, 5, partials, lines)!!
        assertEquals(2, shift.dx)
        assertEquals(0, shift.dy)
    }
}

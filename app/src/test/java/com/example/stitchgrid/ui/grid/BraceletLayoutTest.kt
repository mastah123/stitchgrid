package com.example.stitchgrid.ui.grid

import androidx.compose.ui.unit.IntSize
import org.junit.Assert.assertEquals
import org.junit.Test

class BraceletLayoutTest {

    @Test
    fun `every second row has one knot fewer and sits half a knot over`() {
        assertEquals(3, braceletKnots(3, 0))
        assertEquals(2, braceletKnots(3, 1))
        assertEquals(0f, braceletShift(0), 0f)
        assertEquals(0.5f, braceletShift(1), 0f)
        assertEquals(4, braceletLayoutWidth(3))
    }

    @Test
    fun `a touch on an odd row finds the knot under the moved row`() {
        val v = Viewport()
        v.canvasSize = IntSize(400, 800)
        v.brick = true
        v.fit(braceletLayoutWidth(3), 4)
        val cell = v.cellPx
        val ox = v.offset.x
        val oy = v.offset.y
        // Row 0: the middle of knot 1 is at 1.5 cells; row 1: knot 1 is at 2.0 cells.
        assertEquals(1, v.touchAt(ox + 1.5f * cell, oy + 0.5f * cell).x)
        val odd = v.touchAt(ox + 2.0f * cell, oy + 1.5f * cell)
        assertEquals(1, odd.y)
        assertEquals(1, odd.x)
        v.brick = false
        assertEquals(2, v.touchAt(ox + 2.0f * cell, oy + 1.5f * cell).x)
    }
}

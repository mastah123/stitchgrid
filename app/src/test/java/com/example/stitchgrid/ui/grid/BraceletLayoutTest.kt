package com.example.stitchgrid.ui.grid

import androidx.compose.ui.unit.IntSize
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BraceletLayoutTest {

    @Test
    fun `every second row has one knot fewer and sits half a knot over`() {
        assertEquals(3, braceletKnots(3, 0))
        assertEquals(2, braceletKnots(3, 1))
        assertEquals(0f, braceletShift(0), 0f)
        assertEquals(0.5f, braceletShift(1), 0f)
        assertEquals(8, braceletLayoutWidth(3))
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

    @Test
    fun `a touch on a diamond of the finished-look strip finds its knot on the board`() {
        val v = Viewport()
        v.canvasSize = IntSize(800, 800)
        v.brick = true
        v.stripWidth = 3
        v.stripRows = 4
        v.padTop = braceletPadTop(3, 4)
        v.fit(braceletLayoutWidth(3), braceletLayoutHeight(3, 4))
        val cell = v.cellPx
        val left = v.offset.x + (3 + 0.5f + BRACELET_STRIP_GAP) * cell
        val top = v.offset.y + v.padTop * cell
        // The knot of column 1 in row 0 has its center half a unit down and one and a half across.
        val knot = v.touchAt(left + 1.5f * cell, top + 0.5f * cell)
        assertEquals(1, knot.x)
        assertEquals(0, knot.y)
        // Odd row 1, column 0: center at (1.0, 1.0).
        val second = v.touchAt(left + 1.0f * cell, top + 1.0f * cell)
        assertEquals(0, second.x)
        assertEquals(1, second.y)
        // An edge triangle is found by the edge lookup: row 1, left side.
        assertEquals(1 to false, v.edgeAt(left + 0.05f * cell, top + 1.0f * cell))
        // An edge triangle is not a knot.
        assertEquals(-1, v.touchAt(left + 0.05f * cell, top + 1.0f * cell).y)
    }

    @Test
    fun `room above the knots moves the rows and the tags can be touched`() {
        val v = Viewport()
        v.canvasSize = IntSize(400, 800)
        v.brick = true
        v.padTop = braceletPadTop(2, 10)
        v.tagsFrom = v.padTop - 1.1f
        v.fit(braceletLayoutWidth(2), braceletLayoutHeight(2, 10))
        val cell = v.cellPx
        val ox = v.offset.x
        val oy = v.offset.y
        // A touch on the first knot row, below the room above.
        assertEquals(0, v.touchAt(ox + 0.5f * cell, oy + (v.padTop + 0.5f) * cell).y)
        // A touch on the tags: the second string from the left.
        assertEquals(1, v.tagAt(ox + 0.75f * cell, oy + (v.padTop - 0.8f) * cell, 4))
        // Not on the tags: the strip, and the knots.
        assertEquals(null, v.tagAt(ox + 0.75f * cell, oy + 0.2f * cell, 4))
        assertEquals(null, v.tagAt(ox + 0.75f * cell, oy + (v.padTop + 0.5f) * cell, 4))
        assertTrue(braceletLayoutHeight(2, 10) >= 10 + 1 + 1)
    }
}

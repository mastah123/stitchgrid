package com.example.stitchgrid.ui.grid

import androidx.compose.ui.unit.IntSize
import com.example.stitchgrid.domain.ViewState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ViewportSettleTest {

    @Test
    fun `the first placement goes back to the remembered view`() {
        val v = Viewport()
        v.setPending(ViewState(40f, 10f, 12f))
        v.canvasSize = IntSize(400, 800)
        var fitted = false
        v.settle(30, 40) { fitted = true }
        assertFalse(fitted)
        assertTrue(v.isPlaced)
        val s = v.snapshot()!!
        assertEquals(40f, s.cellPx, 0.01f)
        assertEquals(10f, s.centerX, 0.01f)
        assertEquals(12f, s.centerY, 0.01f)
    }

    @Test
    fun `without a remembered view the initial placement runs once`() {
        val v = Viewport()
        v.canvasSize = IntSize(400, 800)
        var calls = 0
        v.settle(30, 40) { calls++ }
        v.settle(30, 40) { calls++ }
        assertEquals(1, calls)
    }

    @Test
    fun `a new canvas size keeps the middle of the view`() {
        val v = Viewport()
        v.setPending(ViewState(40f, 10f, 12f))
        v.canvasSize = IntSize(400, 800)
        v.settle(30, 40) {}
        v.canvasSize = IntSize(400, 600)
        v.settle(30, 40) {}
        val s = v.snapshot()!!
        assertEquals(10f, s.centerX, 0.01f)
        assertEquals(12f, s.centerY, 0.01f)
    }

    @Test
    fun `a view is not worth saving before the grid is placed`() {
        val v = Viewport()
        v.canvasSize = IntSize(400, 800)
        assertFalse(v.isPlaced)
    }

    @Test
    fun `the grid can be panned freely until only a strip is left`() {
        val v = Viewport()
        v.canvasSize = IntSize(400, 800)
        v.fit(30, 40)
        v.transform(androidx.compose.ui.geometry.Offset.Zero, androidx.compose.ui.geometry.Offset(-5000f, -5000f), 1f, 30, 40)
        val s = v.snapshot()!!
        // The right and bottom edges are still on screen (a strip is left), not stuck to the corner.
        assertTrue(s.centerX * s.cellPx - 200f < 30 * s.cellPx)
        assertTrue(v.offset.x + 30 * v.cellPx >= 1f)
        assertTrue(v.offset.y + 40 * v.cellPx >= 1f)
        v.transform(androidx.compose.ui.geometry.Offset.Zero, androidx.compose.ui.geometry.Offset(200f, 200f), 1f, 30, 40)
        assertTrue(v.offset.x > -30 * v.cellPx + 96f)
    }
}

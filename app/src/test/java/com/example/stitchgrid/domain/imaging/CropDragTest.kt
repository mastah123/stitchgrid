package com.example.stitchgrid.domain.imaging

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CropDragTest {
    private val rect = CropRect(10, 10, 40, 30)

    @Test
    fun `a point near a corner grabs that corner`() {
        assertEquals(CropHandle.TOP_LEFT, CropDrag.hit(rect, 12.0, 11.0, 5.0))
        assertEquals(CropHandle.BOTTOM_RIGHT, CropDrag.hit(rect, 49.0, 41.0, 5.0))
    }

    @Test
    fun `a point inside moves and a point outside grabs nothing`() {
        assertEquals(CropHandle.MOVE, CropDrag.hit(rect, 30.0, 25.0, 5.0))
        assertNull(CropDrag.hit(rect, 90.0, 90.0, 5.0))
    }

    @Test
    fun `dragging a corner keeps the opposite corner`() {
        val r = CropDrag.apply(CropHandle.BOTTOM_RIGHT, rect, 10, 5, 100, 100)
        assertEquals(CropRect(10, 10, 50, 35), r)
        val t = CropDrag.apply(CropHandle.TOP_LEFT, rect, -4, -3, 100, 100)
        assertEquals(CropRect(6, 7, 44, 33), t)
    }

    @Test
    fun `a corner can cross over the opposite one`() {
        val r = CropDrag.apply(CropHandle.TOP_LEFT, rect, 60, 0, 100, 100)
        assertEquals(CropRect(50, 10, 20, 30), r)
    }

    @Test
    fun `a corner drag that leaves nothing keeps the frame`() {
        assertEquals(rect, CropDrag.apply(CropHandle.TOP_LEFT, rect, 39, 0, 100, 100))
    }

    @Test
    fun `moving stays inside the picture`() {
        assertEquals(CropRect(60, 70, 40, 30), CropDrag.apply(CropHandle.MOVE, rect, 500, 500, 100, 100))
        assertEquals(CropRect(0, 0, 40, 30), CropDrag.apply(CropHandle.MOVE, rect, -500, -500, 100, 100))
    }

    @Test
    fun `an edge middle grabs that side and moves only it`() {
        assertEquals(CropHandle.TOP, CropDrag.hit(rect, 30.0, 11.0, 5.0))
        assertEquals(CropHandle.RIGHT, CropDrag.hit(rect, 49.0, 25.0, 5.0))
        assertEquals(CropRect(10, 10, 40, 35), CropDrag.apply(CropHandle.BOTTOM, rect, 7, 5, 100, 100))
        assertEquals(CropRect(4, 10, 46, 30), CropDrag.apply(CropHandle.LEFT, rect, -6, 9, 100, 100))
    }
}

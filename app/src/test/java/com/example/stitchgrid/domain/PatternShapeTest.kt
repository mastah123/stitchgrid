package com.example.stitchgrid.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PatternShapeTest {

    private fun count(shape: PatternShape, w: Int, h: Int): Int =
        (0 until h).sumOf { y -> (0 until w).count { x -> shape.contains(w, h, x, y) } }

    @Test
    fun `square holds every cell and nothing outside the grid`() {
        assertEquals(12, count(PatternShape.SQUARE, 4, 3))
        assertFalse(PatternShape.SQUARE.contains(4, 3, 4, 0))
        assertFalse(PatternShape.SQUARE.contains(4, 3, -1, 0))
    }

    @Test
    fun `a circle leaves the corners out and keeps the centre and edge middles`() {
        val c = PatternShape.CIRCLE
        assertFalse(c.contains(29, 29, 0, 0))
        assertFalse(c.contains(29, 29, 28, 28))
        assertTrue(c.contains(29, 29, 14, 14))
        assertTrue(c.contains(29, 29, 14, 0))
        assertTrue(c.contains(29, 29, 0, 14))
    }

    @Test
    fun `a circle is the same when mirrored`() {
        val c = PatternShape.CIRCLE
        for (y in 0 until 15) for (x in 0 until 15) {
            val v = c.contains(15, 15, x, y)
            assertEquals(v, c.contains(15, 15, 14 - x, y))
            assertEquals(v, c.contains(15, 15, x, 14 - y))
        }
    }

    @Test
    fun `a circle covers about pi over four of its square`() {
        val share = count(PatternShape.CIRCLE, 29, 29) / (29.0 * 29.0)
        assertTrue("share $share", share in 0.74..0.83)
    }

    @Test
    fun `tiny boards are never empty`() {
        for (shape in PatternShape.entries) {
            for (size in 1..6) assertTrue("$shape $size", count(shape, size, shape.heightFor(size)) > 0)
        }
    }

    @Test
    fun `a hexagon is narrow at the top and wide in the middle`() {
        val h = PatternShape.HEXAGON
        val height = h.heightFor(29)
        val top = (0 until 29).count { h.contains(29, height, it, 0) }
        val middle = (0 until 29).count { h.contains(29, height, it, height / 2) }
        assertTrue("top $top middle $middle", top < middle)
        assertEquals(29, middle)
        assertEquals(top, (0 until 29).count { h.contains(29, height, it, height - 1) })
    }

    @Test
    fun `a hexagon is the same when mirrored`() {
        val h = PatternShape.HEXAGON
        val height = h.heightFor(21)
        for (y in 0 until height) for (x in 0 until 21) {
            val v = h.contains(21, height, x, y)
            assertEquals(v, h.contains(21, height, 20 - x, y))
            assertEquals(v, h.contains(21, height, x, height - 1 - y))
        }
    }

    @Test
    fun `heights follow the shape`() {
        assertEquals(29, PatternShape.SQUARE.heightFor(29))
        assertEquals(29, PatternShape.CIRCLE.heightFor(29))
        assertEquals(25, PatternShape.HEXAGON.heightFor(29))
        assertEquals(1, PatternShape.HEXAGON.heightFor(1))
    }

    @Test
    fun `unknown names fall back to square`() {
        assertEquals(PatternShape.CIRCLE, PatternShape.fromName("CIRCLE"))
        assertEquals(PatternShape.SQUARE, PatternShape.fromName("TRIANGLE"))
        assertEquals(PatternShape.SQUARE, PatternShape.fromName(""))
    }

    @Test
    fun `a bracelet has one cell fewer in every second row`() {
        val b = PatternShape.BRACELET
        assertTrue(b.contains(4, 4, 3, 0))
        assertFalse(b.contains(4, 4, 3, 1))
        assertTrue(b.contains(4, 4, 2, 1))
        assertTrue(b.contains(4, 4, 3, 2))
        assertFalse(b.contains(4, 4, 3, 3))
        assertEquals(14, count(b, 4, 4))
    }
}

package com.example.stitchgrid.domain.editor

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ShapesTest {

    @Test
    fun `horizontal line includes both ends`() {
        assertEquals(
            listOf(GridPoint(0, 0), GridPoint(1, 0), GridPoint(2, 0), GridPoint(3, 0)),
            Shapes.line(0, 0, 3, 0),
        )
    }

    @Test
    fun `diagonal line steps one cell each way`() {
        assertEquals(
            listOf(GridPoint(0, 0), GridPoint(1, 1), GridPoint(2, 2)),
            Shapes.line(0, 0, 2, 2),
        )
    }

    @Test
    fun `a line from a point to itself is one cell`() {
        assertEquals(listOf(GridPoint(1, 1)), Shapes.line(1, 1, 1, 1))
    }

    @Test
    fun `a shallow line starts and ends on the given cells`() {
        val points = Shapes.line(0, 0, 5, 2)
        assertEquals(GridPoint(0, 0), points.first())
        assertEquals(GridPoint(5, 2), points.last())
        assertEquals(6, points.size)
    }

    @Test
    fun `a horizontal line covers the same cells in either direction`() {
        assertEquals(Shapes.line(0, 0, 3, 0).toSet(), Shapes.line(3, 0, 0, 0).toSet())
    }

    @Test
    fun `rectangle outline has no interior`() {
        val points = Shapes.rectangle(0, 0, 2, 2, filled = false)
        assertEquals(8, points.size)
        assertFalse(GridPoint(1, 1) in points)
        assertTrue(GridPoint(0, 0) in points)
        assertTrue(GridPoint(2, 2) in points)
    }

    @Test
    fun `filled rectangle covers every cell`() {
        assertEquals(6, Shapes.rectangle(0, 0, 2, 1, filled = true).size)
    }

    @Test
    fun `rectangle accepts corners in any order`() {
        assertEquals(
            Shapes.rectangle(0, 0, 3, 2, filled = false).toSet(),
            Shapes.rectangle(3, 2, 0, 0, filled = false).toSet(),
        )
    }

    @Test
    fun `a one row outline has no duplicate cells`() {
        assertEquals(4, Shapes.rectangle(0, 0, 3, 0, filled = false).size)
    }
}

class ShapesEllipseTest {

    @Test
    fun `filled ellipse stays inside its box and includes the centre`() {
        val points = Shapes.ellipse(0, 0, 8, 4, filled = true).toSet()
        assertTrue(GridPoint(4, 2) in points)
        assertTrue(points.all { it.x in 0..8 && it.y in 0..4 })
        assertFalse(GridPoint(0, 0) in points)
    }

    @Test
    fun `outline has no centre but touches the box edges`() {
        val points = Shapes.ellipse(0, 0, 8, 8, filled = false).toSet()
        assertFalse(GridPoint(4, 4) in points)
        assertTrue(GridPoint(0, 4) in points && GridPoint(8, 4) in points)
        assertTrue(GridPoint(4, 0) in points && GridPoint(4, 8) in points)
    }

    @Test
    fun `circle radius follows the longer drag axis`() {
        val points = Shapes.circle(5, 5, 8, 6, filled = true)
        assertTrue(points.all { it.x in 2..8 && it.y in 2..8 })
        assertTrue(GridPoint(5, 5) in points)
    }

    @Test
    fun `a zero radius circle is one cell`() {
        assertEquals(listOf(GridPoint(3, 3)), Shapes.circle(3, 3, 3, 3, filled = false))
    }
}

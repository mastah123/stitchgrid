package com.example.stitchgrid.domain.editor

import org.junit.Assert.assertEquals
import org.junit.Test

class MirrorTest {

    @Test
    fun `no mirror returns the points unchanged`() {
        val points = listOf(GridPoint(0, 1))
        assertEquals(points, Mirror.expand(points, 5, 3, MirrorMode.NONE))
    }

    @Test
    fun `left right mirrors across the vertical axis`() {
        val result = Mirror.expand(listOf(GridPoint(0, 1)), 5, 3, MirrorMode.LEFT_RIGHT)
        assertEquals(setOf(GridPoint(0, 1), GridPoint(4, 1)), result.toSet())
    }

    @Test
    fun `top bottom mirrors across the horizontal axis`() {
        val result = Mirror.expand(listOf(GridPoint(1, 0)), 5, 3, MirrorMode.TOP_BOTTOM)
        assertEquals(setOf(GridPoint(1, 0), GridPoint(1, 2)), result.toSet())
    }

    @Test
    fun `both mirrors into four corners`() {
        val result = Mirror.expand(listOf(GridPoint(0, 0)), 4, 4, MirrorMode.BOTH)
        assertEquals(
            setOf(GridPoint(0, 0), GridPoint(3, 0), GridPoint(0, 3), GridPoint(3, 3)),
            result.toSet(),
        )
    }

    @Test
    fun `a cell on the axis is not duplicated`() {
        val result = Mirror.expand(listOf(GridPoint(2, 1)), 5, 3, MirrorMode.LEFT_RIGHT)
        assertEquals(1, result.size)
    }

    @Test
    fun `mode cycles through all six and back`() {
        var mode = MirrorMode.NONE
        val seen = mutableListOf<MirrorMode>()
        repeat(6) {
            mode = mode.next()
            seen.add(mode)
        }
        assertEquals(
            listOf(MirrorMode.LEFT_RIGHT, MirrorMode.TOP_BOTTOM, MirrorMode.BOTH, MirrorMode.DIAGONAL, MirrorMode.ROTATE, MirrorMode.NONE),
            seen,
        )
    }
}

class MirrorExtraTest {

    @Test
    fun `diagonal swaps x and y`() {
        val result = Mirror.expand(listOf(GridPoint(1, 3)), 5, 5, MirrorMode.DIAGONAL)
        assertEquals(setOf(GridPoint(1, 3), GridPoint(3, 1)), result.toSet())
    }

    @Test
    fun `rotate makes four quarter turns`() {
        val result = Mirror.expand(listOf(GridPoint(0, 1)), 4, 4, MirrorMode.ROTATE)
        assertEquals(setOf(GridPoint(0, 1), GridPoint(2, 0), GridPoint(3, 2), GridPoint(1, 3)), result.toSet())
    }

    @Test
    fun `tiles repeat a point across the grid`() {
        val result = Mirror.expand(listOf(GridPoint(1, 0)), 6, 4, MirrorMode.NONE, tiles = 2)
        assertEquals(setOf(GridPoint(1, 0), GridPoint(4, 0), GridPoint(1, 2), GridPoint(4, 2)), result.toSet())
    }

    @Test
    fun `tiles repeat from any tile`() {
        val result = Mirror.expand(listOf(GridPoint(4, 2)), 6, 4, MirrorMode.NONE, tiles = 2)
        assertEquals(setOf(GridPoint(1, 0), GridPoint(4, 0), GridPoint(1, 2), GridPoint(4, 2)), result.toSet())
    }

    @Test
    fun `one tile changes nothing`() {
        val points = listOf(GridPoint(2, 2))
        assertEquals(points, Mirror.expand(points, 6, 6, MirrorMode.NONE, tiles = 1))
    }
}

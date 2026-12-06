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
    fun `mode cycles through all four and back`() {
        var mode = MirrorMode.NONE
        val seen = mutableListOf<MirrorMode>()
        repeat(4) {
            mode = mode.next()
            seen.add(mode)
        }
        assertEquals(
            listOf(MirrorMode.LEFT_RIGHT, MirrorMode.TOP_BOTTOM, MirrorMode.BOTH, MirrorMode.NONE),
            seen,
        )
    }
}

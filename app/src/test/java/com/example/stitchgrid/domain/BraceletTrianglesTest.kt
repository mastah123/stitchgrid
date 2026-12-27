package com.example.stitchgrid.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BraceletTrianglesTest {

    private val palette = listOf(0xFF111111.toInt(), 0xFF222222.toInt())

    @Test
    fun `a triangle gets its own color and gives it back`() {
        val set = BraceletTriangles.with(emptyList(), 3, 1, right = true, colorIndex = 1, layer = 0)
        assertEquals(mapOf(BraceletTriangles.key(1, true) to palette[1]), BraceletTriangles.colors(set, 3, palette))
        val both = BraceletTriangles.with(set, 3, 1, right = false, colorIndex = 0, layer = 0)
        assertEquals(2, BraceletTriangles.colors(both, 3, palette).size)
        val replaced = BraceletTriangles.with(both, 3, 1, right = true, colorIndex = 0, layer = 0)
        assertEquals(palette[0], BraceletTriangles.colors(replaced, 3, palette)[BraceletTriangles.key(1, true)])
        val back = BraceletTriangles.with(replaced, 3, 1, right = true, colorIndex = null, layer = 0)
        assertTrue(BraceletTriangles.colors(back, 3, palette).containsKey(BraceletTriangles.key(1, true)).not())
    }

    @Test
    fun `quarter stitches that are not triangles are ignored`() {
        val other = listOf(PartialStitch(1, 1, PartialKind.QUARTER_TOP_LEFT, 0), PartialStitch(0, 2, PartialKind.QUARTER_TOP_LEFT, 0))
        assertTrue(BraceletTriangles.colors(other, 3, palette).isEmpty())
    }
}

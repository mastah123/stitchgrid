package com.example.stitchgrid.domain.editor

import com.example.stitchgrid.domain.Backstitch
import com.example.stitchgrid.domain.PartialKind
import com.example.stitchgrid.domain.PartialStitch
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class StitchListsTest {

    @Test
    fun `flipping twice returns the same kind`() {
        for (kind in PartialKind.entries) {
            assertEquals(kind, kind.flippedHorizontally().flippedHorizontally())
            assertEquals(kind, kind.flippedVertically().flippedVertically())
        }
        assertEquals(PartialKind.HALF_BACKSLASH, PartialKind.HALF_SLASH.flippedHorizontally())
        assertEquals(PartialKind.QUARTER_TOP_RIGHT, PartialKind.QUARTER_TOP_LEFT.flippedHorizontally())
        assertEquals(PartialKind.QUARTER_BOTTOM_LEFT, PartialKind.QUARTER_TOP_LEFT.flippedVertically())
    }

    @Test
    fun `partial variants follow the mirror mode`() {
        assertEquals(1, StitchLists.partialVariants(0, 0, PartialKind.HALF_SLASH, 0, 5, 5, MirrorMode.NONE).size)
        val lr = StitchLists.partialVariants(1, 2, PartialKind.QUARTER_TOP_LEFT, 3, 5, 5, MirrorMode.LEFT_RIGHT)
        assertEquals(PartialStitch(3, 2, PartialKind.QUARTER_TOP_RIGHT, 3), lr[1])
        val both = StitchLists.partialVariants(0, 0, PartialKind.QUARTER_TOP_LEFT, 0, 4, 4, MirrorMode.BOTH)
        assertEquals(4, both.size)
        assertEquals(PartialStitch(3, 3, PartialKind.QUARTER_BOTTOM_RIGHT, 0), both[3])
    }

    @Test
    fun `stitches on the centre line mirror onto their own cell`() {
        // Cell 2 in a width of 5 mirrors onto itself; a slash becomes a backslash, so both appear.
        val v = StitchLists.partialVariants(2, 0, PartialKind.HALF_SLASH, 0, 5, 5, MirrorMode.LEFT_RIGHT)
        assertEquals(2, v.size)
        // A quarter on the centre line mirrors onto the other quarter of the same cell.
        val q = StitchLists.partialVariants(2, 0, PartialKind.QUARTER_TOP_LEFT, 0, 5, 5, MirrorMode.LEFT_RIGHT)
        assertEquals(setOf(PartialKind.QUARTER_TOP_LEFT, PartialKind.QUARTER_TOP_RIGHT), q.map { it.kind }.toSet())
    }

    @Test
    fun `adding a partial replaces the same kind in the cell and keeps the instance when unchanged`() {
        val a = PartialStitch(1, 1, PartialKind.HALF_SLASH, 0)
        val list = StitchLists.withPartial(emptyList(), a)
        assertSame(list, StitchLists.withPartial(list, a))
        val recolored = StitchLists.withPartial(list, a.copy(colorIndex = 2))
        assertEquals(listOf(a.copy(colorIndex = 2)), recolored)
        val crossed = StitchLists.withPartial(list, PartialStitch(1, 1, PartialKind.HALF_BACKSLASH, 0))
        assertEquals(2, crossed.size)
    }

    @Test
    fun `removing partials in a cell`() {
        val list = listOf(
            PartialStitch(1, 1, PartialKind.HALF_SLASH, 0),
            PartialStitch(1, 1, PartialKind.HALF_BACKSLASH, 0),
            PartialStitch(2, 1, PartialKind.HALF_SLASH, 0),
        )
        assertEquals(1, StitchLists.withoutPartialsAt(list, 1, 1).size)
        assertSame(list, StitchLists.withoutPartialsAt(list, 0, 0))
    }

    @Test
    fun `backstitch variants mirror corners`() {
        val v = StitchLists.backstitchVariants(1, 0, 2, 3, 4, 10, 8, MirrorMode.BOTH)
        assertEquals(4, v.size)
        assertEquals(Backstitch(9, 0, 8, 3, 4), v[1])
        assertEquals(Backstitch(1, 8, 2, 5, 4), v[2])
        assertEquals(Backstitch(9, 8, 8, 5, 4), v[3])
    }

    @Test
    fun `duplicate backstitch lines are ignored in either direction`() {
        val list = StitchLists.withBackstitch(emptyList(), Backstitch(0, 0, 2, 0, 1))
        assertSame(list, StitchLists.withBackstitch(list, Backstitch(2, 0, 0, 0, 1)))
        assertEquals(2, StitchLists.withBackstitch(list, Backstitch(2, 0, 0, 0, 2)).size)
    }

    @Test
    fun `distance to a segment`() {
        assertEquals(1.0, StitchLists.distanceToSegment(1.0, 1.0, 0.0, 0.0, 2.0, 0.0), 1e-9)
        assertEquals(1.0, StitchLists.distanceToSegment(3.0, 0.0, 0.0, 0.0, 2.0, 0.0), 1e-9)
        assertEquals(5.0, StitchLists.distanceToSegment(3.0, 4.0, 0.0, 0.0, 0.0, 0.0), 1e-9)
    }

    @Test
    fun `nearest backstitch needs to be close enough`() {
        val list = listOf(Backstitch(0, 0, 4, 0, 0), Backstitch(0, 3, 4, 3, 0))
        assertEquals(0, StitchLists.nearestBackstitch(list, 2.0, 0.2))
        assertEquals(1, StitchLists.nearestBackstitch(list, 2.0, 2.7))
        assertEquals(-1, StitchLists.nearestBackstitch(list, 2.0, 1.5))
        assertTrue(StitchLists.REMOVE_DISTANCE > 0)
    }
}

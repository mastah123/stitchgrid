package com.example.stitchgrid.domain

import com.example.stitchgrid.domain.export.KnotKind
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BraceletKindsTest {

    @Test
    fun `a knot type is stored, replaced and given back`() {
        val set = BraceletKinds.with(emptyList(), 1, 2, KnotKind.FB, 0)
        assertEquals(mapOf(2 * 3 + 1 to KnotKind.FB), BraceletKinds.pins(set, 3, 4))
        val replaced = BraceletKinds.with(set, 1, 2, KnotKind.B, 0)
        assertEquals(mapOf(2 * 3 + 1 to KnotKind.B), BraceletKinds.pins(replaced, 3, 4))
        assertTrue(BraceletKinds.pins(BraceletKinds.with(replaced, 1, 2, null, 0), 3, 4).isEmpty())
    }

    @Test
    fun `a knot type belongs to no palette color`() {
        val set = BraceletKinds.with(emptyList(), 0, 0, KnotKind.F, 0)
        assertEquals(BraceletKinds.NO_COLOR, set.single().colorIndex)
    }

    @Test
    fun `triangles and knots that do not exist are not knot types`() {
        val partials = listOf(
            PartialStitch(0, 1, PartialKind.QUARTER_TOP_LEFT, 0), // an edge triangle
            PartialStitch(2, 1, PartialKind.HALF_SLASH, 0), // the missing last knot of an odd row
        )
        assertTrue(BraceletKinds.pins(partials, 3, 4).isEmpty())
    }
}

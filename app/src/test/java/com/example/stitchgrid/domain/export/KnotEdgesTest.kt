package com.example.stitchgrid.domain.export

import org.junit.Assert.assertEquals
import org.junit.Test

class KnotEdgesTest {

    @Test
    fun `outer strings follow the swaps of the rows before`() {
        val knots = listOf(
            KnotChart.Knot(0, 0, 1, KnotKind.F),
            KnotChart.Knot(0, 2, 1, KnotKind.F),
            KnotChart.Knot(1, 1, 1, KnotKind.F),
        )
        val chart = KnotChart(4, 2, KnotStyle.NORMAL, intArrayOf(10, 20, 30, 40), knots)
        val edges = KnotEdges.of(chart)
        assertEquals(10, edges.left[0])
        assertEquals(20, edges.left[1])
        assertEquals(30, edges.right[1])
    }
}

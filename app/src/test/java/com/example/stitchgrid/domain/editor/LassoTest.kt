package com.example.stitchgrid.domain.editor

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LassoTest {

    private fun ring() = listOf(
        GridPoint(1, 1), GridPoint(2, 1), GridPoint(3, 1), GridPoint(3, 2),
        GridPoint(3, 3), GridPoint(2, 3), GridPoint(1, 3), GridPoint(1, 2),
    )

    @Test
    fun `a ring of cells fills its middle`() {
        val grid = Lasso.fill(ring(), 5, 5)
        assertEquals(9, grid.count { it })
        assertTrue(grid[2 * 5 + 2])
        assertFalse(grid[0])
    }

    @Test
    fun `one or two points select only those cells`() {
        assertEquals(1, Lasso.fill(listOf(GridPoint(2, 2)), 5, 5).count { it })
        assertEquals(2, Lasso.fill(listOf(GridPoint(0, 0), GridPoint(1, 0)), 5, 5).count { it })
    }

    @Test
    fun `points outside the grid are ignored`() {
        assertEquals(0, Lasso.fill(listOf(GridPoint(9, 9)), 5, 5).count { it })
    }

    @Test
    fun `line selects only the path and fills gaps`() {
        val grid = Lasso.line(listOf(GridPoint(0, 0), GridPoint(4, 0), GridPoint(4, 4)), 5, 5)
        assertEquals(9, grid.count { it })
        assertTrue(grid[2])
        assertFalse(grid[2 * 5 + 2])
    }
}

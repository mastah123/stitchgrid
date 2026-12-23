package com.example.stitchgrid.domain.editor

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class SelectionOpsTest {

    // 4x3 grid:
    // 1 2 0 0
    // 3 4 0 0
    // 0 0 0 5
    private val cells = shortArrayOf(1, 2, 0, 0, 3, 4, 0, 0, 0, 0, 0, 5)
    private val sel = Selection(0, 0, 1, 1)

    private fun apply(changes: Map<Int, Short>): ShortArray =
        cells.copyOf().also { for ((i, v) in changes) it[i] = v }

    @Test
    fun `between orders and clamps corners`() {
        assertEquals(Selection(1, 0, 3, 2), Selection.between(3, 2, 1, 0, 4, 3))
        assertEquals(Selection(0, 0, 3, 2), Selection.between(-5, -5, 9, 9, 4, 3))
    }

    @Test
    fun `block copy and transforms`() {
        val block = CellBlock.copyOf(cells, 4, sel)
        assertArrayEquals(shortArrayOf(1, 2, 3, 4), block.cells)
        assertArrayEquals(shortArrayOf(2, 1, 4, 3), block.flippedHorizontally().cells)
        assertArrayEquals(shortArrayOf(3, 4, 1, 2), block.flippedVertically().cells)
        assertArrayEquals(shortArrayOf(3, 1, 4, 2), block.rotatedClockwise().cells)
    }

    @Test
    fun `rotating a wide block makes it tall`() {
        val block = CellBlock(3, 1, shortArrayOf(1, 2, 3)).rotatedClockwise()
        assertEquals(1, block.width)
        assertEquals(3, block.height)
        assertArrayEquals(shortArrayOf(1, 2, 3), block.cells)
    }

    @Test
    fun `clear empties the selection`() {
        assertArrayEquals(shortArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 5), apply(SelectionOps.clear(sel, 4)))
    }

    @Test
    fun `flips stay inside the selection`() {
        assertArrayEquals(
            shortArrayOf(2, 1, 0, 0, 4, 3, 0, 0, 0, 0, 0, 5),
            apply(SelectionOps.flipHorizontally(cells, 4, 3, sel).changes),
        )
        assertArrayEquals(
            shortArrayOf(3, 4, 0, 0, 1, 2, 0, 0, 0, 0, 0, 5),
            apply(SelectionOps.flipVertically(cells, 4, 3, sel).changes),
        )
    }

    @Test
    fun `paste skips empty block cells and clips at the edge`() {
        val block = CellBlock(2, 2, shortArrayOf(7, 0, 8, 9))
        val result = apply(SelectionOps.paste(block, 3, 1, 4, 3))
        assertEquals(7.toShort(), result[1 * 4 + 3])
        assertEquals(8.toShort(), result[2 * 4 + 3]) // overwrites the 5
        assertEquals(cells.size, result.size)
    }

    @Test
    fun `move shifts cells and the selection`() {
        val change = SelectionOps.move(cells, 4, 3, sel, 2, 1)
        assertNotNull(change)
        assertEquals(Selection(2, 1, 3, 2), change!!.selection)
        assertArrayEquals(
            shortArrayOf(0, 0, 0, 0, 0, 0, 1, 2, 0, 0, 3, 4),
            apply(change.changes),
        )
    }

    @Test
    fun `move stops at the edge and returns null when it cannot move`() {
        assertEquals(Selection(2, 0, 3, 1), SelectionOps.move(cells, 4, 3, sel, 9, 0)!!.selection)
        assertNull(SelectionOps.move(cells, 4, 3, sel, -1, 0))
    }

    @Test
    fun `rotate turns the selection and returns null when it cannot fit`() {
        val change = SelectionOps.rotate(cells, 4, 3, sel)
        assertArrayEquals(
            shortArrayOf(3, 1, 0, 0, 4, 2, 0, 0, 0, 0, 0, 5),
            apply(change!!.changes),
        )
        // 4x1 strip on a 4x3 grid becomes 1x4, taller than the grid.
        assertNull(SelectionOps.rotate(cells, 4, 3, Selection(0, 0, 3, 0)))
    }

    @Test
    fun `rotate moves a rotated block back inside the grid`() {
        val change = SelectionOps.rotate(cells, 4, 3, Selection(2, 2, 3, 2))
        assertEquals(Selection(2, 1, 2, 2), change!!.selection)
        assertEquals(5.toShort(), apply(change.changes)[2 * 4 + 2])
    }

    @Test
    fun `region selection only clears its own cells`() {
        // Selects cells 1 and 4 of the 2x2 box (the 2 and the 4), not the 1 and the 3.
        val region = Selection(0, 0, 1, 1, booleanArrayOf(false, true, false, true))
        assertArrayEquals(shortArrayOf(1, 0, 0, 0, 3, 0, 0, 0, 0, 0, 0, 5), apply(SelectionOps.clear(region, 4)))
    }

    @Test
    fun `region move takes only the region along`() {
        val region = Selection(0, 0, 1, 1, booleanArrayOf(false, true, false, true))
        val change = SelectionOps.move(cells, 4, 3, region, 2, 0)!!
        assertArrayEquals(shortArrayOf(1, 0, 0, 2, 3, 0, 0, 4, 0, 0, 0, 5), apply(change.changes))
        assertEquals(Selection(2, 0, 3, 1, booleanArrayOf(false, true, false, true)), change.selection)
    }

    @Test
    fun `region flip also flips the shape`() {
        val region = Selection(0, 0, 1, 1, booleanArrayOf(false, true, false, true))
        val change = SelectionOps.flipHorizontally(cells, 4, 3, region)
        assertArrayEquals(shortArrayOf(2, 0, 0, 0, 4, 0, 0, 0, 0, 0, 0, 5), apply(change.changes))
        assertEquals(booleanArrayOf(true, false, true, false).toList(), change.selection.mask!!.toList())
    }
}

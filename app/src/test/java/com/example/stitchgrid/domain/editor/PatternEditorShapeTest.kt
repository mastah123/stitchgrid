package com.example.stitchgrid.domain.editor

import com.example.stitchgrid.domain.CraftType
import com.example.stitchgrid.domain.PaletteColor
import com.example.stitchgrid.domain.Pattern
import com.example.stitchgrid.domain.ProgressBits
import com.example.stitchgrid.domain.PatternShape
import com.example.stitchgrid.domain.Anchor
import com.example.stitchgrid.domain.resized
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PatternEditorShapeTest {

    private val size = 9
    private val shape = PatternShape.CIRCLE

    private fun editor(): PatternEditor {
        val e = PatternEditor(Pattern.empty("T", CraftType.PERLER, size, size, 0, shape))
        e.addColor(0xFFFF0000.toInt(), null, null, null)
        return e
    }

    private fun inside(e: PatternEditor) = e.cells.indices.count { e.inBounds(it % size, it / size) }

    @Test
    fun `the editor knows the board shape`() {
        val e = editor()
        assertFalse(e.inBounds(0, 0))
        assertTrue(e.inBounds(4, 4))
    }

    @Test
    fun `starting outside the shape does nothing`() {
        val e = editor()
        assertFalse(e.beginStroke(Tool.PENCIL, 0, 0, 0, MirrorMode.NONE, false))
        assertTrue(e.cells.all { it.toInt() == 0 })
    }

    @Test
    fun `a stroke dragged across the corner skips the outside cells`() {
        val e = editor()
        e.beginStroke(Tool.PENCIL, 4, 0, 0, MirrorMode.NONE, false)
        e.continueStroke(0, 4)
        e.endStroke()
        assertEquals(0, e.cells[0].toInt())
        assertTrue(e.cells.count { it.toInt() == 1 } > 0)
        assertTrue(e.cells.indices.all { e.cells[it].toInt() == 0 || e.inBounds(it % size, it / size) })
    }

    @Test
    fun `fill covers the board and never the outside`() {
        val e = editor()
        assertTrue(e.beginStroke(Tool.FILL, 4, 4, 0, MirrorMode.NONE, false))
        e.endStroke()
        assertEquals(inside(e), e.cells.count { it.toInt() == 1 })
        assertEquals(0, e.cells[0].toInt())
        assertEquals(0, e.cells[size * size - 1].toInt())
    }

    @Test
    fun `a brush near the edge stays on the board`() {
        val e = editor()
        e.beginStroke(Tool.PENCIL, 4, 0, 0, MirrorMode.NONE, false, brush = 3)
        e.endStroke()
        assertTrue(e.cells.indices.all { e.cells[it].toInt() == 0 || e.inBounds(it % size, it / size) })
    }

    @Test
    fun `committing changes outside the shape ignores them`() {
        val e = editor()
        assertFalse(e.commit(mapOf(0 to 1.toShort())))
        assertTrue(e.commit(mapOf(4 * size + 4 to 1.toShort(), 0 to 1.toShort())))
        assertEquals(1, e.cells.count { it.toInt() == 1 })
    }

    @Test
    fun `resizing clears stitches that fall outside the new shape`() {
        val circle = Pattern(
            id = 1, name = "T", craftType = CraftType.PERLER, width = 9, height = 9,
            palette = listOf(PaletteColor(0xFFFF0000.toInt(), "A")),
            cells = ShortArray(81) { 1 }, partials = emptyList(), backstitches = emptyList(),
            progress = ProgressBits.create(81), createdAt = 0, updatedAt = 0, shape = PatternShape.CIRCLE,
        )
        val resized = circle.resized(11, 11, Anchor.CENTER, Anchor.CENTER, 1)
        assertEquals(PatternShape.CIRCLE, resized.shape)
        for (i in resized.cells.indices) {
            if (!resized.shape.contains(11, 11, i % 11, i / 11)) assertEquals(0, resized.cells[i].toInt())
        }
        assertTrue(resized.cells.any { it.toInt() == 1 })
    }

    @Test
    fun `flood fill honours the allowed filter`() {
        val cells = ShortArray(9)
        val region = FloodFill.region(cells, 3, 3, 0, 0, 1) { x, _ -> x < 2 }
        assertEquals(6, region.size)
    }
}

package com.example.stitchgrid.domain.editor

import com.example.stitchgrid.domain.Backstitch
import com.example.stitchgrid.domain.CraftType
import com.example.stitchgrid.domain.Layer
import com.example.stitchgrid.domain.Layers
import com.example.stitchgrid.domain.PartialKind
import com.example.stitchgrid.domain.PartialStitch
import com.example.stitchgrid.domain.Pattern
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class StitchLayersTest {
    private fun editor(): PatternEditor {
        val e = PatternEditor(Pattern.empty("T", CraftType.OTHER, 5, 5, now = 0))
        e.addColor(0xFFFF0000.toInt(), null, null, null)
        return e
    }

    private val two = listOf(Layer("a", cells = ShortArray(25)), Layer("b", cells = ShortArray(25)))
    private val hiddenTop = listOf(Layer("a", cells = ShortArray(25)), Layer("b", visible = false, cells = ShortArray(25)))

    @Test
    fun `new half stitches and back stitches get the drawing layer`() {
        val e = editor()
        e.drawLayer = 2
        e.beginStroke(Tool.PARTIAL, 1, 1, 0, MirrorMode.NONE, false, PartialKind.HALF_SLASH)
        e.endStroke()
        e.beginBackstitch(0, 0, 0, MirrorMode.NONE)
        e.continueBackstitch(2, 0)
        e.endStroke()
        assertEquals(2, e.partials.single().layer)
        assertEquals(2, e.backstitches.single().layer)
    }

    @Test
    fun `eraser only removes half stitches of its own layer`() {
        val e = editor()
        e.drawLayer = 0
        e.beginStroke(Tool.PARTIAL, 1, 1, 0, MirrorMode.NONE, false, PartialKind.HALF_SLASH)
        e.endStroke()
        e.drawLayer = 1
        e.beginStroke(Tool.PARTIAL, 1, 1, 0, MirrorMode.NONE, false, PartialKind.HALF_SLASH)
        e.endStroke()
        assertEquals(2, e.partials.size)
        e.beginStroke(Tool.ERASER, 1, 1, 0, MirrorMode.NONE, false)
        e.endStroke()
        assertEquals(listOf(0), e.partials.map { it.layer })
    }

    @Test
    fun `hidden layers hide their stitches`() {
        val partials = listOf(PartialStitch(0, 0, PartialKind.HALF_SLASH, 0, 0), PartialStitch(1, 0, PartialKind.HALF_SLASH, 0, 1))
        val lines = listOf(Backstitch(0, 0, 1, 0, 0, layer = 0), Backstitch(0, 1, 1, 1, 0, layer = 1))
        assertEquals(partials, Layers.visiblePartials(partials, two))
        assertEquals(listOf(0), Layers.visiblePartials(partials, hiddenTop).map { it.layer })
        assertEquals(listOf(0), Layers.visibleBackstitches(lines, hiddenTop).map { it.layer })
        assertEquals(partials, Layers.visiblePartials(partials, emptyList()))
    }

    @Test
    fun `stitches follow their layer when layers are deleted or moved`() {
        val del = LayerOps.layerAfterDelete(1)
        assertEquals(0, del(0))
        assertNull(del(1))
        assertEquals(1, del(2))
        // Layer 0 moved to the top of three layers: 0 -> 2, the others come down.
        val up = LayerOps.layerAfterMove(0, 2)
        assertEquals(listOf(2, 0, 1), listOf(up(0), up(1), up(2)))
        // Layer 2 moved to the bottom: 2 -> 0, the others go up.
        val down = LayerOps.layerAfterMove(2, 0)
        assertEquals(listOf(1, 2, 0), listOf(down(0), down(1), down(2)))
        assertTrue(LayerOps.layerAfterMove(1, 1)(1) == 1)
    }

    @Test
    fun `same stitch on different layers is kept separately`() {
        val a = PartialStitch(1, 1, PartialKind.HALF_SLASH, 0, 0)
        val b = a.copy(layer = 1)
        assertEquals(2, StitchLists.withPartial(listOf(a), b).size)
        val line = Backstitch(0, 0, 1, 0, 0, layer = 0)
        assertEquals(2, StitchLists.withBackstitch(listOf(line), line.copy(layer = 1)).size)
    }
}

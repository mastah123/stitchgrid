package com.example.stitchgrid.domain

import com.example.stitchgrid.domain.editor.LayerOps
import com.example.stitchgrid.domain.editor.LayerStack
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LayersTest {
    private fun layer(vararg cells: Int, visible: Boolean = true) =
        Layer("L", visible, false, ShortArray(cells.size) { cells[it].toShort() })

    @Test
    fun `the top visible stitch wins in the composite`() {
        val result = Layers.composite(listOf(layer(1, 1, 0), layer(0, 2, 2)), 3)
        assertArrayEquals(shortArrayOf(1, 2, 2), result)
    }

    @Test
    fun `hidden layers are left out of the composite`() {
        val result = Layers.composite(listOf(layer(1, 1), layer(2, 2, visible = false)), 2)
        assertArrayEquals(shortArrayOf(1, 1), result)
    }

    @Test
    fun `usesColor ignores the skipped layer`() {
        val stack = listOf(layer(1, 0), layer(0, 2))
        assertTrue(Layers.usesColor(stack, skip = 0, colorIndex = 1))
        assertFalse(Layers.usesColor(stack, skip = 1, colorIndex = 1))
    }

    @Test
    fun `removeColor renumbers other layers`() {
        val stack = Layers.removeColor(listOf(layer(3, 0), layer(0, 2)), skip = 1, colorIndex = 0)
        assertArrayEquals(shortArrayOf(2, 0), stack[0].cells)
        assertArrayEquals(shortArrayOf(0, 2), stack[1].cells)
    }

    @Test
    fun `a single plain layer is not stored`() {
        assertTrue(Layers.storable(listOf(layer(1))).isEmpty())
        assertEquals(1, Layers.storable(listOf(layer(1, visible = false))).size)
    }

    @Test
    fun `add respects the limit and activates the new layer`() {
        val stack = LayerStack(listOf(layer(0, 0)), 0)
        val added = LayerOps.add(stack, 2)!!
        assertEquals(2, added.layers.size)
        assertEquals(1, added.active)
        var full = added
        while (full.layers.size < Layers.MAX_LAYERS) full = LayerOps.add(full, 2)!!
        assertNull(LayerOps.add(full, 2))
    }

    @Test
    fun `the last layer can not be deleted`() {
        assertNull(LayerOps.delete(LayerStack(listOf(layer(0)), 0), 0))
    }

    @Test
    fun `deleting a layer below the active one keeps the same layer active`() {
        val stack = LayerStack(listOf(layer(0), layer(0), layer(0)), 2)
        assertEquals(1, LayerOps.delete(stack, 0)!!.active)
    }

    @Test
    fun `moving the active layer keeps it active`() {
        val stack = LayerStack(listOf(layer(1), layer(2)), 0)
        val moved = LayerOps.move(stack, 0, 1)!!
        assertEquals(1, moved.active)
        assertArrayEquals(shortArrayOf(1), moved.layers[1].cells)
        assertNull(LayerOps.move(stack, 1, 1))
    }

    @Test
    fun `names are trimmed, limited and never blank`() {
        assertEquals("Eyes", Layers.cleanName("  Eyes ", "x"))
        assertEquals("x", Layers.cleanName("   ", "x"))
        assertEquals(Layers.MAX_NAME_LENGTH, Layers.cleanName("a".repeat(100), "x").length)
    }
}

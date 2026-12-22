package com.example.stitchgrid.domain

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Test

class PatternLayersResizeTest {
    @Test
    fun `cropping moves every layer with the pattern`() {
        val red = PaletteColor(0xFFFF0000.toInt(), "A")
        val layers = listOf(
            Layer("Base", true, false, shortArrayOf(1, 0, 0, 0)),
            Layer("Top", true, false, shortArrayOf(0, 0, 0, 1)),
        )
        val base = Pattern.empty("T", CraftType.OTHER, 2, 2, 0)
            .withDesign(listOf(red), Layers.composite(layers, 4), emptyList(), emptyList(), 0, layers)
        val cropped = base.cropped(CropMargins(left = 1), 1)
        assertEquals(3, cropped.width)
        assertArrayEquals(shortArrayOf(0, 1, 0, 0, 0, 0), cropped.layers[0].cells)
        assertArrayEquals(shortArrayOf(0, 0, 0, 0, 0, 1), cropped.layers[1].cells)
    }
}

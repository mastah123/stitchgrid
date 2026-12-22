package com.example.stitchgrid.data.backup

import com.example.stitchgrid.domain.CraftType
import com.example.stitchgrid.domain.Layer
import com.example.stitchgrid.domain.PaletteColor
import com.example.stitchgrid.domain.Pattern
import com.example.stitchgrid.domain.ProgressBits
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BackupFormatLayersTest {
    private val red = PaletteColor(0xFFFF0000.toInt(), "A")

    private fun pattern(layers: List<Layer>) = Pattern(
        id = 5, name = "A", craftType = CraftType.OTHER, width = 2, height = 2,
        palette = listOf(red), cells = shortArrayOf(1, 1, 0, 0), partials = emptyList(), backstitches = emptyList(),
        progress = ProgressBits.create(4), createdAt = 1, updatedAt = 2, layers = layers,
    )

    private fun decode(text: String) = (BackupFormat.decode(text) as BackupResult.Success).patterns

    @Test
    fun `layers survive a backup`() {
        val layers = listOf(
            Layer("Base", true, false, shortArrayOf(1, 0, 0, 0)),
            Layer("Top", false, true, shortArrayOf(0, 1, 0, 0)),
        )
        val restored = decode(BackupFormat.encode(listOf(pattern(layers)), 0)).single().layers
        assertEquals(listOf("Base", "Top"), restored.map { it.name })
        assertFalse(restored[1].visible)
        assertTrue(restored[1].locked)
        assertArrayEquals(shortArrayOf(0, 1, 0, 0), restored[1].cells)
    }

    @Test
    fun `an old backup without layers restores with none`() {
        val text = BackupFormat.encode(listOf(pattern(emptyList())), 0)
            .replace(Regex(",\"layers\":\\[\\]"), "")
        assertTrue(decode(text).single().layers.isEmpty())
    }
}

package com.example.stitchgrid.data.backup

import com.example.stitchgrid.domain.CraftType
import com.example.stitchgrid.domain.PaletteColor
import com.example.stitchgrid.domain.Pattern
import com.example.stitchgrid.domain.PatternShape
import com.example.stitchgrid.domain.ProgressBits
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BackupFormatShapeTest {

    private fun pattern(shape: PatternShape, fillAll: Boolean = false) = Pattern(
        id = 1, name = "Bead", craftType = CraftType.PERLER, width = 9, height = 9,
        palette = listOf(PaletteColor(0xFFFF0000.toInt(), "A")),
        cells = ShortArray(81) { if (fillAll) 1 else 0 }, partials = emptyList(), backstitches = emptyList(),
        progress = ProgressBits.create(81), createdAt = 1, updatedAt = 2, shape = shape,
    )

    private fun decode(text: String) = (BackupFormat.decode(text) as BackupResult.Success).patterns

    @Test
    fun `the shape survives a backup`() {
        assertEquals(PatternShape.HEXAGON, decode(BackupFormat.encode(listOf(pattern(PatternShape.HEXAGON)), 0)).single().shape)
    }

    @Test
    fun `old backups without a shape are square`() {
        val text = BackupFormat.encode(listOf(pattern(PatternShape.CIRCLE)), 0).replace(Regex(",\"shape\":\"[A-Z]+\""), "")
        assertTrue(!text.contains("shape"))
        assertEquals(PatternShape.SQUARE, decode(text).single().shape)
    }

    @Test
    fun `stitches outside the shape are dropped when restoring`() {
        val restored = decode(BackupFormat.encode(listOf(pattern(PatternShape.CIRCLE, fillAll = true)), 0)).single()
        assertEquals(0, restored.cells[0].toInt())
        assertEquals(1, restored.cells[4 * 9 + 4].toInt())
    }
}

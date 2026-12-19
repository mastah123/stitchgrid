package com.example.stitchgrid.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class PatternTest {

    private fun pattern(
        width: Int = 3,
        height: Int = 2,
        cells: ShortArray = ShortArray(width * height),
        partials: List<PartialStitch> = emptyList(),
        progress: ByteArray = ProgressBits.create(width * height),
    ) = Pattern(
        id = 1,
        name = "Test",
        craftType = CraftType.OTHER,
        width = width,
        height = height,
        palette = listOf(PaletteColor(0xFF112233.toInt(), "A")),
        cells = cells,
        partials = partials,
        backstitches = emptyList(),
        progress = progress,
        createdAt = 0,
        updatedAt = 0,
    )

    @Test
    fun `an empty pattern has no stitches and no progress`() {
        val empty = Pattern.empty("New", CraftType.CROSS_STITCH, 10, 5, now = 42)
        assertEquals(50, empty.cellCount)
        assertEquals(0, empty.stitchCount)
        assertEquals(0, empty.doneCount)
        assertEquals(42L, empty.createdAt)
    }

    @Test
    fun `stitch count includes full and partial stitches without double counting`() {
        val cells = shortArrayOf(1, 0, 0, 0, 0, 0)
        val partials = listOf(
            PartialStitch(0, 0, PartialKind.HALF_SLASH, 0),
            PartialStitch(1, 0, PartialKind.QUARTER_TOP_LEFT, 0),
        )
        assertEquals(2, pattern(cells = cells, partials = partials).stitchCount)
    }

    @Test
    fun `done count follows the progress bits`() {
        val progress = ProgressBits.create(6)
        ProgressBits.set(progress, 0, true)
        ProgressBits.set(progress, 5, true)
        assertEquals(2, pattern(progress = progress).doneCount)
    }

    @Test
    fun `color index is minus one for empty cells`() {
        val p = pattern(cells = shortArrayOf(1, 0, 0, 0, 0, 0))
        assertEquals(0, p.colorIndexAt(0, 0))
        assertEquals(-1, p.colorIndexAt(1, 0))
    }

    @Test(expected = IllegalArgumentException::class)
    fun `rejects a size above the maximum`() {
        Pattern.empty("Too big", CraftType.OTHER, PatternRules.MAX_SIZE + 1, 10, now = 0)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `rejects cell data that does not match the grid`() {
        pattern(width = 3, height = 2, cells = ShortArray(5))
    }
}

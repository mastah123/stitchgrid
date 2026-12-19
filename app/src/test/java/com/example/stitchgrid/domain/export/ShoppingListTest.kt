package com.example.stitchgrid.domain.export

import com.example.stitchgrid.domain.Backstitch
import com.example.stitchgrid.domain.CraftType
import com.example.stitchgrid.domain.PaletteColor
import com.example.stitchgrid.domain.PartialKind
import com.example.stitchgrid.domain.PartialStitch
import com.example.stitchgrid.domain.Pattern
import com.example.stitchgrid.domain.ProgressBits
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ShoppingListTest {

    private val palette = listOf(
        PaletteColor(0xFFFF0000.toInt(), "A", "Bright Red", "DMC", "666"),
        PaletteColor(0xFF00FF00.toInt(), "B"),
        PaletteColor(0xFF0000FF.toInt(), "C"),
    )

    private fun pattern() = Pattern(
        id = 1, name = "Fox", craftType = CraftType.CROSS_STITCH, width = 3, height = 2, palette = palette,
        cells = shortArrayOf(1, 1, 2, 0, 0, 1),
        partials = listOf(PartialStitch(0, 1, PartialKind.HALF_SLASH, 1)),
        backstitches = listOf(Backstitch(0, 0, 3, 4, 1), Backstitch(0, 0, 1, 0, 1)),
        progress = ProgressBits.create(6), createdAt = 0, updatedAt = 0,
    )

    @Test
    fun `counts per color and skips unused colors`() {
        val items = ShoppingList.build(pattern())
        assertEquals(listOf(0, 1), items.map { it.colorIndex })
        assertEquals(3, items[0].fullStitches)
        assertEquals(1, items[1].fullStitches)
        assertEquals(1, items[1].partialStitches)
        assertEquals(6.0, items[1].backstitchLength, 1e-9)
    }

    @Test
    fun `a color used only by a backstitch is listed`() {
        val p = Pattern(
            1, "X", CraftType.OTHER, 2, 2, palette, ShortArray(4), emptyList(),
            listOf(Backstitch(0, 0, 2, 0, 2)), ProgressBits.create(4), 0, 0,
        )
        assertEquals(listOf(2), ShoppingList.build(p).map { it.colorIndex })
    }

    @Test
    fun `labels use thread details or the hex code`() {
        val items = ShoppingList.build(pattern())
        assertEquals("DMC 666 Bright Red", items[0].label)
        assertEquals("#00FF00", items[1].label)
    }

    @Test
    fun `text lists every color and the totals`() {
        val text = ShoppingList.toText("Fox", 3, 2, ShoppingList.build(pattern()))
        assertTrue(text.startsWith("Shopping list: Fox (3 x 2 cells)"))
        assertTrue(text.contains("DMC 666 Bright Red"))
        assertTrue(text.contains("6.0"))
        assertTrue(text.contains("Total full stitches: 4"))
        assertTrue(text.contains("Total half/quarter stitches: 1"))
    }
}

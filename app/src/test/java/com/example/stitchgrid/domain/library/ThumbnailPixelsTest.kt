package com.example.stitchgrid.domain.library

import com.example.stitchgrid.domain.CraftType
import com.example.stitchgrid.domain.PaletteColor
import com.example.stitchgrid.domain.PartialKind
import com.example.stitchgrid.domain.PartialStitch
import com.example.stitchgrid.domain.Pattern
import org.junit.Assert.assertEquals
import org.junit.Test

class ThumbnailPixelsTest {

    private val red = PaletteColor(0xFFFF0000.toInt(), "A")
    private val green = PaletteColor(0x0000FF00, "B") // alpha is ignored

    private fun pattern(w: Int, h: Int, cells: ShortArray, partials: List<PartialStitch> = emptyList()) =
        Pattern.empty("T", CraftType.CROSS_STITCH, w, h, 0).withDesign(listOf(red, green), cells, partials, emptyList(), 0)

    @Test
    fun `small grids are enlarged by whole pixels`() {
        val t = ThumbnailPixels.render(pattern(2, 1, shortArrayOf(1, 0)), target = 8)
        assertEquals(8, t.width)
        assertEquals(4, t.height)
        assertEquals(0xFFFF0000.toInt(), t.argb[0])
        assertEquals(0xFFFF0000.toInt(), t.argb[3])
        assertEquals(ThumbnailPixels.EMPTY_COLOR, t.argb[4])
    }

    @Test
    fun `large grids use one pixel per cell`() {
        val t = ThumbnailPixels.render(pattern(10, 10, ShortArray(100)), target = 8)
        assertEquals(10, t.width)
        assertEquals(10, t.height)
    }

    @Test
    fun `colors are made opaque`() {
        val t = ThumbnailPixels.render(pattern(1, 1, shortArrayOf(2)), target = 1)
        assertEquals(0xFF00FF00.toInt(), t.argb[0])
    }

    @Test
    fun `a cell with only a partial stitch shows its color`() {
        val partial = PartialStitch(x = 1, y = 0, colorIndex = 1, kind = PartialKind.values().first())
        val t = ThumbnailPixels.render(pattern(2, 1, ShortArray(2), listOf(partial)), target = 2)
        assertEquals(ThumbnailPixels.EMPTY_COLOR, t.argb[0])
        assertEquals(0xFF00FF00.toInt(), t.argb[1])
    }

    @Test
    fun `cells outside the board shape stay transparent`() {
        val p = Pattern.empty("T", CraftType.PERLER, 5, 5, 0, com.example.stitchgrid.domain.PatternShape.CIRCLE)
        val t = ThumbnailPixels.render(p, target = 5)
        assertEquals(ThumbnailPixels.OUTSIDE_COLOR, t.argb[0])
        assertEquals(ThumbnailPixels.EMPTY_COLOR, t.argb[2 * 5 + 2])
    }
}

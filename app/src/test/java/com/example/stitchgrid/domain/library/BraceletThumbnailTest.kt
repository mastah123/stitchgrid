package com.example.stitchgrid.domain.library

import com.example.stitchgrid.domain.CraftType
import com.example.stitchgrid.domain.PaletteColor
import com.example.stitchgrid.domain.Pattern
import com.example.stitchgrid.domain.PatternShape
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BraceletThumbnailTest {

    @Test
    fun `the thumbnail of a bracelet is the finished diamonds running down`() {
        val red = PaletteColor(0xFFCC0000.toInt(), "A")
        val pattern = Pattern.empty("B", CraftType.BRACELET, 2, 4, 0, PatternShape.BRACELET)
            .withDesign(listOf(red), shortArrayOf(1, 1, 1, 1, 1, 1, 1, 1), emptyList(), emptyList(), 0)
        val thumb = BraceletThumbnail.render(pattern, 96)
        // Two knots across; the unit is limited by the height of three stacks of 4 rows: 2 * 96 / 12, made even.
        assertEquals(2 * 16, thumb.width)
        assertEquals(11 * 16 / 2, thumb.height)
        assertTrue(thumb.height > thumb.width)
        // Just under the cut through the first knot is its color.
        val unit = thumb.width / 2
        assertEquals(0xFFCC0000.toInt(), thumb.argb[unit / 2])
    }
}

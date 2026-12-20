package com.example.stitchgrid.domain.tracking

import com.example.stitchgrid.domain.ProgressBits
import org.junit.Assert.assertEquals
import org.junit.Test

class ColorProgressTest {

    @Test
    fun `counts stitches and done stitches per color`() {
        // Colors 0 and 1; cells: 1 1 2 0 / 2 2 0 1
        val cells = shortArrayOf(1, 1, 2, 0, 2, 2, 0, 1)
        val progress = ProgressBits.create(8)
        ProgressBits.set(progress, 0, true)
        ProgressBits.set(progress, 4, true)
        ProgressBits.set(progress, 5, true)
        val result = ColorProgress.compute(cells, 2, progress)
        assertEquals(ColorCount(0, 3, 1), result[0])
        assertEquals(ColorCount(1, 3, 2), result[1])
        assertEquals(66, result[1].percent)
    }

    @Test
    fun `a color without stitches has zero percent`() {
        val result = ColorProgress.compute(ShortArray(4), 2, ProgressBits.create(4))
        assertEquals(listOf(ColorCount(0, 0, 0), ColorCount(1, 0, 0)), result)
        assertEquals(0, result[0].percent)
    }

    @Test
    fun `cells pointing outside the palette are ignored`() {
        val result = ColorProgress.compute(shortArrayOf(5, 1), 1, ProgressBits.create(2))
        assertEquals(1, result.single().total)
    }
}

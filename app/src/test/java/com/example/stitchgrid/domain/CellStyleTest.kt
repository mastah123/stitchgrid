package com.example.stitchgrid.domain

import org.junit.Test
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue

class CellStyleTest {
    @Test
    fun `each craft has the expected style`() {
        assertEquals(CellStyle.CROSS, CraftType.CROSS_STITCH.cellStyle())
        assertEquals(CellStyle.ROUND_BEAD, CraftType.PERLER.cellStyle())
        assertEquals(CellStyle.SEED_BEAD, CraftType.BEADING.cellStyle())
        assertEquals(CellStyle.SQUARE, CraftType.PIXEL.cellStyle())
    }

    @Test
    fun `every craft maps to a style`() {
        assertTrue(CraftType.entries.all { it.cellStyle() in CellStyle.entries })
    }
}

package com.example.stitchgrid.ui

import com.example.stitchgrid.domain.CraftType
import com.example.stitchgrid.ui.preview.PreviewStyle
import org.junit.Assert.assertEquals
import org.junit.Test

class PreviewStyleTest {
    @Test
    fun `every craft has a matching style`() {
        assertEquals(PreviewStyle.BEAD, PreviewStyle.forCraft(CraftType.PERLER))
        assertEquals(PreviewStyle.BEAD, PreviewStyle.forCraft(CraftType.BEADING))
        assertEquals(PreviewStyle.STITCH, PreviewStyle.forCraft(CraftType.CROSS_STITCH))
        assertEquals(PreviewStyle.FLAT, PreviewStyle.forCraft(CraftType.PIXEL))
        CraftType.entries.forEach { PreviewStyle.forCraft(it) }
    }
}

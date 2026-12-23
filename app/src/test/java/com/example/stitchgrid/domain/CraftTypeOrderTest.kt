package com.example.stitchgrid.domain

import com.example.stitchgrid.domain.settings.AppSettings
import org.junit.Assert.assertEquals
import org.junit.Test

class CraftTypeOrderTest {
    @Test
    fun pixelIsFirstAndTheDefault() {
        assertEquals(CraftType.PIXEL, CraftType.entries.first())
        assertEquals(CraftType.PIXEL, AppSettings().defaultCraft)
    }
}

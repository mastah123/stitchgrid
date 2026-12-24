package com.example.stitchgrid.domain.tracking

import com.example.stitchgrid.domain.CraftType
import org.junit.Assert.assertEquals
import org.junit.Test

class EnumOrDefaultTest {

    @Test
    fun `known name is parsed`() {
        assertEquals(CraftType.PIXEL, enumOrDefault("PIXEL", CraftType.PIXEL))
    }

    @Test
    fun `unknown or missing name gives the default`() {
        assertEquals(CraftType.PIXEL, enumOrDefault("GONE", CraftType.PIXEL))
        assertEquals(CraftType.PIXEL, enumOrDefault(null, CraftType.PIXEL))
    }
}

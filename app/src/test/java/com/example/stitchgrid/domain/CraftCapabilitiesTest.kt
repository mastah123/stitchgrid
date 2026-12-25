package com.example.stitchgrid.domain

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CraftCapabilitiesTest {

    @Test
    fun `cross stitch has every function`() {
        val c = CraftType.CROSS_STITCH.capabilities()
        assertTrue(c.halfAndQuarterStitches && c.backstitch && c.tracking && c.symbols)
    }

    @Test
    fun `only cross stitch has half, quarter and backstitch`() {
        CraftType.entries.filter { it != CraftType.CROSS_STITCH }.forEach {
            assertFalse("$it", it.capabilities().halfAndQuarterStitches)
            assertFalse("$it", it.capabilities().backstitch)
        }
    }

    @Test
    fun `pixel art has no tracking and no symbols`() {
        val c = CraftType.PIXEL.capabilities()
        assertFalse(c.tracking)
        assertFalse(c.symbols)
    }

    @Test
    fun `other crafts can still be tracked`() {
        listOf(CraftType.CROCHET, CraftType.BEADING, CraftType.BRACELET, CraftType.PERLER, CraftType.EMBROIDERY, CraftType.OTHER).forEach {
            assertTrue("$it", it.capabilities().tracking)
        }
    }

    @Test
    fun `pixel is a known craft name`() {
        assertTrue(CraftType.fromName("PIXEL") == CraftType.PIXEL)
    }
}

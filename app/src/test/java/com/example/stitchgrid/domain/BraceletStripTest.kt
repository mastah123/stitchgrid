package com.example.stitchgrid.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class BraceletStripTest {

    @Test
    fun `diamonds of even and odd rows are found at their centers`() {
        assertEquals(1 to 0, BraceletStrip.knotAt(1.5f, 0.5f, 3, 4))
        assertEquals(0 to 1, BraceletStrip.knotAt(1.0f, 1.0f, 3, 4))
        assertEquals(2 to 2, BraceletStrip.knotAt(2.5f, 1.5f, 3, 4))
    }

    @Test
    fun `the corner of the board and the edge triangles are no knots`() {
        assertNull(BraceletStrip.knotAt(0.05f, 1.0f, 3, 4))
        assertEquals(1 to false, BraceletStrip.edgeAt(0.05f, 1.0f, 3, 4))
        assertEquals(3 to true, BraceletStrip.edgeAt(2.95f, 2.0f, 3, 4))
    }
}

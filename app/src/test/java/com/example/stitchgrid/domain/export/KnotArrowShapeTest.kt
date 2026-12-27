package com.example.stitchgrid.domain.export

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class KnotArrowShapeTest {

    @Test
    fun `single arrows have a shaft and a head, the bent ones two legs and a head`() {
        assertEquals(3, KnotArrowShape.lines(KnotKind.F, true).size)
        assertEquals(4, KnotArrowShape.lines(KnotKind.FB, true).size)
    }

    @Test
    fun `forward-backward and backward-forward are mirror images`() {
        val a = KnotArrowShape.lines(KnotKind.FB, true)
        val b = KnotArrowShape.lines(KnotKind.BF, true)
        // The two legs of the shaft; the sides of the head swap places in a mirror.
        for (i in 0 until 2) {
            assertEquals(-a[i][0], b[i][0], 0.0001f)
            assertEquals(a[i][1], b[i][1], 0.0001f)
            assertEquals(-a[i][2], b[i][2], 0.0001f)
            assertEquals(a[i][3], b[i][3], 0.0001f)
        }
    }

    @Test
    fun `a forward arrow goes down to the right when tilted and sideways in alpha`() {
        val tilted = KnotArrowShape.lines(KnotKind.F, true)[0]
        assertTrue(tilted[3] > tilted[1] && tilted[2] > tilted[0])
        val flat = KnotArrowShape.lines(KnotKind.F, false)[0]
        assertEquals(flat[1], flat[3], 0.0001f)
    }
}

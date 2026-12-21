package com.example.stitchgrid.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CropMarginsTest {
    @Test
    fun `new size adds the margins`() {
        val m = CropMargins(left = 2, top = -1, right = 3, bottom = 0)
        assertEquals(15, m.newWidth(10))
        assertEquals(9, m.newHeight(10))
    }

    @Test
    fun `with keeps the size valid`() {
        val m = CropMargins().with(CropSide.LEFT, -50, 10, 10)
        assertEquals(-9, m.left)
        val big = CropMargins().with(CropSide.RIGHT, 1000, 10, 10)
        assertTrue(big.isValid(10, 10))
        assertEquals(PatternRules.MAX_SIZE, big.newWidth(10))
    }

    @Test
    fun `removes only when an edge moves in`() {
        assertFalse(CropMargins(left = 3).removes())
        assertTrue(CropMargins(bottom = -1).removes())
    }
}

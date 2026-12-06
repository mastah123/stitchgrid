package com.example.stitchgrid.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ProgressBitsTest {

    @Test
    fun `creates enough bytes for the cell count`() {
        assertEquals(0, ProgressBits.create(0).size)
        assertEquals(1, ProgressBits.create(1).size)
        assertEquals(1, ProgressBits.create(8).size)
        assertEquals(2, ProgressBits.create(9).size)
        assertEquals(7813, ProgressBits.create(250 * 250).size)
    }

    @Test
    fun `sets and clears a single bit`() {
        val bits = ProgressBits.create(16)
        ProgressBits.set(bits, 10, true)
        assertTrue(ProgressBits.isSet(bits, 10))
        ProgressBits.set(bits, 10, false)
        assertFalse(ProgressBits.isSet(bits, 10))
    }

    @Test
    fun `setting a bit leaves its neighbours alone`() {
        val bits = ProgressBits.create(16)
        ProgressBits.set(bits, 7, true)
        assertFalse(ProgressBits.isSet(bits, 6))
        assertTrue(ProgressBits.isSet(bits, 7))
        assertFalse(ProgressBits.isSet(bits, 8))
    }

    @Test
    fun `counts set bits across bytes`() {
        val bits = ProgressBits.create(64)
        listOf(0, 7, 8, 63).forEach { ProgressBits.set(bits, it, true) }
        assertEquals(4, ProgressBits.count(bits))
    }

    @Test(expected = IllegalArgumentException::class)
    fun `rejects an index past the end`() {
        ProgressBits.isSet(ProgressBits.create(8), 8)
    }
}

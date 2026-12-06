package com.example.stitchgrid.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PatternWithProgressTest {

    private fun base() = Pattern(
        id = 1,
        name = "T",
        craftType = CraftType.OTHER,
        width = 3,
        height = 2,
        palette = emptyList(),
        cells = shortArrayOf(1, 1, 0, 0, 0, 0),
        partials = emptyList(),
        backstitches = emptyList(),
        progress = ProgressBits.create(6),
        createdAt = 10,
        updatedAt = 10,
    )

    @Test
    fun `replaces progress and updates the time`() {
        val bits = ProgressBits.create(6).also { ProgressBits.set(it, 1, true) }
        val updated = base().withProgress(bits, 50)
        assertTrue(ProgressBits.isSet(updated.progress, 1))
        assertEquals(50L, updated.updatedAt)
        assertEquals(10L, updated.createdAt)
    }

    @Test
    fun `progress on empty cells is removed`() {
        val bits = ProgressBits.create(6).also { ProgressBits.set(it, 5, true) }
        assertFalse(ProgressBits.isSet(base().withProgress(bits, 50).progress, 5))
    }

    @Test(expected = IllegalArgumentException::class)
    fun `wrong size is rejected`() {
        base().withProgress(ByteArray(1), 50)
    }
}

package com.example.stitchgrid.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class PatternSummaryTest {

    private fun summary(stitchCount: Int, doneCount: Int) = PatternSummary(
        id = 1,
        name = "Test",
        craftType = CraftType.OTHER,
        width = 10,
        height = 10,
        createdAt = 0,
        updatedAt = 0,
        stitchCount = stitchCount,
        doneCount = doneCount,
    )

    @Test
    fun `progress is zero when there are no stitches`() {
        assertEquals(0, summary(stitchCount = 0, doneCount = 0).progressPercent)
    }

    @Test
    fun `progress rounds down to a whole percent`() {
        assertEquals(33, summary(stitchCount = 3, doneCount = 1).progressPercent)
        assertEquals(100, summary(stitchCount = 3, doneCount = 3).progressPercent)
    }

    @Test
    fun `progress never goes above one hundred`() {
        assertEquals(100, summary(stitchCount = 2, doneCount = 5).progressPercent)
    }
}

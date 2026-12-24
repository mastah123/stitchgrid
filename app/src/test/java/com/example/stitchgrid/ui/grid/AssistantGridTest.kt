package com.example.stitchgrid.ui.grid

import org.junit.Assert.assertEquals
import org.junit.Test

class AssistantGridTest {

    @Test
    fun `steps cycle through all spacings and back to off`() {
        var value = 0
        val seen = ArrayList<Int>()
        repeat(ASSISTANT_GRID_STEPS.size) {
            value = nextAssistantGrid(value)
            seen.add(value)
        }
        assertEquals(listOf(2, 3, 4, 5, 6, 8, 0), seen)
    }
}

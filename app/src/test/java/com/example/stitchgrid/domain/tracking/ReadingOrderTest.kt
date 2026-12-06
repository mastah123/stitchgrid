package com.example.stitchgrid.domain.tracking

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ReadingOrderTest {

    @Test
    fun `row numbers count from the top by default`() {
        assertEquals(1, ReadingOrder.rowNumber(0, 5, fromBottom = false))
        assertEquals(5, ReadingOrder.rowNumber(4, 5, fromBottom = false))
    }

    @Test
    fun `row numbers count from the bottom when asked`() {
        assertEquals(1, ReadingOrder.rowNumber(4, 5, fromBottom = true))
        assertEquals(5, ReadingOrder.rowNumber(0, 5, fromBottom = true))
    }

    @Test
    fun `next and previous stay inside the grid`() {
        assertEquals(1, ReadingOrder.nextRow(0, 3, false))
        assertEquals(2, ReadingOrder.nextRow(2, 3, false))
        assertEquals(0, ReadingOrder.previousRow(0, 3, false))
        assertEquals(0, ReadingOrder.nextRow(0, 3, true))
        assertEquals(1, ReadingOrder.nextRow(2, 3, true))
        assertEquals(2, ReadingOrder.previousRow(2, 3, true))
        assertEquals(2, ReadingOrder.previousRow(1, 3, true))
    }

    @Test
    fun `direction per row`() {
        assertTrue(ReadingOrder.movesRight(2, ReadingDirection.LEFT_TO_RIGHT))
        assertFalse(ReadingOrder.movesRight(1, ReadingDirection.RIGHT_TO_LEFT))
        assertTrue(ReadingOrder.movesRight(1, ReadingDirection.ALTERNATING))
        assertFalse(ReadingOrder.movesRight(2, ReadingDirection.ALTERNATING))
    }

    @Test
    fun `enums cycle back to the start`() {
        assertEquals(HighlightMode.OFF, HighlightMode.BOTH.next())
        assertEquals(HighlightMode.ROW, HighlightMode.OFF.next())
        assertEquals(ReadingDirection.LEFT_TO_RIGHT, ReadingDirection.ALTERNATING.next())
    }

    @Test
    fun `enumOrDefault falls back for unknown or missing names`() {
        assertEquals(HighlightMode.BOTH, enumOrDefault("BOTH", HighlightMode.ROW))
        assertEquals(HighlightMode.ROW, enumOrDefault("GONE", HighlightMode.ROW))
        assertEquals(HighlightMode.ROW, enumOrDefault(null, HighlightMode.ROW))
    }
}

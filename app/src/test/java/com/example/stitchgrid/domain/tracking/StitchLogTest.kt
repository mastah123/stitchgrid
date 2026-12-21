package com.example.stitchgrid.domain.tracking

import org.junit.Assert.assertEquals
import org.junit.Test

class StitchLogTest {

    @Test
    fun `day number follows the local time zone`() {
        val noonUtc = 12 * 3_600_000L
        assertEquals(0L, StitchLog.dayOf(noonUtc, 0))
        assertEquals(1L, StitchLog.dayOf(noonUtc, 13 * 3_600_000L))
        assertEquals(-1L, StitchLog.dayOf(noonUtc, -13 * 3_600_000L))
    }

    @Test
    fun `adding counts and never going below zero`() {
        var counts = StitchLog.add(emptyMap(), 10, 5)
        counts = StitchLog.add(counts, 10, -2)
        assertEquals(mapOf(10L to 3), counts)
        counts = StitchLog.add(counts, 10, -9)
        assertEquals(emptyMap<Long, Int>(), counts)
    }

    @Test
    fun `old days are dropped`() {
        val counts = StitchLog.add(mapOf(1L to 4), 1000, 1)
        assertEquals(mapOf(1000L to 1), counts)
    }

    @Test
    fun `streak counts days that reached the goal`() {
        val counts = mapOf(7L to 120, 8L to 200, 9L to 250, 10L to 210)
        assertEquals(3, StitchLog.streak(counts, 10, 200))
    }

    @Test
    fun `today below the goal does not break the streak yet`() {
        val counts = mapOf(8L to 200, 9L to 250, 10L to 30)
        assertEquals(2, StitchLog.streak(counts, 10, 200))
    }

    @Test
    fun `a missed day ends the streak`() {
        val counts = mapOf(5L to 300, 6L to 300, 9L to 300)
        assertEquals(1, StitchLog.streak(counts, 10, 200))
        assertEquals(0, StitchLog.streak(counts, 12, 200))
    }

    @Test
    fun `without a goal any stitch counts`() {
        val counts = mapOf(8L to 1, 9L to 5, 10L to 2)
        assertEquals(3, StitchLog.streak(counts, 10, 0))
    }

    @Test
    fun `counts survive encoding and bad entries are skipped`() {
        val counts = mapOf(3L to 10, 4L to 20)
        assertEquals(counts, StitchLog.decode(StitchLog.encode(counts)))
        assertEquals(mapOf(5L to 2), StitchLog.decode("x:1;5:2;6;7:abc;8:0"))
        assertEquals(emptyMap<Long, Int>(), StitchLog.decode(""))
    }
}

package com.example.stitchgrid.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PatternStatsTest {
    private val hour = 3_600_000L

    @Test
    fun `speed and estimate come from time and progress`() {
        val s = PatternStats.of(trackedMillis = 2 * hour, doneCount = 200, stitchCount = 500)
        assertEquals(100, s.stitchesPerHour)
        assertEquals(300, s.remainingStitches)
        assertEquals(3 * hour, s.remainingMillis)
    }

    @Test
    fun `no speed before enough time has been tracked`() {
        val s = PatternStats.of(trackedMillis = PatternStats.MIN_TRACKED_MS - 1, doneCount = 50, stitchCount = 100)
        assertNull(s.stitchesPerHour)
        assertNull(s.remainingMillis)
    }

    @Test
    fun `no speed without any done stitches`() {
        val s = PatternStats.of(trackedMillis = hour, doneCount = 0, stitchCount = 100)
        assertNull(s.stitchesPerHour)
        assertNull(s.remainingMillis)
    }

    @Test
    fun `no estimate when everything is done`() {
        val s = PatternStats.of(trackedMillis = hour, doneCount = 100, stitchCount = 100)
        assertEquals(100, s.stitchesPerHour)
        assertEquals(0, s.remainingStitches)
        assertNull(s.remainingMillis)
    }

    @Test
    fun `a very slow speed still shows at least one per hour`() {
        val s = PatternStats.of(trackedMillis = 100 * hour, doneCount = 1, stitchCount = 10)
        assertEquals(1, s.stitchesPerHour)
    }

    @Test
    fun `negative time is treated as zero`() {
        assertEquals(0, PatternStats.of(-5, 0, 10).trackedMillis)
    }

    @Test
    fun `hours and minutes drop the seconds`() {
        assertEquals(1 to 5, PatternStats.hoursAndMinutes(hour + 5 * 60_000 + 59_000))
        assertEquals(0 to 0, PatternStats.hoursAndMinutes(59_999))
        assertEquals(0 to 0, PatternStats.hoursAndMinutes(-1))
    }
}

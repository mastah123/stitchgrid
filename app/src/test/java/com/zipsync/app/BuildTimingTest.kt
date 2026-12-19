package com.zipsync.app

import com.zipsync.app.build.BuildRecord
import com.zipsync.app.build.BuildTiming
import com.zipsync.app.build.RunInfo
import com.zipsync.app.model.DurationText
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class BuildTimingTest {
    private fun record(start: Long, finished: Long, runs: List<RunInfo> = emptyList()) =
        BuildRecord("p", "P", "o", "r", "abc", start, runs = runs, finishedAt = finished)

    private fun run(start: Long, end: Long) = RunInfo(1, "w", "completed", "success", 1, "u", start, end)

    @Test fun githubRunTimesWinAndSpanAllRuns() {
        val r = record(0, 0, listOf(run(1_000, 61_000), run(2_000, 121_000)))
        assertEquals(120_000L, BuildTiming.millis(r))
    }

    @Test fun fallsBackToWatchTimes() {
        assertEquals(30_000L, BuildTiming.millis(record(10_000, 40_000)))
    }

    @Test fun unknownWhenNothingIsKnown() {
        assertNull(BuildTiming.millis(record(10_000, 0)))
    }

    @Test fun durationTextIsShort() {
        assertEquals("under 1 s", DurationText.format(400))
        assertEquals("45 s", DurationText.format(45_000))
        assertEquals("3 min 12 s", DurationText.format(192_000))
        assertEquals("5 min", DurationText.format(300_000))
        assertEquals("1 h 5 min", DurationText.format(3_900_000))
    }
}

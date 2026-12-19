package com.example.stitchgrid.domain.tracking

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StitchTimerTest {
    private val idle = 1_000L

    private fun timer() = StitchTimer(idle)

    @Test
    fun `nothing is counted before the screen is visible`() {
        val t = timer()
        assertEquals(0, t.takePending(500))
        assertFalse(t.isCounting(500))
    }

    @Test
    fun `time is counted while visible and handed out once`() {
        val t = timer()
        t.onVisible(0)
        assertEquals(400, t.pendingMs(400))
        assertEquals(400, t.takePending(400))
        assertEquals(0, t.takePending(400))
        assertEquals(300, t.takePending(700))
    }

    @Test
    fun `counting stops after the idle limit and resumes on activity`() {
        val t = timer()
        t.onVisible(0)
        assertTrue(t.isCounting(1_000))
        assertFalse(t.isCounting(1_001))
        // Idle from 1000 to 5000 is not counted.
        assertEquals(1_000, t.takePending(5_000))
        t.onActivity(5_000)
        assertTrue(t.isCounting(5_500))
        assertEquals(500, t.takePending(5_500))
    }

    @Test
    fun `activity keeps the timer going past the idle limit`() {
        val t = timer()
        t.onVisible(0)
        t.onActivity(800)
        t.onActivity(1_600)
        assertEquals(1_900, t.takePending(1_900))
    }

    @Test
    fun `hiding keeps the time and stops counting`() {
        val t = timer()
        t.onVisible(0)
        t.onHidden(600)
        assertFalse(t.isCounting(700))
        assertEquals(600, t.takePending(10_000))
    }

    @Test
    fun `activity while hidden is ignored`() {
        val t = timer()
        t.onActivity(100)
        assertEquals(0, t.takePending(200))
    }

    @Test
    fun `coming back after being hidden starts a fresh stretch`() {
        val t = timer()
        t.onVisible(0)
        t.onHidden(300)
        t.onVisible(10_000)
        // 300 from before plus 200 since coming back; the hidden gap is not counted.
        assertEquals(500, t.takePending(10_200))
    }

    @Test
    fun `showing twice does not reset the timer`() {
        val t = timer()
        t.onVisible(0)
        t.onVisible(500)
        assertEquals(700, t.takePending(700))
    }
}

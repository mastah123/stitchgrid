package com.example.stitchgrid.domain.tracking

/**
 * Counts the time spent stitching. It counts while the tracker is on screen, but stops
 * counting when there has been no activity (a tap, an undo, a row change) for [idleLimitMs],
 * and starts again on the next activity. Time is handed out with [takePending] so it can be saved
 * in small pieces. Times are in milliseconds and come from the caller, so this is easy to test.
 */
class StitchTimer(private val idleLimitMs: Long = DEFAULT_IDLE_LIMIT_MS) {
    private var visible = false
    private var lastActivity = 0L

    /** Start of the stretch not yet added to [pending], or null when not counting. */
    private var segmentStart: Long? = null
    private var pending = 0L

    /** The tracker came on screen. */
    fun onVisible(now: Long) {
        if (visible) return
        visible = true
        lastActivity = now
        segmentStart = now
    }

    /** The tracker left the screen. Time up to now is kept. */
    fun onHidden(now: Long) {
        if (!visible) return
        collect(now)
        visible = false
        segmentStart = null
    }

    /** The person did something. Resumes counting after an idle stop. */
    fun onActivity(now: Long) {
        if (!visible) return
        collect(now)
        lastActivity = now
        segmentStart = now
    }

    /** True while time is being counted. */
    fun isCounting(now: Long): Boolean = visible && segmentStart != null && now <= lastActivity + idleLimitMs

    /** Time counted so far that has not been handed out yet. */
    fun pendingMs(now: Long): Long = pending + open(now)

    /** Returns the time counted since the last call and starts again from zero. */
    fun takePending(now: Long): Long {
        collect(now)
        val result = pending
        pending = 0
        return result
    }

    /** Adds the open stretch up to now (or up to the idle limit) to [pending]. */
    private fun collect(now: Long) {
        pending += open(now)
        segmentStart = if (segmentStart != null && now <= lastActivity + idleLimitMs) now else null
    }

    private fun open(now: Long): Long {
        val start = segmentStart ?: return 0
        val end = minOf(now, lastActivity + idleLimitMs)
        return (end - start).coerceAtLeast(0)
    }

    companion object {
        const val DEFAULT_IDLE_LIMIT_MS = 3 * 60_000L
    }
}

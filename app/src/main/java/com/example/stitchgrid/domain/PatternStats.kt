package com.example.stitchgrid.domain

/** Speed and time estimates, worked out from the time spent in the tracker. */
data class PatternStats(
    val trackedMillis: Long,
    val remainingStitches: Int,
    /** Stitches per hour, or null until there is enough time and progress to say. */
    val stitchesPerHour: Int?,
    /** Estimated time to finish, or null when the speed is not known or nothing is left. */
    val remainingMillis: Long?,
) {
    companion object {
        const val MIN_TRACKED_MS = 5 * 60_000L
        private const val HOUR_MS = 3_600_000.0

        /**
         * Speed is only given after [MIN_TRACKED_MS] of tracked time and at least one done stitch.
         * Stitches ticked before time tracking existed count too, so early estimates can be optimistic.
         */
        fun of(trackedMillis: Long, doneCount: Int, stitchCount: Int): PatternStats {
            val tracked = trackedMillis.coerceAtLeast(0)
            val remaining = (stitchCount - doneCount).coerceAtLeast(0)
            val rate = if (tracked >= MIN_TRACKED_MS && doneCount > 0) doneCount * HOUR_MS / tracked else null
            val perHour = rate?.toInt()?.coerceAtLeast(1)
            val left = if (rate != null && remaining > 0) (remaining / rate * HOUR_MS).toLong() else null
            return PatternStats(tracked, remaining, perHour, left)
        }

        /** Splits a time into whole hours and the minutes left over (seconds are dropped). */
        fun hoursAndMinutes(millis: Long): Pair<Int, Int> {
            val minutes = (millis.coerceAtLeast(0) / 60_000L)
            return (minutes / 60).toInt() to (minutes % 60).toInt()
        }
    }
}

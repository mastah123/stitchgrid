package com.zipsync.app.build

/** How long a build took, from GitHub's own run times when they are known. */
object BuildTiming {
    /** Milliseconds, or null when nothing reliable is known. */
    fun millis(record: BuildRecord): Long? {
        val starts = record.runs.map { it.startedAtMs }.filter { it > 0 }
        val ends = record.runs.map { it.endedAtMs }.filter { it > 0 }
        if (starts.isNotEmpty() && ends.isNotEmpty()) {
            val span = ends.max() - starts.min()
            if (span >= 0) return span
        }
        if (record.finishedAt > record.startedAt && record.startedAt > 0) return record.finishedAt - record.startedAt
        return null
    }
}

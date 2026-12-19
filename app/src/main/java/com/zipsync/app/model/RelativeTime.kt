package com.zipsync.app.model

/** "11 minutes ago" style times for the commit list. */
object RelativeTime {
    private const val MINUTE = 60_000L
    private const val HOUR = 60 * MINUTE
    private const val DAY = 24 * HOUR

    fun format(time: Long, now: Long): String {
        val diff = now - time
        return when {
            diff < MINUTE -> "just now"
            diff < HOUR -> unit(diff / MINUTE, "minute")
            diff < DAY -> unit(diff / HOUR, "hour")
            diff < 30 * DAY -> unit(diff / DAY, "day")
            diff < 365 * DAY -> unit(diff / (30 * DAY), "month")
            else -> unit(diff / (365 * DAY), "year")
        }
    }

    private fun unit(count: Long, name: String) = "$count $name${if (count == 1L) "" else "s"} ago"
}

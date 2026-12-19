package com.zipsync.app.model

/** Turns a length of time in milliseconds into short text such as "3 min 12 s". */
object DurationText {
    fun format(millis: Long): String {
        val total = millis / 1000
        return when {
            total < 1 -> "under 1 s"
            total < 60 -> "$total s"
            total < 3600 -> join(total / 60, "min", total % 60, "s")
            else -> join(total / 3600, "h", (total % 3600) / 60, "min")
        }
    }

    private fun join(major: Long, majorUnit: String, minor: Long, minorUnit: String) =
        if (minor == 0L) "$major $majorUnit" else "$major $majorUnit $minor $minorUnit"
}

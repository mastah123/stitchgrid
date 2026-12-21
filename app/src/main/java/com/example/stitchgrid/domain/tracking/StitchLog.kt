package com.example.stitchgrid.domain.tracking

/** Stitches done per day, the daily goal, and the streak. Pure helpers; days are whole days since 1970. */
object StitchLog {
    const val MAX_GOAL = 99_999
    private const val DAY_MS = 86_400_000L
    private const val KEEP_DAYS = 400

    /** The day number of [millis] for a time zone that is [offsetMillis] ahead of UTC. */
    fun dayOf(millis: Long, offsetMillis: Long): Long = Math.floorDiv(millis + offsetMillis, DAY_MS)

    /** [counts] with [delta] added to [day]; never below zero, and a zero entry is removed. Old days are dropped. */
    fun add(counts: Map<Long, Int>, day: Long, delta: Int): Map<Long, Int> {
        val next = (counts[day] ?: 0) + delta
        val updated = if (next <= 0) counts - day else counts + (day to next)
        return updated.filterKeys { it > day - KEEP_DAYS }
    }

    /**
     * Days in a row, counting back from [today], on which at least [goal] stitches were done (any
     * stitch when [goal] is 0). A [today] that has not reached it yet does not break the streak.
     */
    fun streak(counts: Map<Long, Int>, today: Long, goal: Int): Int {
        val needed = if (goal > 0) goal else 1
        var day = if ((counts[today] ?: 0) >= needed) today else today - 1
        var length = 0
        while ((counts[day] ?: 0) >= needed) {
            length++
            day--
        }
        return length
    }

    fun encode(counts: Map<Long, Int>): String = counts.entries.sortedBy { it.key }.joinToString(";") { "${it.key}:${it.value}" }

    /** Reads [encode] output; entries that can not be read are skipped. */
    fun decode(text: String): Map<Long, Int> {
        val out = HashMap<Long, Int>()
        for (part in text.split(';')) {
            val pieces = part.split(':')
            if (pieces.size != 2) continue
            val day = pieces[0].toLongOrNull() ?: continue
            val count = pieces[1].toIntOrNull() ?: continue
            if (count > 0) out[day] = count
        }
        return out
    }
}

/** Where the per-day counts and the goal are kept. */
interface StitchLogStore {
    fun counts(): Map<Long, Int>

    /** Adds [delta] (may be negative) to [day]. */
    fun add(day: Long, delta: Int)

    fun goal(): Int

    fun setGoal(goal: Int)
}

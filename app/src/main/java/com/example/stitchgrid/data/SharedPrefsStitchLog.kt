package com.example.stitchgrid.data

import android.content.Context
import com.example.stitchgrid.domain.tracking.StitchLog
import com.example.stitchgrid.domain.tracking.StitchLogStore

/** Keeps the per-day stitch counts and the daily goal on the device, in SharedPreferences. */
class SharedPrefsStitchLog(context: Context) : StitchLogStore {
    private val prefs = context.applicationContext.getSharedPreferences(FILE, Context.MODE_PRIVATE)
    private var counts: Map<Long, Int> = StitchLog.decode(prefs.getString(KEY_COUNTS, "").orEmpty())

    override fun counts(): Map<Long, Int> = counts

    override fun add(day: Long, delta: Int) {
        counts = StitchLog.add(counts, day, delta)
        prefs.edit().putString(KEY_COUNTS, StitchLog.encode(counts)).apply()
    }

    override fun goal(): Int = prefs.getInt(KEY_GOAL, 0).coerceIn(0, StitchLog.MAX_GOAL)

    override fun setGoal(goal: Int) {
        prefs.edit().putInt(KEY_GOAL, goal.coerceIn(0, StitchLog.MAX_GOAL)).apply()
    }

    private companion object {
        const val FILE = "stitch_log"
        const val KEY_COUNTS = "counts"
        const val KEY_GOAL = "goal"
    }
}

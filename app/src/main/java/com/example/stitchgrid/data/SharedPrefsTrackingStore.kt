package com.example.stitchgrid.data

import android.content.Context
import com.example.stitchgrid.domain.tracking.HighlightMode
import com.example.stitchgrid.domain.tracking.ReadingDirection
import com.example.stitchgrid.domain.tracking.TrackPosition
import com.example.stitchgrid.domain.tracking.TrackingSettings
import com.example.stitchgrid.domain.tracking.TrackingStore
import com.example.stitchgrid.domain.tracking.enumOrDefault

/**
 * Keeps tracker settings and last positions in SharedPreferences. This is small, non-critical
 * state, so it does not need the database. Everything stays on the device.
 */
class SharedPrefsTrackingStore(context: Context) : TrackingStore {
    private val prefs = context.applicationContext.getSharedPreferences(FILE, Context.MODE_PRIVATE)

    override fun loadSettings(): TrackingSettings {
        val defaults = TrackingSettings()
        return TrackingSettings(
            highlight = enumOrDefault(prefs.getString(KEY_HIGHLIGHT, null), defaults.highlight),
            dimDone = prefs.getBoolean(KEY_DIM, defaults.dimDone),
            direction = enumOrDefault<ReadingDirection>(prefs.getString(KEY_DIRECTION, null), defaults.direction),
            startFromBottom = prefs.getBoolean(KEY_FROM_BOTTOM, defaults.startFromBottom),
            keepScreenOn = prefs.getBoolean(KEY_KEEP_ON, defaults.keepScreenOn),
            showSymbols = prefs.getBoolean(KEY_SYMBOLS, defaults.showSymbols),
        )
    }

    override fun saveSettings(settings: TrackingSettings) {
        prefs.edit()
            .putString(KEY_HIGHLIGHT, settings.highlight.name)
            .putBoolean(KEY_DIM, settings.dimDone)
            .putString(KEY_DIRECTION, settings.direction.name)
            .putBoolean(KEY_FROM_BOTTOM, settings.startFromBottom)
            .putBoolean(KEY_KEEP_ON, settings.keepScreenOn)
            .putBoolean(KEY_SYMBOLS, settings.showSymbols)
            .apply()
    }

    override fun loadPosition(patternId: Long): TrackPosition? {
        if (!prefs.contains(key(patternId, ROW))) return null
        return TrackPosition(
            row = prefs.getInt(key(patternId, ROW), 0),
            lastX = prefs.getInt(key(patternId, LAST_X), -1),
            lastY = prefs.getInt(key(patternId, LAST_Y), -1),
        )
    }

    override fun savePosition(patternId: Long, position: TrackPosition) {
        prefs.edit()
            .putInt(key(patternId, ROW), position.row)
            .putInt(key(patternId, LAST_X), position.lastX)
            .putInt(key(patternId, LAST_Y), position.lastY)
            .apply()
    }

    override fun clearPosition(patternId: Long) {
        prefs.edit()
            .remove(key(patternId, ROW))
            .remove(key(patternId, LAST_X))
            .remove(key(patternId, LAST_Y))
            .apply()
    }

    private fun key(patternId: Long, name: String) = "pos_${patternId}_$name"

    private companion object {
        const val FILE = "tracking"
        const val KEY_HIGHLIGHT = "highlight"
        const val KEY_DIM = "dim_done"
        const val KEY_DIRECTION = "direction"
        const val KEY_FROM_BOTTOM = "start_from_bottom"
        const val KEY_KEEP_ON = "keep_screen_on"
        const val KEY_SYMBOLS = "show_symbols"
        const val ROW = "row"
        const val LAST_X = "last_x"
        const val LAST_Y = "last_y"
    }
}

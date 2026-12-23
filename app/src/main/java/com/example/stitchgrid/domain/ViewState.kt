package com.example.stitchgrid.domain

/**
 * Where a canvas was zoomed and scrolled to: the zoom ([cellPx], pixels per cell) and the point of
 * the grid in the middle of the canvas ([centerX], [centerY], in cells). Stored in cell units so it
 * survives a different canvas size.
 */
data class ViewState(val cellPx: Float, val centerX: Float, val centerY: Float) {
    fun encode(): String = "$cellPx,$centerX,$centerY"

    companion object {
        /** Reads text made by [encode]; null for anything missing or broken. */
        fun decode(text: String?): ViewState? {
            val parts = text?.split(',') ?: return null
            if (parts.size != 3) return null
            val values = parts.map { it.toFloatOrNull() ?: return null }
            if (values.any { !it.isFinite() }) return null
            if (values[0] <= 0f) return null
            return ViewState(values[0], values[1], values[2])
        }
    }
}

/** Remembers the [ViewState] of each canvas by key. */
interface ViewStateStore {
    fun load(key: String): ViewState?
    fun save(key: String, view: ViewState)
    fun clear(key: String)
}

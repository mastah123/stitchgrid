package com.example.stitchgrid.ui.track

import android.content.Context
import androidx.annotation.StringRes
import com.example.stitchgrid.R
import com.example.stitchgrid.domain.tracking.HighlightMode
import com.example.stitchgrid.domain.tracking.ReadingDirection

@StringRes
fun HighlightMode.labelRes(): Int = when (this) {
    HighlightMode.OFF -> R.string.highlight_off
    HighlightMode.ROW -> R.string.highlight_row
    HighlightMode.COLUMN -> R.string.highlight_column
    HighlightMode.BOTH -> R.string.highlight_both
}

@StringRes
fun ReadingDirection.labelRes(): Int = when (this) {
    ReadingDirection.LEFT_TO_RIGHT -> R.string.direction_left_to_right
    ReadingDirection.RIGHT_TO_LEFT -> R.string.direction_right_to_left
    ReadingDirection.ALTERNATING -> R.string.direction_alternating
}

fun TrackMessage.text(context: Context): String = when (this) {
    TrackMessage.SAVE_FAILED -> context.getString(R.string.message_save_failed)
    TrackMessage.NOTHING_TO_MARK -> context.getString(R.string.message_row_nothing_to_mark)
}

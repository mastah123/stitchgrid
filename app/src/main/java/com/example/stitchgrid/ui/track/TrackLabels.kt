package com.example.stitchgrid.ui.track

import android.content.Context
import com.example.stitchgrid.R

fun TrackMessage.text(context: Context): String = when (this) {
    TrackMessage.SAVE_FAILED -> context.getString(R.string.message_save_failed)
    TrackMessage.NOTHING_TO_MARK -> context.getString(R.string.message_row_nothing_to_mark)
    TrackMessage.NO_STITCH -> context.getString(R.string.message_no_stitch)
    TrackMessage.LOCKED -> context.getString(R.string.message_track_locked)
}

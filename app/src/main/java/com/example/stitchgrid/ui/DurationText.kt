package com.example.stitchgrid.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.example.stitchgrid.R
import com.example.stitchgrid.domain.PatternStats

/** A time like "1 h 05 min", "12 min" or "under 1 min". */
@Composable
fun durationText(millis: Long): String {
    val (hours, minutes) = PatternStats.hoursAndMinutes(millis)
    return when {
        hours > 0 -> stringResource(R.string.duration_hours_minutes, hours, minutes)
        minutes > 0 -> stringResource(R.string.duration_minutes, minutes)
        else -> stringResource(R.string.duration_under_minute)
    }
}

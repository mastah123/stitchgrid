package com.example.stitchgrid.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.example.stitchgrid.R
import com.example.stitchgrid.domain.PatternSummary
import java.text.DateFormat
import java.util.Date

@Composable
fun PatternSummary.sizeText(): String = stringResource(R.string.pattern_size_format, width, height)

@Composable
fun PatternSummary.progressText(): String =
    if (stitchCount == 0) {
        stringResource(R.string.pattern_no_stitches)
    } else {
        stringResource(R.string.pattern_progress_percent, progressPercent)
    }

/** Formats a timestamp using the device's locale. */
fun formatDateTime(millis: Long): String =
    DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(Date(millis))

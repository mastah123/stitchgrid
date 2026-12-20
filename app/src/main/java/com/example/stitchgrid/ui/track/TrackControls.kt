package com.example.stitchgrid.ui.track

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.stitchgrid.R

/** The row counter and the two actions used most while stitching. Other options are in the menu. */
@Composable
fun TrackControls(
    state: TrackUiState,
    onPreviousRow: () -> Unit,
    onNextRow: () -> Unit,
    onMarkRow: () -> Unit,
    onLock: () -> Unit,
    onNote: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val rowLabel = stringResource(
        if (state.movesRight) R.string.row_label_right else R.string.row_label_left,
        state.rowNumber,
        state.height,
    )

    Column(modifier = modifier.padding(bottom = 8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            OutlinedButton(onClick = onPreviousRow) { Text(stringResource(R.string.row_previous)) }
            Text(text = rowLabel, style = MaterialTheme.typography.titleMedium)
            OutlinedButton(onClick = onNextRow) { Text(stringResource(R.string.row_next)) }
        }
        val note = state.rowNotes[state.currentRow]
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = note ?: stringResource(R.string.row_note_none),
                style = MaterialTheme.typography.bodyMedium,
                color = if (note != null) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            TextButton(onClick = onNote) {
                Text(stringResource(if (note != null) R.string.row_note_edit else R.string.row_note_add))
            }
        }
        if (state.locked) {
            Text(
                text = stringResource(R.string.track_lock_hint),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 16.dp),
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            FilledTonalButton(onClick = onMarkRow) { Text(stringResource(R.string.row_mark_done)) }
            FilterChip(
                selected = state.locked,
                onClick = onLock,
                label = { Text(stringResource(R.string.option_lock)) },
            )
        }
    }
}

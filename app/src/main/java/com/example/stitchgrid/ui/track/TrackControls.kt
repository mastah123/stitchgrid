package com.example.stitchgrid.ui.track

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.AssistChip
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.stitchgrid.R

/** The row counter, then two scrollable rows of actions and options. */
@Composable
fun TrackControls(
    state: TrackUiState,
    onPreviousRow: () -> Unit,
    onNextRow: () -> Unit,
    onMarkRow: () -> Unit,
    onUndo: () -> Unit,
    onLock: () -> Unit,
    onHighlight: () -> Unit,
    onDimDone: () -> Unit,
    onDirection: () -> Unit,
    onStartFromBottom: () -> Unit,
    onSymbols: () -> Unit,
    onKeepAwake: () -> Unit,
    onFit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val settings = state.settings
    val rowLabel = stringResource(
        if (state.movesRight) R.string.row_label_right else R.string.row_label_left,
        state.rowNumber,
        state.height,
    )

    Column(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            OutlinedButton(onClick = onPreviousRow) { Text(stringResource(R.string.row_previous)) }
            Text(text = rowLabel, style = MaterialTheme.typography.titleMedium)
            OutlinedButton(onClick = onNextRow) { Text(stringResource(R.string.row_next)) }
        }
        if (state.locked) {
            Text(
                text = stringResource(R.string.track_lock_hint),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            FilledTonalButton(onClick = onMarkRow) { Text(stringResource(R.string.row_mark_done)) }
            AssistChip(
                onClick = onUndo,
                enabled = state.canUndo,
                label = { Text(stringResource(R.string.action_undo)) },
            )
            FilterChip(
                selected = state.locked,
                onClick = onLock,
                label = { Text(stringResource(R.string.option_lock)) },
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 12.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            AssistChip(
                onClick = onHighlight,
                label = {
                    Text(stringResource(R.string.highlight_label, stringResource(settings.highlight.labelRes())))
                },
            )
            FilterChip(
                selected = settings.dimDone,
                onClick = onDimDone,
                label = { Text(stringResource(R.string.option_dim)) },
            )
            AssistChip(
                onClick = onDirection,
                label = {
                    Text(stringResource(R.string.direction_label, stringResource(settings.direction.labelRes())))
                },
            )
            FilterChip(
                selected = settings.startFromBottom,
                onClick = onStartFromBottom,
                label = { Text(stringResource(R.string.option_from_bottom)) },
            )
            FilterChip(
                selected = settings.showSymbols,
                onClick = onSymbols,
                label = { Text(stringResource(R.string.option_symbols)) },
            )
            FilterChip(
                selected = settings.keepScreenOn,
                onClick = onKeepAwake,
                label = { Text(stringResource(R.string.option_keep_awake)) },
            )
            AssistChip(
                onClick = onFit,
                label = { Text(stringResource(R.string.action_fit)) },
            )
        }
    }
}

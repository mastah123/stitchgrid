package com.example.stitchgrid.ui.track

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.example.stitchgrid.R

/** What the tracker's three-dot menu can ask for. */
class TrackMenuActions(
    val onHighlight: () -> Unit,
    val onDimDone: () -> Unit,
    val onDirection: () -> Unit,
    val onStartFromBottom: () -> Unit,
    val onSymbols: () -> Unit,
    val onKeepAwake: () -> Unit,
    val onFit: () -> Unit,
    val onColorProgress: () -> Unit,
    val onGoal: () -> Unit,
    val onNote: () -> Unit,
    val onPreview: () -> Unit,
    val onExport: () -> Unit,
    val onDetails: () -> Unit,
)

/** The tracker's display options, as items of the three-dot menu. */
@Composable
fun ColumnScope.TrackMenuItems(state: TrackUiState, actions: TrackMenuActions, dismiss: () -> Unit) {
    val settings = state.settings
    fun run(action: () -> Unit): () -> Unit = {
        dismiss()
        action()
    }
    DropdownMenuItem(
        text = { Text(stringResource(R.string.highlight_label, stringResource(settings.highlight.labelRes()))) },
        onClick = run(actions.onHighlight),
    )
    DropdownMenuItem(
        text = { Text(stringResource(R.string.direction_label, stringResource(settings.direction.labelRes()))) },
        onClick = run(actions.onDirection),
    )
    CheckItem(R.string.option_dim, settings.dimDone, run(actions.onDimDone))
    CheckItem(R.string.option_from_bottom, settings.startFromBottom, run(actions.onStartFromBottom))
    CheckItem(R.string.option_symbols, settings.showSymbols, run(actions.onSymbols))
    CheckItem(R.string.option_keep_awake, settings.keepScreenOn, run(actions.onKeepAwake))
    DropdownMenuItem(
        text = {
            Text(stringResource(if (state.rowNotes[state.currentRow] != null) R.string.row_note_edit else R.string.row_note_add))
        },
        onClick = run(actions.onNote),
    )
    DropdownMenuItem(text = { Text(stringResource(R.string.goal_title)) }, onClick = run(actions.onGoal))
    DropdownMenuItem(text = { Text(stringResource(R.string.color_progress_title)) }, onClick = run(actions.onColorProgress))
    DropdownMenuItem(text = { Text(stringResource(R.string.action_fit)) }, onClick = run(actions.onFit))
    HorizontalDivider()
    DropdownMenuItem(text = { Text(stringResource(R.string.action_preview)) }, onClick = run(actions.onPreview))
    DropdownMenuItem(text = { Text(stringResource(R.string.menu_export)) }, onClick = run(actions.onExport))
    DropdownMenuItem(text = { Text(stringResource(R.string.action_details)) }, onClick = run(actions.onDetails))
}

@Composable
private fun CheckItem(labelRes: Int, checked: Boolean, onClick: () -> Unit) {
    DropdownMenuItem(
        text = { Text(stringResource(labelRes)) },
        leadingIcon = { Checkbox(checked = checked, onCheckedChange = null) },
        onClick = onClick,
    )
}

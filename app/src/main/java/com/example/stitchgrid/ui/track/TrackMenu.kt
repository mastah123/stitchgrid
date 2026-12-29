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
    val onDimDone: () -> Unit,
    val onSymbols: () -> Unit,
    val onKnotView: () -> Unit,
    val onKeepAwake: () -> Unit,
    val onFit: () -> Unit,
    val onColorProgress: () -> Unit,
    val onLock: () -> Unit,
    val onNote: () -> Unit,
    val onReset: () -> Unit,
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
    CheckItem(R.string.option_dim, settings.dimDone, run(actions.onDimDone))
    CheckItem(R.string.option_lock, state.locked, run(actions.onLock))
    if (!state.isBracelet) CheckItem(R.string.option_symbols, settings.showSymbols, run(actions.onSymbols))
    if (!state.isBracelet && state.threadChart != null) CheckItem(R.string.option_knot_view, settings.knotView, run(actions.onKnotView))
    CheckItem(R.string.option_keep_awake, settings.keepScreenOn, run(actions.onKeepAwake))
    DropdownMenuItem(
        text = {
            Text(stringResource(if (state.rowNotes[state.currentRow] != null) R.string.row_note_edit else R.string.row_note_add))
        },
        onClick = run(actions.onNote),
    )
    DropdownMenuItem(text = { Text(stringResource(R.string.color_progress_title)) }, onClick = run(actions.onColorProgress))
    DropdownMenuItem(text = { Text(stringResource(R.string.action_fit)) }, onClick = run(actions.onFit))
    DropdownMenuItem(text = { Text(stringResource(R.string.track_reset)) }, enabled = state.doneCount > 0, onClick = run(actions.onReset))
    HorizontalDivider()
    if (!state.isBracelet) DropdownMenuItem(text = { Text(stringResource(R.string.action_preview)) }, onClick = run(actions.onPreview))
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

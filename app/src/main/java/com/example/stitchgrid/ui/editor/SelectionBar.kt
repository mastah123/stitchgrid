package com.example.stitchgrid.ui.editor

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.AssistChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.stitchgrid.R

/** What the selection bar can ask the editor to do. */
class SelectionActions(
    val onCopy: () -> Unit,
    val onCut: () -> Unit,
    val onDelete: () -> Unit,
    val onPaste: () -> Unit,
    val onFlipHorizontal: () -> Unit,
    val onFlipVertical: () -> Unit,
    val onRotate: () -> Unit,
    val onMove: (dx: Int, dy: Int) -> Unit,
    val onSelectAll: () -> Unit,
    val onDeselect: () -> Unit,
)

/** Actions for the Select tool. Without a selection only Select all and Paste are offered. */
@Composable
fun SelectionBar(
    state: EditorUiState,
    actions: SelectionActions,
    modifier: Modifier = Modifier,
) {
    val selection = state.selection
    val has = selection != null
    Row(
        modifier = modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = if (selection != null) {
                stringResource(R.string.selection_size, selection.width, selection.height)
            } else {
                stringResource(R.string.selection_hint)
            },
            style = MaterialTheme.typography.labelLarge,
        )
        Chip(R.string.sel_all, true, actions.onSelectAll)
        Chip(R.string.sel_copy, has, actions.onCopy)
        Chip(R.string.sel_cut, has, actions.onCut)
        Chip(R.string.sel_paste, state.hasClipboard, actions.onPaste)
        Chip(R.string.sel_delete, has, actions.onDelete)
        Chip(R.string.sel_flip_h, has, actions.onFlipHorizontal)
        Chip(R.string.sel_flip_v, has, actions.onFlipVertical)
        Chip(R.string.sel_rotate, has) { actions.onRotate() }
        Chip(R.string.sel_move_up, has) { actions.onMove(0, -1) }
        Chip(R.string.sel_move_down, has) { actions.onMove(0, 1) }
        Chip(R.string.sel_move_left, has) { actions.onMove(-1, 0) }
        Chip(R.string.sel_move_right, has) { actions.onMove(1, 0) }
        Chip(R.string.sel_none, has, actions.onDeselect)
    }
}

@Composable
private fun Chip(labelRes: Int, enabled: Boolean, onClick: () -> Unit) {
    AssistChip(onClick = onClick, enabled = enabled, label = { Text(stringResource(labelRes)) })
}

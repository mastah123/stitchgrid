package com.example.stitchgrid.ui.editor

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.stitchgrid.R

/** What the selection bar can ask the editor to do. */
class SelectionActions(
    val onCopy: () -> Unit,
    val onDelete: () -> Unit,
    val onPaste: () -> Unit,
    val onFlipHorizontal: () -> Unit,
    val onFlipVertical: () -> Unit,
    val onRotate: () -> Unit,
    val onMove: (dx: Int, dy: Int) -> Unit,
    val onSelectAll: () -> Unit,
    val onDeselect: () -> Unit,
    val onInvert: () -> Unit,
    val onSelectByFill: () -> Unit,
)

/**
 * Actions for the Select tool in two rows of small icons: all, none, fill-select, invert, copy, paste, delete,
 * then rotate, flip horizontally, flip vertically and the four move arrows (left, right, up, down). Without a
 * selection only Select all, Invert, fill-select and Paste work.
 */
@Composable
fun SelectionBar(
    state: EditorUiState,
    actions: SelectionActions,
    modifier: Modifier = Modifier,
) {
    val selection = state.selection
    val has = selection != null
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = if (selection != null) {
                stringResource(R.string.selection_size, selection.width, selection.height)
            } else {
                stringResource(R.string.selection_hint)
            },
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 2.dp),
        )
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
            tonalElevation = 3.dp,
            shadowElevation = 3.dp,
            modifier = Modifier.padding(horizontal = 12.dp),
        ) {
            Column(modifier = Modifier.padding(vertical = 4.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    Action(R.string.sel_all, R.drawable.ic_sel_all, true, actions.onSelectAll)
                    Action(R.string.sel_none, R.drawable.ic_sel_none, has, actions.onDeselect)
                    ActionButton(R.string.sel_fill, R.drawable.ic_sel_fill, true, state.selectByFill, actions.onSelectByFill)
                    Action(R.string.sel_invert, R.drawable.ic_sel_invert, true, actions.onInvert)
                    Action(R.string.sel_copy, R.drawable.ic_sel_copy, has, actions.onCopy)
                    Action(R.string.sel_paste, R.drawable.ic_sel_paste, state.hasClipboard, actions.onPaste)
                    Action(R.string.sel_delete, R.drawable.ic_sel_delete, has, actions.onDelete)
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    Action(R.string.sel_rotate, R.drawable.ic_sel_rotate, has, actions.onRotate)
                    Action(R.string.sel_flip_h, R.drawable.ic_sel_flip_h, has, actions.onFlipHorizontal)
                    Action(R.string.sel_flip_v, R.drawable.ic_sel_flip_v, has, actions.onFlipVertical)
                    Action(R.string.sel_move_left, R.drawable.ic_arrow_left, has) { actions.onMove(-1, 0) }
                    Action(R.string.sel_move_right, R.drawable.ic_arrow_right, has) { actions.onMove(1, 0) }
                    Action(R.string.sel_move_up, R.drawable.ic_arrow_up, has) { actions.onMove(0, -1) }
                    Action(R.string.sel_move_down, R.drawable.ic_arrow_down, has) { actions.onMove(0, 1) }
                }
            }
        }
    }
}

@Composable
private fun Action(labelRes: Int, iconRes: Int, enabled: Boolean, onClick: () -> Unit) =
    ActionButton(labelRes, iconRes, enabled, false, onClick)

@Composable
private fun ActionButton(labelRes: Int, iconRes: Int, enabled: Boolean, highlighted: Boolean, onClick: () -> Unit) {
    IconButton(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.size(40.dp),
        colors = if (highlighted) {
            IconButtonDefaults.iconButtonColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
        } else {
            IconButtonDefaults.iconButtonColors()
        },
    ) {
        Icon(painterResource(iconRes), contentDescription = stringResource(labelRes), modifier = Modifier.size(20.dp))
    }
}

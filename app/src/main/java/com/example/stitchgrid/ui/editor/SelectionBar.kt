package com.example.stitchgrid.ui.editor

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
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

/**
 * Actions for the Select tool, as icon options in the same bar as the other tools. Without a selection only
 * Select all and Paste work. Move opens a pop-up with arrows.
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
        Pill {
            Action(R.string.sel_all, R.drawable.ic_sel_all, true, actions.onSelectAll)
            Action(R.string.sel_copy, R.drawable.ic_sel_copy, has, actions.onCopy)
            Action(R.string.sel_cut, R.drawable.ic_sel_cut, has, actions.onCut)
            Action(R.string.sel_paste, R.drawable.ic_sel_paste, state.hasClipboard, actions.onPaste)
            Action(R.string.sel_delete, R.drawable.ic_sel_delete, has, actions.onDelete)
            Action(R.string.sel_flip_h, R.drawable.ic_sel_flip_h, has, actions.onFlipHorizontal)
            Action(R.string.sel_flip_v, R.drawable.ic_sel_flip_v, has, actions.onFlipVertical)
            Action(R.string.sel_rotate, R.drawable.ic_sel_rotate, has, actions.onRotate)
            MoveAction(enabled = has, onMove = actions.onMove)
            Action(R.string.sel_none, R.drawable.ic_sel_none, has, actions.onDeselect)
        }
    }
}

@Composable
private fun Action(labelRes: Int, iconRes: Int, enabled: Boolean, onClick: () -> Unit) {
    PillOption(
        label = stringResource(labelRes),
        selected = false,
        enabled = enabled,
        onClick = onClick,
        icon = { Icon(painterResource(iconRes), contentDescription = null, modifier = Modifier.size(24.dp)) },
    )
}

/** The Move option. Tapping it opens arrows above it; each tap moves the selection one cell. */
@Composable
private fun MoveAction(enabled: Boolean, onMove: (dx: Int, dy: Int) -> Unit) {
    var open by remember { mutableStateOf(false) }
    Box {
        Action(R.string.sel_move, R.drawable.ic_sel_move, enabled) { open = true }
        if (open && enabled) {
            val lift = with(LocalDensity.current) { -(PAD_HEIGHT.roundToPx()) }
            Popup(
                alignment = Alignment.TopCenter,
                offset = IntOffset(0, lift),
                onDismissRequest = { open = false },
                properties = PopupProperties(focusable = true),
            ) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    tonalElevation = 6.dp,
                    shadowElevation = 6.dp,
                ) {
                    Column(modifier = Modifier.padding(4.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Arrow(R.string.sel_move_up, R.drawable.ic_arrow_up) { onMove(0, -1) }
                        Row {
                            Arrow(R.string.sel_move_left, R.drawable.ic_arrow_left) { onMove(-1, 0) }
                            Spacer(Modifier.size(48.dp))
                            Arrow(R.string.sel_move_right, R.drawable.ic_arrow_right) { onMove(1, 0) }
                        }
                        Arrow(R.string.sel_move_down, R.drawable.ic_arrow_down) { onMove(0, 1) }
                    }
                }
            }
        }
    }
}

@Composable
private fun Arrow(descriptionRes: Int, iconRes: Int, onClick: () -> Unit) {
    IconButton(onClick = onClick, modifier = Modifier.size(48.dp)) {
        Icon(painterResource(iconRes), contentDescription = stringResource(descriptionRes))
    }
}

/** Height of the arrow pad with its margin, so the pop-up sits just above the Move option. */
private val PAD_HEIGHT = (3 * 48 + 8 + 4).dp

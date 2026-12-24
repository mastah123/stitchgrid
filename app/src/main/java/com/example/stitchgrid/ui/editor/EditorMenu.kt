package com.example.stitchgrid.ui.editor

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.example.stitchgrid.R

/** What the editor's three-dot menu can do. */
class EditorMenuActions(
    val onExport: () -> Unit,
    val onCrop: () -> Unit,
    val onReplaceColor: () -> Unit,
    val onReference: () -> Unit,
    val onMirror: () -> Unit,
    val onTiles: () -> Unit,
    val onSymbols: () -> Unit,
    val onNumbers: () -> Unit,
    val onGrid: () -> Unit,
    val onFit: () -> Unit,
    val onCenter: () -> Unit,
    val onClear: () -> Unit,
    val onLock: () -> Unit,
    val onOutline: () -> Unit,
    val onAssistantGrid: () -> Unit,
    val onLongPressPick: () -> Unit,
)

/** The items of the editor's three-dot menu. Each item closes the menu, then acts. */
@Composable
fun ColumnScope.EditorMenuItems(state: EditorUiState, actions: EditorMenuActions, dismiss: () -> Unit) {
    MenuItem(stringResource(R.string.menu_export), dismiss = dismiss, onClick = actions.onExport)
    MenuItem(stringResource(R.string.menu_crop), dismiss = dismiss, onClick = actions.onCrop)
    MenuItem(
        stringResource(R.string.menu_replace_color),
        enabled = state.palette.size > 1,
        dismiss = dismiss,
        onClick = actions.onReplaceColor,
    )
    MenuItem(stringResource(R.string.menu_reference), dismiss = dismiss, onClick = actions.onReference)
    HorizontalDivider()
    MenuItem(
        stringResource(R.string.mirror_label, stringResource(state.mirror.labelRes())),
        dismiss = dismiss,
        onClick = actions.onMirror,
    )
    MenuItem(
        stringResource(
            R.string.tiles_label,
            if (state.tiles <= 1) stringResource(R.string.mirror_off) else stringResource(R.string.tiles_value, state.tiles),
        ),
        dismiss = dismiss,
        onClick = actions.onTiles,
    )
    if (state.craft.symbols) {
        MenuItem(stringResource(R.string.option_symbols), checked = state.showSymbols, dismiss = dismiss, onClick = actions.onSymbols)
    }
    MenuItem(stringResource(R.string.option_numbers), checked = state.showNumbers, dismiss = dismiss, onClick = actions.onNumbers)
    MenuItem(stringResource(R.string.option_grid), checked = state.showGrid, dismiss = dismiss, onClick = actions.onGrid)
    MenuItem(
        stringResource(
            R.string.assistant_grid_label,
            if (state.assistantGrid <= 0) stringResource(R.string.mirror_off) else stringResource(R.string.assistant_grid_value, state.assistantGrid),
        ),
        dismiss = dismiss,
        onClick = actions.onAssistantGrid,
    )
    MenuItem(stringResource(R.string.menu_long_press_pick), checked = state.longPressPick, dismiss = dismiss, onClick = actions.onLongPressPick)
    MenuItem(stringResource(R.string.action_fit), dismiss = dismiss, onClick = actions.onFit)
    HorizontalDivider()
    MenuItem(stringResource(R.string.menu_center), dismiss = dismiss, onClick = actions.onCenter)
    MenuItem(stringResource(R.string.menu_outline), dismiss = dismiss, onClick = actions.onOutline)
    MenuItem(stringResource(R.string.menu_clear), dismiss = dismiss, onClick = actions.onClear)
    MenuItem(stringResource(R.string.menu_lock_canvas), checked = state.canvasLocked, dismiss = dismiss, onClick = actions.onLock)
}

@Composable
private fun MenuItem(
    text: String,
    dismiss: () -> Unit,
    onClick: () -> Unit,
    enabled: Boolean = true,
    checked: Boolean? = null,
) {
    DropdownMenuItem(
        text = { Text(text) },
        enabled = enabled,
        trailingIcon = if (checked == true) {
            { Icon(Icons.Default.Check, contentDescription = null) }
        } else {
            null
        },
        onClick = {
            dismiss()
            onClick()
        },
    )
}

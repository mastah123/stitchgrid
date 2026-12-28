package com.example.stitchgrid.ui.editor

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.stitchgrid.R
import com.example.stitchgrid.domain.PatternShape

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
    val onRemoveUnused: () -> Unit,
    val onLock: () -> Unit,
    val onOutline: () -> Unit,
    val onAssistantGrid: () -> Unit,
    val onLongPressPick: () -> Unit,
)

private enum class MenuGroup(val titleRes: Int) {
    PATTERN(R.string.menu_group_pattern),
    DRAW(R.string.menu_group_draw),
    VIEW(R.string.menu_group_view),
}

/**
 * The items of the editor's three-dot menu, in three groups that open and close by tapping their title
 * (one open at a time), so the menu stays short. Each item closes the menu, then acts.
 */
@Composable
fun ColumnScope.EditorMenuItems(state: EditorUiState, actions: EditorMenuActions, dismiss: () -> Unit) {
    var open by remember { mutableStateOf<MenuGroup?>(null) }
    if (state.shape == PatternShape.BRACELET) {
        // A bracelet only has pattern items, so they are listed directly without groups.
        MenuItem(stringResource(R.string.menu_export), dismiss, actions.onExport)
        MenuItem(stringResource(R.string.menu_crop), dismiss, actions.onCrop)
        MenuItem(stringResource(R.string.menu_remove_unused), dismiss, actions.onRemoveUnused)
        MenuItem(stringResource(R.string.menu_clear), dismiss, actions.onClear)
        return
    }
    for (group in MenuGroup.entries) {
        GroupHeader(group, expanded = open == group) { open = if (open == group) null else group }
        if (open != group) continue
        when (group) {
            MenuGroup.PATTERN -> {
                MenuItem(stringResource(R.string.menu_export), dismiss, actions.onExport)
                MenuItem(stringResource(R.string.menu_crop), dismiss, actions.onCrop)
                MenuItem(stringResource(R.string.menu_center), dismiss, actions.onCenter)
                MenuItem(stringResource(R.string.menu_remove_unused), dismiss, actions.onRemoveUnused)
                MenuItem(stringResource(R.string.menu_clear), dismiss, actions.onClear)
            }
            MenuGroup.DRAW -> {
                MenuItem(
                    stringResource(R.string.mirror_label, stringResource(state.mirror.labelRes())),
                    dismiss,
                    actions.onMirror,
                )
                MenuItem(
                    stringResource(
                        R.string.tiles_label,
                        if (state.tiles <= 1) stringResource(R.string.mirror_off) else stringResource(R.string.tiles_value, state.tiles),
                    ),
                    dismiss,
                    actions.onTiles,
                )
                MenuItem(stringResource(R.string.menu_replace_color), dismiss, actions.onReplaceColor, enabled = state.palette.size > 1)
                MenuItem(stringResource(R.string.menu_outline), dismiss, actions.onOutline)
                MenuItem(stringResource(R.string.menu_long_press_pick), dismiss, actions.onLongPressPick, checked = state.longPressPick)
                MenuItem(stringResource(R.string.menu_lock_canvas), dismiss, actions.onLock, checked = state.canvasLocked)
            }
            MenuGroup.VIEW -> {
                MenuItem(stringResource(R.string.menu_reference), dismiss, actions.onReference)
                if (state.craft.symbols) {
                    MenuItem(stringResource(R.string.option_symbols), dismiss, actions.onSymbols, checked = state.showSymbols)
                }
                MenuItem(stringResource(R.string.option_numbers), dismiss, actions.onNumbers, checked = state.showNumbers)
                MenuItem(stringResource(R.string.option_grid), dismiss, actions.onGrid, checked = state.showGrid)
                MenuItem(
                    stringResource(
                        R.string.assistant_grid_label,
                        if (state.assistantGrid <= 0) stringResource(R.string.mirror_off) else stringResource(R.string.assistant_grid_value, state.assistantGrid),
                    ),
                    dismiss,
                    actions.onAssistantGrid,
                )
                MenuItem(stringResource(R.string.action_fit), dismiss, actions.onFit)
            }
        }
        HorizontalDivider()
    }
}

@Composable
private fun GroupHeader(group: MenuGroup, expanded: Boolean, onClick: () -> Unit) {
    DropdownMenuItem(
        text = { Text(stringResource(group.titleRes), fontWeight = FontWeight.SemiBold) },
        trailingIcon = {
            Icon(
                painterResource(if (expanded) R.drawable.ic_arrow_up else R.drawable.ic_arrow_down),
                contentDescription = null,
                modifier = Modifier.size(18.dp),
            )
        },
        onClick = onClick,
    )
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
        modifier = Modifier.padding(start = 12.dp),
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

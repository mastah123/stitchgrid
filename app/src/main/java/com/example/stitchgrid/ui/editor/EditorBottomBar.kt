package com.example.stitchgrid.ui.editor

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import com.example.stitchgrid.ui.Dimens
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.stitchgrid.R
import com.example.stitchgrid.domain.editor.Tool
import com.example.stitchgrid.domain.export.KnotKind

/** Pencil, eraser, picker, line, area and layers. Icons only; each one has a description for screen readers. */
@Composable
fun EditorBottomBar(
    state: EditorUiState,
    onTool: (Tool) -> Unit,
    onDeselect: () -> Unit,
    onWandWhole: (Boolean) -> Unit,
    onLayers: () -> Unit,
    modifier: Modifier = Modifier,
    bracelet: Boolean = false,
    onArrowActivate: () -> Unit = {},
    onArrowChoose: (KnotKind) -> Unit = {},
    onArrowDeselect: () -> Unit = {},
) {
    val current = state.tool.group()
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .height(Dimens.BottomBarHeight)
            .padding(horizontal = 8.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        GroupButton(ToolGroup.DRAW, state, current, onTool, onDeselect, showMore = !bracelet)
        GroupButton(ToolGroup.ERASE, state, current, onTool, onDeselect, showMore = !bracelet)
        if (bracelet) ArrowsButton(state.knotArrow, state.lastKnotArrow, onArrowActivate, onArrowChoose, onArrowDeselect)
        GroupButton(ToolGroup.PICK, state, current, onTool, onDeselect)
        // A bracelet has no lines, areas or layers: its knots come from the strings.
        if (!bracelet) {
            GroupButton(ToolGroup.SHAPE, state, current, onTool, onDeselect)
            GroupButton(ToolGroup.AREA, state, current, onTool, onDeselect, onWandWhole)
            LayersButton(onLayers)
        }
    }
}

/**
 * Bracelet only, like a tool: a tap starts arrow mode with the last arrow and opens the four arrows to choose
 * from; a tap while it is on ends it. It shows the arrow it will tie.
 */
@Composable
private fun ArrowsButton(
    chosen: KnotKind?,
    last: KnotKind,
    onActivate: () -> Unit,
    onChoose: (KnotKind) -> Unit,
    onDeselect: () -> Unit,
) {
    var menuOpen by remember { mutableStateOf(false) }
    val description = stringResource(R.string.knot_arrows_button)
    val active = chosen != null
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(if (active) MaterialTheme.colorScheme.primaryContainer else Color.Transparent)
            .clickable(role = Role.Button) {
                if (active) {
                    onDeselect()
                } else {
                    onActivate()
                    menuOpen = true
                }
            }
            .semantics {
                contentDescription = description
                selected = active
            },
        contentAlignment = Alignment.Center,
    ) {
        CompositionLocalProvider(
            LocalContentColor provides if (active) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
        ) { ArrowIcon(chosen ?: last) }
        DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
            for (kind in KnotKind.entries) {
                val label = stringResource(kind.labelRes())
                IconButton(
                    onClick = {
                        onChoose(kind)
                        menuOpen = false
                    },
                    modifier = Modifier.size(48.dp).semantics { contentDescription = label },
                    colors = if (chosen == kind) {
                        IconButtonDefaults.iconButtonColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                    } else {
                        IconButtonDefaults.iconButtonColors()
                    },
                ) { ArrowIcon(kind) }
            }
        }
    }
}

/** Opens the layer list. It is not a tool, so it is never shown as active. */
@Composable
private fun LayersButton(onClick: () -> Unit) {
    val description = stringResource(R.string.layers_button)
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_layers),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun GroupButton(
    group: ToolGroup,
    state: EditorUiState,
    current: ToolGroup,
    onTool: (Tool) -> Unit,
    onDeselect: () -> Unit,
    onWandWhole: (Boolean) -> Unit = {},
    showMore: Boolean = true,
) {
    var menuOpen by remember { mutableStateOf(false) }
    val active = state.toolActive && current == group && state.knotArrow == null
    val tool = if (active) state.tool else group.tools.first()
    val description = stringResource(if (active) tool.labelRes() else group.label)
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(if (active) MaterialTheme.colorScheme.primaryContainer else Color.Transparent)
            .clickable(role = Role.Button) {
                if (group == ToolGroup.AREA) {
                    if (!active) onTool(if (current == group) state.tool else group.tools.first())
                    menuOpen = true
                } else if (active) {
                    onDeselect()
                } else {
                    onTool(if (current == group) state.tool else group.tools.first())
                }
            }
            .semantics {
                contentDescription = description
                selected = active
            },
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(if (active) tool.iconRes() else group.icon),
            contentDescription = null,
            tint = if (active) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (group == ToolGroup.AREA) {
            DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                val wandOn = active && state.tool == Tool.WAND
                AreaItem(R.drawable.ic_tool_wand, R.string.tool_wand, wandOn && !state.wandWhole) {
                    onWandWhole(false)
                    onTool(Tool.WAND)
                    menuOpen = false
                }
                AreaItem(R.drawable.ic_tool_wand_all, R.string.tool_wand_all, wandOn && state.wandWhole) {
                    onWandWhole(true)
                    onTool(Tool.WAND)
                    menuOpen = false
                }
                AreaItem(R.drawable.ic_tool_lasso, R.string.tool_lasso_line, active && state.tool == Tool.LASSO_LINE) {
                    onTool(Tool.LASSO_LINE)
                    menuOpen = false
                }
                AreaItem(R.drawable.ic_tool_lasso_fill, R.string.tool_lasso, active && state.tool == Tool.LASSO) {
                    onTool(Tool.LASSO)
                    menuOpen = false
                }
                AreaItem(R.drawable.ic_tool_area, R.string.tool_box, active && state.tool == Tool.SELECT) {
                    onTool(Tool.SELECT)
                    menuOpen = false
                }
            }
        }
        if (group.hasOptions && showMore) {
            val marker = MaterialTheme.colorScheme.onSurfaceVariant
            Canvas(modifier = Modifier.align(Alignment.BottomEnd).padding(end = 6.dp, bottom = 6.dp).size(7.dp)) {
                val path = Path().apply {
                    moveTo(size.width, 0f)
                    lineTo(size.width, size.height)
                    lineTo(0f, size.height)
                    close()
                }
                drawPath(path, marker)
            }
        }
    }
}

/** One icon of the area tool list. */
@Composable
private fun AreaItem(iconRes: Int, labelRes: Int, selected: Boolean, onClick: () -> Unit) {
    IconButton(
        onClick = onClick,
        modifier = Modifier.size(48.dp),
        colors = if (selected) {
            IconButtonDefaults.iconButtonColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
        } else {
            IconButtonDefaults.iconButtonColors()
        },
    ) {
        Icon(painterResource(iconRes), contentDescription = stringResource(labelRes), modifier = Modifier.size(24.dp))
    }
}

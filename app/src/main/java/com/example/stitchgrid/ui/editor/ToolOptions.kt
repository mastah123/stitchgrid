package com.example.stitchgrid.ui.editor

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.stitchgrid.R
import com.example.stitchgrid.domain.PartialKind
import com.example.stitchgrid.domain.editor.Brush
import com.example.stitchgrid.domain.editor.Tool

/** The options for the active tool group, shown above the bottom bar. */
@Composable
fun ToolOptions(
    state: EditorUiState,
    onTool: (Tool) -> Unit,
    onBrushSize: (Int) -> Unit,
    onPartialKind: (PartialKind) -> Unit,
    onFilled: () -> Unit,
    selectionActions: SelectionActions,
    modifier: Modifier = Modifier,
) {
    val group = state.tool.group()
    if (!state.toolActive || !group.hasOptions) return
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        if (state.tool == Tool.PARTIAL || state.tool == Tool.BACKSTITCH) StitchToolOptions(state, onPartialKind)
        when (group) {
            ToolGroup.DRAW -> Pill {
                BrushSizes(state.brushSize, selectedTool = state.tool == Tool.PENCIL) {
                    onBrushSize(it)
                    onTool(Tool.PENCIL)
                }
                ToolOption(Tool.FILL, state, onTool)
                if (state.craft.halfAndQuarterStitches) ToolOption(Tool.PARTIAL, state, onTool)
            }

            ToolGroup.ERASE -> Pill { BrushSizes(state.brushSize, selectedTool = true, onSelect = onBrushSize) }

            ToolGroup.SHAPE -> Pill {
                ToolOption(Tool.LINE, state, onTool)
                ToolOption(Tool.RECTANGLE, state, onTool)
                ToolOption(Tool.CIRCLE, state, onTool)
                ToolOption(Tool.ELLIPSE, state, onTool)
                if (state.craft.backstitch) ToolOption(Tool.BACKSTITCH, state, onTool)
                if (state.tool == Tool.RECTANGLE || state.tool == Tool.CIRCLE || state.tool == Tool.ELLIPSE) {
                    PillOption(
                        label = stringResource(R.string.option_filled),
                        selected = state.filledShapes,
                        onClick = onFilled,
                    )
                }
            }

            ToolGroup.AREA -> {
                Pill {
                    ToolOption(Tool.WAND, state, onTool)
                    ToolOption(Tool.LASSO, state, onTool)
                    ToolOption(Tool.SELECT, state, onTool)
                    if (state.tool == Tool.WAND) {
                        PillOption(
                            label = stringResource(R.string.wand_touching),
                            selected = !state.wandWhole,
                            onClick = { selectionActions.onWandWhole(false) },
                        )
                        PillOption(
                            label = stringResource(R.string.wand_whole),
                            selected = state.wandWhole,
                            onClick = { selectionActions.onWandWhole(true) },
                        )
                    }
                }
                SelectionBar(state, selectionActions)
            }
            ToolGroup.PICK -> Unit
        }
    }
}

@Composable
private fun ToolOption(tool: Tool, state: EditorUiState, onTool: (Tool) -> Unit) {
    PillOption(
        label = stringResource(tool.labelRes()),
        selected = state.tool == tool,
        onClick = { onTool(tool) },
        icon = {
            Icon(painterResource(tool.iconRes()), contentDescription = null, modifier = Modifier.size(24.dp))
        },
    )
}

@Composable
private fun BrushSizes(current: Int, selectedTool: Boolean, onSelect: (Int) -> Unit) {
    for (size in Brush.MIN_SIZE..Brush.MAX_SIZE) {
        val side = stringResource(R.string.brush_size, size)
        PillOption(
            label = side,
            selected = selectedTool && current == size,
            onClick = { onSelect(size) },
            icon = {
                // A small square that grows with the brush, so the sizes can be told apart at a glance.
                Box(modifier = Modifier.size((6 + 4 * size).dp).background(LocalContentColor.current))
            },
            iconSize = 24.dp,
        )
    }
}

/** A rounded bar that holds the options and scrolls sideways when they do not fit. */
@Composable
internal fun Pill(content: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .padding(horizontal = 16.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 8.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) { content() }
    }
}

@Composable
internal fun PillOption(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    enabled: Boolean = true,
    icon: (@Composable () -> Unit)? = null,
    iconSize: Dp = 24.dp,
    showLabel: Boolean = true,
    horizontalPadding: Dp = 14.dp,
) {
    val base = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
    val tint = if (enabled) base else base.copy(alpha = 0.38f)
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(16.dp))
            .selectable(selected = selected, enabled = enabled, role = Role.RadioButton, onClick = onClick)
            .semantics { if (!showLabel) contentDescription = label }
            .padding(horizontal = horizontalPadding, vertical = 6.dp),
    ) {
        if (icon != null) {
            Box(modifier = Modifier.size(iconSize), contentAlignment = Alignment.Center) {
                CompositionLocalProvider(LocalContentColor provides tint) { icon() }
            }
        }
        if (showLabel) Text(text = label, style = MaterialTheme.typography.labelMedium, color = tint)
    }
}

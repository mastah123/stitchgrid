package com.example.stitchgrid.ui.editor

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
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

/** Pencil, eraser, picker, color, line and area. Icons only; each one has a description for screen readers. */
@Composable
fun EditorBottomBar(
    state: EditorUiState,
    onTool: (Tool) -> Unit,
    onDeselect: () -> Unit,
    onColor: () -> Unit,
    modifier: Modifier = Modifier,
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
        GroupButton(ToolGroup.DRAW, state, current, onTool, onDeselect)
        GroupButton(ToolGroup.ERASE, state, current, onTool, onDeselect)
        GroupButton(ToolGroup.PICK, state, current, onTool, onDeselect)
        ColorButton(state, onColor)
        GroupButton(ToolGroup.SHAPE, state, current, onTool, onDeselect)
        GroupButton(ToolGroup.AREA, state, current, onTool, onDeselect)
    }
}

@Composable
private fun GroupButton(
    group: ToolGroup,
    state: EditorUiState,
    current: ToolGroup,
    onTool: (Tool) -> Unit,
    onDeselect: () -> Unit,
) {
    val active = state.toolActive && current == group
    val tool = if (active) state.tool else group.tools.first()
    val description = stringResource(if (active) tool.labelRes() else group.label)
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(if (active) MaterialTheme.colorScheme.primaryContainer else Color.Transparent)
            .clickable(role = Role.Button) { if (active) onDeselect() else onTool(if (current == group) state.tool else group.tools.first()) }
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
        if (group.hasOptions) {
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

/** A circle in the current color. It opens the color dialog. */
@Composable
private fun ColorButton(state: EditorUiState, onClick: () -> Unit) {
    val color = state.palette.getOrNull(state.selectedColor)
    val description = stringResource(R.string.editor_color_button)
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(if (color != null) Color(color.argb) else Color.Transparent)
                .border(2.dp, MaterialTheme.colorScheme.outline, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            if (color == null) Icon(Icons.Default.Add, contentDescription = null)
        }
    }
}


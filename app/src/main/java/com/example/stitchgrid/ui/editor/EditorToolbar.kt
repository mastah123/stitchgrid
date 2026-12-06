package com.example.stitchgrid.ui.editor

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.AssistChip
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.stitchgrid.R
import com.example.stitchgrid.domain.PartialKind
import com.example.stitchgrid.domain.editor.Tool

/** Two scrollable rows: the drawing tools, then undo/redo and view options. */
@Composable
fun EditorToolbar(
    state: EditorUiState,
    onTool: (Tool) -> Unit,
    onPartialKind: (PartialKind) -> Unit,
    onUndo: () -> Unit,
    onRedo: () -> Unit,
    onMirror: () -> Unit,
    onFilled: () -> Unit,
    onSymbols: () -> Unit,
    onGrid: () -> Unit,
    onNumbers: () -> Unit,
    selectionActions: SelectionActions,
    onFit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Tool.entries.forEach { tool ->
                FilterChip(
                    selected = state.tool == tool,
                    onClick = { onTool(tool) },
                    label = { Text(stringResource(tool.labelRes())) },
                )
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        if (state.tool == Tool.PARTIAL || state.tool == Tool.BACKSTITCH) {
            StitchToolOptions(state, onPartialKind)
            Spacer(modifier = Modifier.height(4.dp))
        }
        if (state.tool == Tool.SELECT) {
            SelectionBar(state, selectionActions)
            Spacer(modifier = Modifier.height(4.dp))
        }
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            AssistChip(
                onClick = onUndo,
                enabled = state.canUndo,
                label = { Text(stringResource(R.string.action_undo)) },
            )
            AssistChip(
                onClick = onRedo,
                enabled = state.canRedo,
                label = { Text(stringResource(R.string.action_redo)) },
            )
            AssistChip(
                onClick = onMirror,
                label = {
                    Text(stringResource(R.string.mirror_label, stringResource(state.mirror.labelRes())))
                },
            )
            if (state.tool == Tool.RECTANGLE) {
                FilterChip(
                    selected = state.filledShapes,
                    onClick = onFilled,
                    label = { Text(stringResource(R.string.option_filled)) },
                )
            }
            FilterChip(
                selected = state.showSymbols,
                onClick = onSymbols,
                label = { Text(stringResource(R.string.option_symbols)) },
            )
            FilterChip(
                selected = state.showNumbers,
                onClick = onNumbers,
                label = { Text(stringResource(R.string.option_numbers)) },
            )
            FilterChip(
                selected = state.showGrid,
                onClick = onGrid,
                label = { Text(stringResource(R.string.option_grid)) },
            )
            AssistChip(
                onClick = onFit,
                label = { Text(stringResource(R.string.action_fit)) },
            )
        }
    }
}

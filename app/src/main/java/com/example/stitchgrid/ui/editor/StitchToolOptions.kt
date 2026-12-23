package com.example.stitchgrid.ui.editor

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.stitchgrid.R
import com.example.stitchgrid.domain.PartialKind
import com.example.stitchgrid.domain.editor.Tool

/** Options for the half/quarter stitch tool (which part of the cell) and a hint for the backstitch tool. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StitchToolOptions(
    state: EditorUiState,
    onPartialKind: (PartialKind) -> Unit,
    modifier: Modifier = Modifier,
) {
    // The choices wrap onto a second line, so all of them are visible without scrolling.
    FlowRow(
        modifier = modifier.padding(horizontal = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(0.dp),
    ) {
        if (state.tool == Tool.PARTIAL) {
            PartialKind.entries.forEach { kind ->
                FilterChip(
                    selected = state.partialKind == kind,
                    onClick = { onPartialKind(kind) },
                    label = { Text(stringResource(kind.labelRes())) },
                )
            }
        } else {
            Text(
                text = stringResource(R.string.backstitch_hint),
                style = MaterialTheme.typography.labelLarge,
            )
        }
    }
}

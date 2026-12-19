package com.example.stitchgrid.ui.editor

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.stitchgrid.R
import com.example.stitchgrid.domain.PartialKind
import com.example.stitchgrid.domain.editor.Tool

/** Options for the half/quarter stitch tool (which part of the cell) and a hint for the backstitch tool. */
@Composable
fun StitchToolOptions(
    state: EditorUiState,
    onPartialKind: (PartialKind) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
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

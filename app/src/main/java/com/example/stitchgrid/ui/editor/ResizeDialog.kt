package com.example.stitchgrid.ui.editor

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.stitchgrid.R
import com.example.stitchgrid.domain.Anchor
import com.example.stitchgrid.domain.PatternRules
import com.example.stitchgrid.ui.SizeField

@Composable
fun ResizeDialog(
    currentWidth: Int,
    currentHeight: Int,
    onDismiss: () -> Unit,
    onResize: (width: Int, height: Int, anchorX: Anchor, anchorY: Anchor) -> Unit,
) {
    var widthText by rememberSaveable { mutableStateOf(currentWidth.toString()) }
    var heightText by rememberSaveable { mutableStateOf(currentHeight.toString()) }
    var anchorXName by rememberSaveable { mutableStateOf(Anchor.START.name) }
    var anchorYName by rememberSaveable { mutableStateOf(Anchor.START.name) }

    val width = PatternRules.parseSize(widthText)
    val height = PatternRules.parseSize(heightText)
    val changed = width != null && height != null && (width != currentWidth || height != currentHeight)
    val shrinks = width != null && height != null && (width < currentWidth || height < currentHeight)
    val anchorX = Anchor.valueOf(anchorXName)
    val anchorY = Anchor.valueOf(anchorYName)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.resize_title)) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = stringResource(R.string.resize_current, currentWidth, currentHeight),
                    style = MaterialTheme.typography.bodyMedium,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    SizeField(widthText, R.string.field_width, { widthText = it }, Modifier.weight(1f))
                    SizeField(heightText, R.string.field_height, { heightText = it }, Modifier.weight(1f))
                }
                AnchorRow(
                    title = R.string.resize_keep_horizontal,
                    labels = listOf(R.string.anchor_left, R.string.anchor_center, R.string.anchor_right),
                    selected = anchorX,
                    onSelect = { anchorXName = it.name },
                )
                AnchorRow(
                    title = R.string.resize_keep_vertical,
                    labels = listOf(R.string.anchor_top, R.string.anchor_center, R.string.anchor_bottom),
                    selected = anchorY,
                    onSelect = { anchorYName = it.name },
                )
                if (shrinks) {
                    Text(
                        text = stringResource(R.string.resize_shrink_warning),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = changed,
                onClick = { if (width != null && height != null) onResize(width, height, anchorX, anchorY) },
            ) { Text(stringResource(R.string.action_resize)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) }
        },
    )
}

@Composable
private fun AnchorRow(
    title: Int,
    labels: List<Int>,
    selected: Anchor,
    onSelect: (Anchor) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(text = stringResource(title), style = MaterialTheme.typography.labelLarge)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Anchor.entries.forEachIndexed { i, anchor ->
                FilterChip(
                    selected = anchor == selected,
                    onClick = { onSelect(anchor) },
                    label = { Text(stringResource(labels[i])) },
                )
            }
        }
    }
}

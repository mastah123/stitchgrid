package com.example.stitchgrid.ui.create

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.clickable
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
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
import com.example.stitchgrid.domain.PatternRules
import com.example.stitchgrid.domain.PatternShape
import com.example.stitchgrid.ui.SizeField
import com.example.stitchgrid.ui.importer.ImportMode

/** Asks whether the picture is pixel art (grid found automatically) or a normal picture. */
@Composable
fun ImportTypeDialog(onDismiss: () -> Unit, onChoose: (ImportMode) -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.create_import_type_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                TypeCard(R.string.create_import_pixel_art, R.string.create_import_pixel_art_hint) {
                    onChoose(ImportMode.PIXEL_ART)
                }
                TypeCard(R.string.create_import_normal, R.string.create_import_normal_hint) {
                    onChoose(ImportMode.NORMAL)
                }
            }
        },
        confirmButton = {},
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) } },
    )
}

@Composable
private fun TypeCard(titleRes: Int, hintRes: Int, onClick: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(stringResource(titleRes), style = MaterialTheme.typography.titleMedium)
            Text(
                stringResource(hintRes),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/** Width and height for a free-size rectangular canvas. */
@Composable
fun CustomSizeDialog(
    initialWidth: Int,
    initialHeight: Int,
    onDismiss: () -> Unit,
    onConfirm: (width: Int, height: Int) -> Unit,
) {
    var widthText by rememberSaveable { mutableStateOf(initialWidth.toString()) }
    var heightText by rememberSaveable { mutableStateOf(initialHeight.toString()) }
    val width = PatternRules.parseSize(widthText)
    val height = PatternRules.parseSize(heightText)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.create_custom)) },
        text = {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                SizeField(widthText, R.string.field_width, { widthText = it }, Modifier.weight(1f))
                SizeField(heightText, R.string.field_height, { heightText = it }, Modifier.weight(1f))
            }
        },
        confirmButton = {
            TextButton(
                onClick = { if (width != null && height != null) onConfirm(width, height) },
                enabled = width != null && height != null,
            ) { Text(stringResource(R.string.action_create)) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) } },
    )
}

/** One size for a circular canvas (diameter) or a hexagonal one (width; the height follows). */
@Composable
fun ShapeSizeDialog(
    shape: PatternShape,
    onDismiss: () -> Unit,
    onConfirm: (width: Int, height: Int) -> Unit,
) {
    var sizeText by rememberSaveable { mutableStateOf(DEFAULT_SHAPE_SIZE.toString()) }
    val width = PatternRules.parseSize(sizeText)
    val height = width?.let { shape.heightFor(it).coerceIn(PatternRules.MIN_SIZE, PatternRules.MAX_SIZE) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(stringResource(if (shape == PatternShape.CIRCLE) R.string.create_circle else R.string.create_hexagon))
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SizeField(
                    value = sizeText,
                    labelRes = if (shape == PatternShape.CIRCLE) R.string.field_diameter else R.string.field_width,
                    onValueChange = { sizeText = it },
                    modifier = Modifier.fillMaxWidth(),
                )
                if (shape == PatternShape.HEXAGON && width != null && height != null) {
                    Text(
                        stringResource(R.string.shape_hexagon_size, width, height),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { if (width != null && height != null) onConfirm(width, height) },
                enabled = width != null && height != null,
            ) { Text(stringResource(R.string.action_create)) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) } },
    )
}

private const val DEFAULT_SHAPE_SIZE = 29

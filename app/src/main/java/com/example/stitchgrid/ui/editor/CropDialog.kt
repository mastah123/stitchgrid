package com.example.stitchgrid.ui.editor

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton

import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.stitchgrid.R
import com.example.stitchgrid.domain.CropMargins
import com.example.stitchgrid.domain.CropSide
import com.example.stitchgrid.domain.PaletteColor

/**
 * Full-screen crop: drag the frame edges or use the buttons to add (+) or remove (-) rows and
 * columns on each side.
 */
@Composable
fun CropDialog(
    width: Int,
    height: Int,
    cells: ShortArray,
    palette: List<PaletteColor>,
    onDismiss: () -> Unit,
    onApply: (CropMargins) -> Unit,
    bracelet: Boolean = false,
) {
    var margins by remember { mutableStateOf(CropMargins()) }
    val valid = margins.isValid(width, height)
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.surface) {
            Column(modifier = Modifier.fillMaxSize().systemBarsPadding()) {
                // Cancel and Save sit in the top bar so no system bar or small screen can hide them.
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) }
                    Text(
                        stringResource(R.string.crop_title),
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.weight(1f).padding(horizontal = 8.dp),
                    )
                    Button(onClick = { onApply(margins) }, enabled = valid && !margins.isEmpty) {
                        Text(stringResource(R.string.crop_apply))
                    }
                }
                HorizontalDivider()
                Column(
                    modifier = Modifier.weight(1f).padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(
                        stringResource(R.string.crop_size, margins.newWidth(width), margins.newHeight(height)),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    CropPreview(
                        width = width,
                        height = height,
                        cells = cells,
                        palette = palette,
                        margins = margins,
                        onMargins = { margins = it },
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        bracelet = bracelet,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Stepper(R.string.anchor_left, CropSide.LEFT, margins, width, height, { margins = it }, Modifier.weight(1f))
                        Stepper(R.string.anchor_right, CropSide.RIGHT, margins, width, height, { margins = it }, Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Stepper(R.string.anchor_top, CropSide.TOP, margins, width, height, { margins = it }, Modifier.weight(1f))
                        Stepper(R.string.anchor_bottom, CropSide.BOTTOM, margins, width, height, { margins = it }, Modifier.weight(1f))
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (margins.removes()) {
                            Text(
                                stringResource(R.string.resize_shrink_warning),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error,
                                modifier = Modifier.weight(1f),
                            )
                        } else {
                            Spacer(Modifier.weight(1f))
                        }
                        TextButton(onClick = { margins = CropMargins() }, enabled = !margins.isEmpty) {
                            Text(stringResource(R.string.crop_reset))
                        }
                    }
                    // Keeps the last row clear of the navigation buttons.
                    Spacer(Modifier.navigationBarsPadding())
                }
            }
        }
    }
}

@Composable
private fun Stepper(
    label: Int,
    side: CropSide,
    margins: CropMargins,
    width: Int,
    height: Int,
    onMargins: (CropMargins) -> Unit,
    modifier: Modifier = Modifier,
) {
    val value = margins.get(side)
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
        OutlinedButton(onClick = { onMargins(margins.with(side, value - 1, width, height)) }) { Text("−") }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(stringResource(label), style = MaterialTheme.typography.labelMedium)
            Text(if (value > 0) "+$value" else value.toString(), style = MaterialTheme.typography.titleMedium)
        }
        OutlinedButton(onClick = { onMargins(margins.with(side, value + 1, width, height)) }) { Text("+") }
    }
}

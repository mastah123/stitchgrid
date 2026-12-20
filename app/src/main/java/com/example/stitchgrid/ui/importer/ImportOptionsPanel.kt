package com.example.stitchgrid.ui.importer

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.stitchgrid.R
import com.example.stitchgrid.domain.PatternRules
import com.example.stitchgrid.domain.SymbolPool

/** Size options: automatic size or grid detection, or a chosen longest side. */
@Composable
fun SizeOptions(ui: ImportReady, viewModel: ImportViewModel, modifier: Modifier = Modifier) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        ToggleRow(
            if (ui.pixelArt) R.string.import_grid_detect else R.string.import_size_auto,
            ui.autoSize,
            onChange = viewModel::setAutoSize,
        )
        if (ui.pixelArt && ui.autoSize) {
            val grid = ui.detectedGrid
            Text(
                text = if (grid != null) {
                    stringResource(R.string.import_grid_found, grid.columns, grid.rows)
                } else {
                    stringResource(R.string.import_grid_not_found)
                },
                style = MaterialTheme.typography.bodyMedium,
                color = if (grid != null || ui.busy) {
                    MaterialTheme.colorScheme.onSurfaceVariant
                } else {
                    MaterialTheme.colorScheme.error
                },
            )
        }
        if (!ui.autoSize) {
            Text(stringResource(R.string.import_size_label, ui.longSide), style = MaterialTheme.typography.bodyMedium)
            Slider(
                value = ui.longSide.toFloat(),
                onValueChange = { viewModel.setLongSide(it.toInt()) },
                valueRange = ImportViewModel.MIN_SIDE.toFloat()..PatternRules.MAX_SIZE.toFloat(),
            )
        }
    }
}

/** Color options: how many colors, and matching to DMC threads. */
@Composable
fun ColorOptions(ui: ImportReady, viewModel: ImportViewModel, modifier: Modifier = Modifier) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        ToggleRow(R.string.import_colors_auto, ui.autoColors, onChange = viewModel::setAutoColors)
        if (!ui.autoColors) {
            Text(stringResource(R.string.import_colors_label, ui.colorCount), style = MaterialTheme.typography.bodyMedium)
            Slider(
                value = ui.colorCount.toFloat(),
                onValueChange = { viewModel.setColorCount(it.toInt()) },
                valueRange = ImportViewModel.MIN_COLORS.toFloat()..SymbolPool.MAX_COLORS.toFloat(),
            )
        }
        ToggleRow(
            labelRes = R.string.import_match_threads,
            checked = ui.matchThreads,
            enabled = ui.threadsAvailable,
            onChange = viewModel::setMatchThreads,
        )
    }
}

/** Clean-up options: dithering and background removal. */
@Composable
fun CleanupOptions(ui: ImportReady, viewModel: ImportViewModel, modifier: Modifier = Modifier) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        ToggleRow(R.string.import_dither, ui.dither, onChange = viewModel::setDither)
        ToggleRow(R.string.import_remove_bg, ui.removeBackground, onChange = viewModel::setRemoveBackground)
        if (ui.removeBackground) {
            Text(stringResource(R.string.import_bg_tolerance, ui.tolerance), style = MaterialTheme.typography.bodyMedium)
            Slider(
                value = ui.tolerance.toFloat(),
                onValueChange = { viewModel.setTolerance(it.toInt()) },
                valueRange = 1f..ImportViewModel.MAX_TOLERANCE.toFloat(),
            )
        }
    }
}

@Composable
private fun ToggleRow(
    labelRes: Int,
    checked: Boolean,
    enabled: Boolean = true,
    onChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(stringResource(labelRes), style = MaterialTheme.typography.bodyLarge)
        Switch(checked = checked, onCheckedChange = onChange, enabled = enabled)
    }
}

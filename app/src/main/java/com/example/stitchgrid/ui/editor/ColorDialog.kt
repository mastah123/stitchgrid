package com.example.stitchgrid.ui.editor

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.stitchgrid.R
import com.example.stitchgrid.domain.ColorMath
import com.example.stitchgrid.domain.PaletteColor
import com.example.stitchgrid.domain.ThreadColor

private const val DEFAULT_NEW_COLOR = -0x2CD0D1 // 0xFFD32F2F

/**
 * Adds a color (custom, or from the DMC list) when [initial] is null, otherwise edits or removes
 * that color. Removing only works for colors the pattern does not use; the caller checks that.
 */
@Composable
fun ColorDialog(
    initial: PaletteColor?,
    threadColors: List<ThreadColor>,
    onDismiss: () -> Unit,
    onLoadThreads: () -> Unit,
    onAddCustom: (argb: Int) -> Unit,
    onAddThread: (ThreadColor) -> Unit,
    onSaveEdit: (argb: Int) -> Unit,
    onRemove: () -> Unit,
) {
    val isAdding = initial == null
    var showThreads by rememberSaveable { mutableStateOf(false) }
    var touched by rememberSaveable { mutableStateOf(false) }

    val startArgb = initial?.argb ?: DEFAULT_NEW_COLOR
    val startHsv = remember { ColorMath.argbToHsv(startArgb) }
    var hue by rememberSaveable { mutableStateOf(startHsv[0]) }
    var saturation by rememberSaveable { mutableStateOf(startHsv[1]) }
    var brightness by rememberSaveable { mutableStateOf(startHsv[2]) }
    var hex by rememberSaveable { mutableStateOf(ColorMath.toHex(startArgb)) }

    // Keep the stored color exactly as it was until the person actually changes it.
    val resultArgb = if (!touched && initial != null) initial.argb else ColorMath.hsvToArgb(hue, saturation, brightness)

    LaunchedEffect(showThreads) {
        if (showThreads) onLoadThreads()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(stringResource(if (isAdding) R.string.color_dialog_add_title else R.string.color_dialog_edit_title))
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (isAdding) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = !showThreads,
                            onClick = { showThreads = false },
                            label = { Text(stringResource(R.string.color_tab_custom)) },
                        )
                        FilterChip(
                            selected = showThreads,
                            onClick = { showThreads = true },
                            label = { Text(stringResource(R.string.color_tab_dmc)) },
                        )
                    }
                }
                if (showThreads) {
                    ThreadList(threadColors = threadColors, onPick = onAddThread)
                } else {
                    CustomColorPicker(
                        argb = resultArgb,
                        hue = hue,
                        saturation = saturation,
                        brightness = brightness,
                        hex = hex,
                        showRemoveHint = !isAdding,
                        onHue = {
                            hue = it
                            touched = true
                            hex = ColorMath.toHex(ColorMath.hsvToArgb(hue, saturation, brightness))
                        },
                        onSaturation = {
                            saturation = it
                            touched = true
                            hex = ColorMath.toHex(ColorMath.hsvToArgb(hue, saturation, brightness))
                        },
                        onBrightness = {
                            brightness = it
                            touched = true
                            hex = ColorMath.toHex(ColorMath.hsvToArgb(hue, saturation, brightness))
                        },
                        onHex = { typed ->
                            val clean = typed.filter { c -> c.isLetterOrDigit() }.take(6).uppercase()
                            hex = clean
                            ColorMath.parseHex(clean)?.let { parsed ->
                                val hsv = ColorMath.argbToHsv(parsed)
                                hue = hsv[0]
                                saturation = hsv[1]
                                brightness = hsv[2]
                                touched = true
                            }
                        },
                    )
                }
            }
        },
        confirmButton = {
            if (!showThreads) {
                TextButton(
                    onClick = { if (isAdding) onAddCustom(resultArgb) else onSaveEdit(resultArgb) },
                ) {
                    Text(stringResource(if (isAdding) R.string.action_add else R.string.action_save))
                }
            }
        },
        dismissButton = {
            Row {
                if (!isAdding) {
                    TextButton(onClick = onRemove) { Text(stringResource(R.string.color_remove)) }
                }
                TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) }
            }
        },
    )
}

@Composable
private fun CustomColorPicker(
    argb: Int,
    hue: Float,
    saturation: Float,
    brightness: Float,
    hex: String,
    showRemoveHint: Boolean,
    onHue: (Float) -> Unit,
    onSaturation: (Float) -> Unit,
    onBrightness: (Float) -> Unit,
    onHex: (String) -> Unit,
) {
    val previewDescription = stringResource(R.string.color_preview, ColorMath.toHex(argb))
    Column(
        modifier = Modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Color(argb))
                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(8.dp))
                .semantics { contentDescription = previewDescription },
        )
        SliderRow(stringResource(R.string.color_hue), hue, 0f..360f, onHue)
        SliderRow(stringResource(R.string.color_saturation), saturation, 0f..1f, onSaturation)
        SliderRow(stringResource(R.string.color_brightness), brightness, 0f..1f, onBrightness)
        OutlinedTextField(
            value = hex,
            onValueChange = onHex,
            label = { Text(stringResource(R.string.color_hex)) },
            prefix = { Text("#") },
            singleLine = true,
            isError = ColorMath.parseHex(hex) == null,
            modifier = Modifier.fillMaxWidth(),
        )
        if (showRemoveHint) {
            Text(
                text = stringResource(R.string.color_remove_hint),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun SliderRow(
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onChange: (Float) -> Unit,
) {
    Column {
        Text(text = label, style = MaterialTheme.typography.labelLarge)
        Slider(value = value, onValueChange = onChange, valueRange = range)
    }
}

@Composable
private fun ThreadList(threadColors: List<ThreadColor>, onPick: (ThreadColor) -> Unit) {
    var query by rememberSaveable { mutableStateOf("") }
    val filtered = remember(threadColors, query) {
        if (query.isBlank()) {
            threadColors
        } else {
            threadColors.filter { it.code.contains(query, ignoreCase = true) || it.name.contains(query, ignoreCase = true) }
        }
    }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            label = { Text(stringResource(R.string.dmc_search)) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        if (filtered.isEmpty()) {
            Text(
                text = stringResource(R.string.dmc_empty),
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(vertical = 16.dp),
            )
        } else {
            LazyColumn(modifier = Modifier.heightIn(max = 300.dp)) {
                items(filtered) { thread ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .clickable { onPick(thread) },
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(thread.argb))
                                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(6.dp)),
                        )
                        Text(
                            text = stringResource(R.string.thread_row, thread.brand, thread.code, thread.name),
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                }
            }
        }
        Text(
            text = stringResource(R.string.dmc_note),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

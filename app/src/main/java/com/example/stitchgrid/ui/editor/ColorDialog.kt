package com.example.stitchgrid.ui.editor

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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

private const val TAB_PICKER = 0
private const val TAB_PALETTE = 1
private const val TAB_RECENT = 2

/**
 * Adds a color when [initial] is null: pick one, choose a DMC thread (Palette tab) or reuse a color
 * of this pattern (Recent tab). Otherwise edits or removes [initial]. Removing only works for colors
 * the pattern does not use; the caller checks that.
 */
@Composable
fun ColorDialog(
    initial: PaletteColor?,
    threadColors: List<ThreadColor>,
    recent: List<PaletteColor>,
    onDismiss: () -> Unit,
    onLoadThreads: () -> Unit,
    onAddCustom: (argb: Int) -> Unit,
    onAddThread: (ThreadColor) -> Unit,
    onSelectRecent: (Int) -> Unit,
    onSaveEdit: (argb: Int) -> Unit,
    onRemove: () -> Unit,
) {
    val isAdding = initial == null
    var tab by rememberSaveable { mutableIntStateOf(TAB_PICKER) }
    var touched by rememberSaveable { mutableStateOf(false) }

    val startArgb = initial?.argb ?: DEFAULT_NEW_COLOR
    val startHsv = remember { ColorMath.argbToHsv(startArgb) }
    var hue by rememberSaveable { mutableStateOf(startHsv[0]) }
    var saturation by rememberSaveable { mutableStateOf(startHsv[1]) }
    var brightness by rememberSaveable { mutableStateOf(startHsv[2]) }
    var hex by rememberSaveable { mutableStateOf(ColorMath.toHex(startArgb)) }

    // Keep the stored color exactly as it was until the person actually changes it.
    val resultArgb = if (!touched && initial != null) initial.argb else ColorMath.hsvToArgb(hue, saturation, brightness)

    LaunchedEffect(tab) {
        if (tab == TAB_PALETTE) onLoadThreads()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(stringResource(if (isAdding) R.string.color_dialog_add_title else R.string.color_dialog_edit_title))
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (isAdding) {
                    TabRow(selectedTabIndex = tab) {
                        Tab(selected = tab == TAB_PICKER, onClick = { tab = TAB_PICKER }, text = { Text(stringResource(R.string.color_tab_picker)) })
                        Tab(selected = tab == TAB_PALETTE, onClick = { tab = TAB_PALETTE }, text = { Text(stringResource(R.string.color_tab_palette)) })
                        Tab(selected = tab == TAB_RECENT, onClick = { tab = TAB_RECENT }, text = { Text(stringResource(R.string.color_tab_recent)) })
                    }
                }
                when (if (isAdding) tab else TAB_PICKER) {
                    TAB_PALETTE -> ThreadList(threadColors = threadColors, onPick = onAddThread)
                    TAB_RECENT -> RecentColors(recent = recent, onPick = onSelectRecent)
                    else -> ColorPickerPanel(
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
                        onSaturationBrightness = { s, b ->
                            saturation = s
                            brightness = b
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
            if (!isAdding || tab == TAB_PICKER) {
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
                TextButton(onClick = onDismiss) {
                    Text(stringResource(if (isAdding) R.string.action_close else R.string.action_cancel))
                }
            }
        },
    )
}

/** The colors already in this pattern, to pick one again. */
@Composable
private fun RecentColors(recent: List<PaletteColor>, onPick: (Int) -> Unit) {
    if (recent.isEmpty()) {
        Text(
            text = stringResource(R.string.color_recent_empty),
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(vertical = 16.dp),
        )
        return
    }
    LazyVerticalGrid(
        columns = GridCells.Adaptive(52.dp),
        modifier = Modifier.heightIn(max = 280.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        itemsIndexed(recent) { index, color ->
            val label = if (color.code != null) {
                "${color.brand.orEmpty()} ${color.code}".trim()
            } else {
                "#" + ColorMath.toHex(color.argb)
            }
            val description = stringResource(R.string.palette_swatch_description, index + 1, label)
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(color.argb))
                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(8.dp))
                    .clickable { onPick(index) }
                    .semantics { contentDescription = description },
            )
        }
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

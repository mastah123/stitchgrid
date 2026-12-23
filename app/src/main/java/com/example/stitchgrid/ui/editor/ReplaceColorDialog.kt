package com.example.stitchgrid.ui.editor

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.stitchgrid.R
import com.example.stitchgrid.domain.ColorMath
import com.example.stitchgrid.domain.PaletteColor
import com.example.stitchgrid.domain.ThreadColor

/**
 * Picks the palette color to replace and the color that takes its place: another palette color or
 * a new custom one (made with the color picker, which is added to the palette).
 */
@Composable
fun ReplaceColorDialog(
    palette: List<PaletteColor>,
    initialFrom: Int,
    threadColors: List<ThreadColor>,
    onLoadThreads: () -> Unit,
    onDismiss: () -> Unit,
    onReplace: (from: Int, to: Int) -> Unit,
    onReplaceCustom: (from: Int, argb: Int) -> Unit,
) {
    var from by rememberSaveable { mutableIntStateOf(initialFrom.coerceIn(0, palette.lastIndex)) }
    var to by rememberSaveable { mutableIntStateOf(if (palette.size > 1) (initialFrom + 1) % palette.size else 0) }
    var customArgb by rememberSaveable { mutableStateOf<Int?>(null) }
    var toCustom by rememberSaveable { mutableStateOf(false) }
    var showPicker by rememberSaveable { mutableStateOf(false) }
    val custom = customArgb
    val valid = from in palette.indices && if (toCustom) custom != null else from != to && to in palette.indices

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.replace_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(stringResource(R.string.replace_from), style = MaterialTheme.typography.labelLarge)
                ColorChoices(palette, from, onSelect = { from = it })
                Text(stringResource(R.string.replace_to), style = MaterialTheme.typography.labelLarge)
                ColorChoices(palette, if (toCustom) -1 else to, { to = it; toCustom = false }) {
                    CustomSwatch(custom, toCustom) { showPicker = true }
                }
                Text(
                    text = stringResource(R.string.replace_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = valid,
                onClick = { if (toCustom && custom != null) onReplaceCustom(from, custom) else onReplace(from, to) },
            ) {
                Text(stringResource(R.string.action_replace))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) }
        },
    )
    if (showPicker) {
        ColorDialog(
            initial = null,
            threadColors = threadColors,
            recent = palette,
            onDismiss = { showPicker = false },
            onLoadThreads = onLoadThreads,
            onAddCustom = { argb ->
                customArgb = argb
                toCustom = true
                showPicker = false
            },
            onAddThread = { thread ->
                customArgb = thread.argb
                toCustom = true
                showPicker = false
            },
            onSelectRecent = { index ->
                to = index
                toCustom = false
                showPicker = false
            },
            onSaveEdit = {},
            onRemove = {},
        )
    }
}

/** The last choice of the "With" row: a new custom color. Shows "+" until one has been picked. */
@Composable
private fun CustomSwatch(argb: Int?, selected: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(8.dp)
    val description = stringResource(R.string.replace_custom)
    Box(
        modifier = Modifier
            .size(44.dp)
            .clip(shape)
            .background(if (argb != null) Color(argb) else MaterialTheme.colorScheme.surfaceVariant)
            .border(
                width = if (selected) 3.dp else 1.dp,
                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                shape = shape,
            )
            .clickable(role = Role.RadioButton, onClick = onClick)
            .semantics {
                contentDescription = description
                this.selected = selected
            },
        contentAlignment = Alignment.Center,
    ) {
        if (argb == null) Text("+", style = MaterialTheme.typography.titleLarge)
    }
}

@Composable
private fun ColorChoices(
    palette: List<PaletteColor>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    trailing: (@Composable () -> Unit)? = null,
) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        if (trailing != null) item { trailing() }
        itemsIndexed(palette) { index, color ->
            val shape = RoundedCornerShape(8.dp)
            val isSelected = index == selectedIndex
            val description = stringResource(R.string.palette_swatch_description, index + 1, "#" + ColorMath.toHex(color.argb))
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(shape)
                    .background(Color(color.argb))
                    .border(
                        width = if (isSelected) 3.dp else 1.dp,
                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                        shape = shape,
                    )
                    .clickable(role = Role.RadioButton) { onSelect(index) }
                    .semantics {
                        contentDescription = description
                        this.selected = isSelected
                    },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = color.symbol,
                    style = MaterialTheme.typography.titleMedium,
                    color = if (ColorMath.isLight(color.argb)) Color.Black else Color.White,
                )
            }
        }
    }
}

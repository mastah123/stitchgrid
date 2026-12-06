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

/** Picks two palette colors: the one to replace and the one that takes its place. */
@Composable
fun ReplaceColorDialog(
    palette: List<PaletteColor>,
    initialFrom: Int,
    onDismiss: () -> Unit,
    onReplace: (from: Int, to: Int) -> Unit,
) {
    var from by rememberSaveable { mutableIntStateOf(initialFrom.coerceIn(0, palette.lastIndex)) }
    var to by rememberSaveable { mutableIntStateOf(if (palette.size > 1) (initialFrom + 1) % palette.size else 0) }
    val valid = from != to && from in palette.indices && to in palette.indices

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.replace_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(stringResource(R.string.replace_from), style = MaterialTheme.typography.labelLarge)
                ColorChoices(palette, from) { from = it }
                Text(stringResource(R.string.replace_to), style = MaterialTheme.typography.labelLarge)
                ColorChoices(palette, to) { to = it }
                Text(
                    text = stringResource(R.string.replace_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
        confirmButton = {
            TextButton(enabled = valid, onClick = { onReplace(from, to) }) {
                Text(stringResource(R.string.action_replace))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) }
        },
    )
}

@Composable
private fun ColorChoices(palette: List<PaletteColor>, selectedIndex: Int, onSelect: (Int) -> Unit) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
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

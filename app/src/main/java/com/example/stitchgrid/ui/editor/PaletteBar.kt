package com.example.stitchgrid.ui.editor

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.stitchgrid.R
import com.example.stitchgrid.domain.ColorMath
import com.example.stitchgrid.domain.PaletteColor

/** The pattern's colors. Tap to select, long press to edit. */
@Composable
fun PaletteBar(
    palette: List<PaletteColor>,
    selectedIndex: Int,
    showSymbols: Boolean,
    onSelect: (Int) -> Unit,
    onAdd: () -> Unit,
    onEdit: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (palette.isEmpty()) {
            Text(
                text = stringResource(R.string.palette_empty_hint),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f),
            )
        } else {
            LazyRow(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                itemsIndexed(palette) { index, color ->
                    Swatch(
                        color = color,
                        number = index + 1,
                        selected = index == selectedIndex,
                        showSymbol = showSymbols,
                        onClick = { onSelect(index) },
                        onLongClick = { onEdit(index) },
                    )
                }
            }
        }
        Spacer(modifier = Modifier.width(8.dp))
        FilledTonalIconButton(onClick = onAdd) {
            Icon(Icons.Default.Add, contentDescription = stringResource(R.string.palette_add))
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun Swatch(
    color: PaletteColor,
    number: Int,
    selected: Boolean,
    showSymbol: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
) {
    val shape = RoundedCornerShape(8.dp)
    val label = if (color.code != null) {
        "${color.brand.orEmpty()} ${color.code}".trim()
    } else {
        "#" + ColorMath.toHex(color.argb)
    }
    val description = stringResource(R.string.palette_swatch_description, number, label)
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(shape)
            .background(Color(color.argb))
            .border(
                width = if (selected) 3.dp else 1.dp,
                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                shape = shape,
            )
            .combinedClickable(
                onLongClickLabel = stringResource(R.string.palette_edit_action),
                onClick = onClick,
                onLongClick = onLongClick,
            )
            .semantics {
                contentDescription = description
                this.selected = selected
            },
        contentAlignment = Alignment.Center,
    ) {
        if (showSymbol) {
            Text(
                text = color.symbol,
                style = MaterialTheme.typography.titleMedium,
                color = if (ColorMath.isLight(color.argb)) Color.Black else Color.White,
            )
        }
    }
}

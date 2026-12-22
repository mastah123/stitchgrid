package com.example.stitchgrid.ui.editor

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.stitchgrid.R
import com.example.stitchgrid.domain.ColorMath
import com.example.stitchgrid.domain.PaletteColor

/**
 * The pattern's colors as a row of circles that scrolls sideways. Tap to select, long press to
 * edit. The arrow underneath hides or shows the row.
 */
@Composable
fun ColorStrip(
    palette: List<PaletteColor>,
    selectedIndex: Int,
    showSymbols: Boolean,
    expanded: Boolean,
    onToggle: () -> Unit,
    onSelect: (Int) -> Unit,
    onEdit: (Int) -> Unit,
    onColor: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.92f))) {
        if (expanded) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                AddColorButton(palette.getOrNull(selectedIndex), onColor)
                if (palette.isEmpty()) {
                    Text(
                        text = stringResource(R.string.palette_empty_hint),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(end = 16.dp, top = 8.dp, bottom = 8.dp),
                    )
                } else LazyRow(
                    modifier = Modifier.weight(1f),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    itemsIndexed(palette) { index, color ->
                        ColorCircle(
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
        }
        val toggleLabel = stringResource(if (expanded) R.string.strip_hide else R.string.strip_show)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(20.dp)
                .clickable(role = Role.Button, onClick = onToggle)
                .semantics { contentDescription = toggleLabel },
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(if (expanded) R.drawable.ic_expand_less else R.drawable.ic_expand_more),
                contentDescription = null,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ColorCircle(
    color: PaletteColor,
    number: Int,
    selected: Boolean,
    showSymbol: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
) {
    val label = if (color.code != null) {
        "${color.brand.orEmpty()} ${color.code}".trim()
    } else {
        "#" + ColorMath.toHex(color.argb)
    }
    val description = stringResource(R.string.palette_swatch_description, number, label)
    Box(
        modifier = Modifier
            .size(34.dp)
            .clip(CircleShape)
            .background(Color(color.argb))
            .border(
                width = if (selected) 3.dp else 1.dp,
                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                shape = CircleShape,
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
                style = MaterialTheme.typography.labelLarge,
                color = if (ColorMath.isLight(color.argb)) Color.Black else Color.White,
            )
        }
    }
}

/** A circle in the current color, at the start of the strip. It opens the color dialog. */
@Composable
private fun AddColorButton(current: PaletteColor?, onClick: () -> Unit) {
    val description = stringResource(R.string.editor_color_button)
    Box(
        modifier = Modifier
            .padding(start = 12.dp, end = 4.dp)
            .size(34.dp)
            .clip(CircleShape)
            .background(if (current != null) Color(current.argb) else Color.Transparent)
            .border(2.dp, MaterialTheme.colorScheme.outline, CircleShape)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        Icon(Icons.Default.Add, contentDescription = null, tint = MaterialTheme.colorScheme.outline)
    }
}

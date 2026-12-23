package com.example.stitchgrid.ui.editor

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.stitchgrid.R
import com.example.stitchgrid.domain.PartialKind
import com.example.stitchgrid.domain.editor.Tool

/**
 * Options for the half/quarter stitch tool: six icons in a card, one per part of the cell. For the
 * backstitch tool, a hint in a card of the same look.
 */
@Composable
fun StitchToolOptions(
    state: EditorUiState,
    onPartialKind: (PartialKind) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (state.tool == Tool.PARTIAL) {
        Box(modifier = modifier) {
            Pill {
                PartialKind.entries.forEach { kind ->
                    PillOption(
                        label = stringResource(kind.labelRes()),
                        selected = state.partialKind == kind,
                        onClick = { onPartialKind(kind) },
                        icon = {
                            Icon(painterResource(kind.iconRes()), contentDescription = null, modifier = Modifier.size(28.dp))
                        },
                        iconSize = 28.dp,
                        showLabel = false,
                        horizontalPadding = 8.dp,
                    )
                }
            }
        }
    } else {
        Box(
            modifier = modifier
                .padding(horizontal = 16.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant),
        ) {
            Text(
                text = stringResource(R.string.backstitch_hint),
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
            )
        }
    }
}

private fun PartialKind.iconRes(): Int = when (this) {
    PartialKind.HALF_SLASH -> R.drawable.ic_partial_slash
    PartialKind.HALF_BACKSLASH -> R.drawable.ic_partial_backslash
    PartialKind.QUARTER_TOP_LEFT -> R.drawable.ic_partial_top_left
    PartialKind.QUARTER_TOP_RIGHT -> R.drawable.ic_partial_top_right
    PartialKind.QUARTER_BOTTOM_LEFT -> R.drawable.ic_partial_bottom_left
    PartialKind.QUARTER_BOTTOM_RIGHT -> R.drawable.ic_partial_bottom_right
}

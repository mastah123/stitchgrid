package com.example.stitchgrid.ui.track

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.stitchgrid.R
import com.example.stitchgrid.ui.Dimens

/** The current row and its note, shown as a small card over the canvas. */
@Composable
fun TrackRowInfo(state: TrackUiState, modifier: Modifier = Modifier) {
    val rowLabel = stringResource(R.string.row_label, state.rowNumber, state.height)
    val note = state.rowNotes[state.currentRow]
    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.92f),
        shadowElevation = 3.dp,
        modifier = modifier.padding(horizontal = 12.dp),
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
            Text(text = rowLabel, style = MaterialTheme.typography.titleSmall)
            val knots = state.knotRows.getOrNull(state.currentRow)
            if (!knots.isNullOrEmpty()) {
                Text(text = knots, style = MaterialTheme.typography.bodySmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
            if (note != null) {
                Text(
                    text = note,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (state.locked) {
                Text(
                    text = stringResource(R.string.track_lock_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

/** Arrows move the highlight; the check buttons mark the cell, the row or the column done. */
@Composable
fun TrackBottomBar(
    onColumn: (Int) -> Unit,
    onRow: (Int) -> Unit,
    onCheckCell: () -> Unit,
    onCheckRow: () -> Unit,
    onCheckColumn: () -> Unit,
    modifier: Modifier = Modifier,
    bracelet: Boolean = false,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .height(Dimens.BottomBarHeight)
            .padding(horizontal = 4.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BarButton(painterResource(R.drawable.ic_arrow_up), R.string.row_up) { onRow(-1) }
        BarButton(painterResource(R.drawable.ic_arrow_down), R.string.row_down) { onRow(1) }
        BarButton(painterResource(R.drawable.ic_arrow_left), R.string.column_left) { onColumn(-1) }
        BarButton(painterResource(R.drawable.ic_arrow_right), R.string.column_right) { onColumn(1) }
        BarButton(rememberVectorPainter(Icons.Default.Check), R.string.check_cell, onCheckCell)
        // A bracelet is ticked knot by knot.
        if (!bracelet) {
            BarButton(painterResource(R.drawable.ic_check_row), R.string.check_row, onCheckRow)
            BarButton(painterResource(R.drawable.ic_check_column), R.string.check_column, onCheckColumn)
        }
    }
}

@Composable
private fun BarButton(icon: Painter, descriptionRes: Int, onClick: () -> Unit) {
    val description = stringResource(descriptionRes)
    Box(
        modifier = Modifier
            .size(44.dp)
            .clip(CircleShape)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        Icon(painter = icon, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

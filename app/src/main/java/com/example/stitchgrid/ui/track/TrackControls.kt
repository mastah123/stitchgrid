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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.stitchgrid.R
import com.example.stitchgrid.ui.Dimens

/** The current row and its note, shown as a small card over the canvas. */
@Composable
fun TrackRowInfo(state: TrackUiState, modifier: Modifier = Modifier) {
    val rowLabel = stringResource(
        if (state.movesRight) R.string.row_label_right else R.string.row_label_left,
        state.rowNumber,
        state.height,
    )
    val note = state.rowNotes[state.currentRow]
    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.92f),
        shadowElevation = 3.dp,
        modifier = modifier.padding(horizontal = 12.dp),
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
            Text(text = rowLabel, style = MaterialTheme.typography.titleSmall)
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

/** Previous row, next row, mark row done, row note and lock, as icons like the editor's bottom bar. */
@Composable
fun TrackBottomBar(
    state: TrackUiState,
    onPreviousRow: () -> Unit,
    onNextRow: () -> Unit,
    onMarkRow: () -> Unit,
    onLock: () -> Unit,
    onNote: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val hasNote = state.rowNotes[state.currentRow] != null
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .height(Dimens.BottomBarHeight)
            .padding(horizontal = 8.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BarButton(painterResource(R.drawable.ic_arrow_left), R.string.row_previous, false, onPreviousRow)
        BarButton(painterResource(R.drawable.ic_arrow_right), R.string.row_next, false, onNextRow)
        BarButton(rememberVectorPainter(Icons.Default.Check), R.string.row_mark_done, false, onMarkRow)
        BarButton(
            painterResource(R.drawable.ic_note),
            if (hasNote) R.string.row_note_edit else R.string.row_note_add,
            hasNote,
            onNote,
        )
        BarButton(painterResource(R.drawable.ic_lock), R.string.option_lock, state.locked, onLock)
    }
}

@Composable
private fun BarButton(icon: Painter, descriptionRes: Int, active: Boolean, onClick: () -> Unit) {
    val description = stringResource(descriptionRes)
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(if (active) MaterialTheme.colorScheme.primaryContainer else Color.Transparent)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics {
                contentDescription = description
                selected = active
            },
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = icon,
            contentDescription = null,
            tint = if (active) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

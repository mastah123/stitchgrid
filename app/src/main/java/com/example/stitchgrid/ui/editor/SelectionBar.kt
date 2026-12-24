package com.example.stitchgrid.ui.editor

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.stitchgrid.R

/** What the selection bar can ask the editor to do. */
class SelectionActions(
    val onCopy: () -> Unit,
    val onDelete: () -> Unit,
    val onPaste: () -> Unit,
    val onFlipHorizontal: () -> Unit,
    val onFlipVertical: () -> Unit,
    val onRotate: () -> Unit,
    val onMove: (dx: Int, dy: Int) -> Unit,
    val onSelectAll: () -> Unit,
    val onDeselect: () -> Unit,
    val onInvert: () -> Unit,
)

/**
 * Actions for the area tools in a bar with two pages (swipe sideways): all, none, invert, copy, paste, delete,
 * then rotate, flip horizontally, flip vertically and the four move arrows. Without a selection only Select all,
 * Invert and Paste work.
 */
@Composable
fun SelectionBar(
    state: EditorUiState,
    actions: SelectionActions,
    modifier: Modifier = Modifier,
) {
    val selection = state.selection
    val has = selection != null
    val pager = rememberPagerState(pageCount = { 2 })
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        tonalElevation = 3.dp,
        shadowElevation = 3.dp,
        modifier = modifier.padding(horizontal = 12.dp).fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(top = 8.dp, bottom = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = if (selection != null) {
                    stringResource(R.string.selection_size, selection.width, selection.height)
                } else {
                    stringResource(R.string.selection_hint)
                },
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 16.dp),
            )
            HorizontalPager(state = pager, modifier = Modifier.fillMaxWidth()) { page ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    if (page == 0) {
                        Action(R.string.sel_all, R.drawable.ic_sel_all, true, actions.onSelectAll)
                        Action(R.string.sel_none, R.drawable.ic_sel_none, has, actions.onDeselect)
                        Action(R.string.sel_invert, R.drawable.ic_sel_invert, true, actions.onInvert)
                        Action(R.string.sel_copy, R.drawable.ic_sel_copy, has, actions.onCopy)
                        Action(R.string.sel_paste, R.drawable.ic_sel_paste, state.hasClipboard, actions.onPaste)
                        Action(R.string.sel_delete, R.drawable.ic_sel_delete, has, actions.onDelete)
                    } else {
                        Action(R.string.sel_rotate, R.drawable.ic_sel_rotate, has, actions.onRotate)
                        Action(R.string.sel_flip_h, R.drawable.ic_sel_flip_h, has, actions.onFlipHorizontal)
                        Action(R.string.sel_flip_v, R.drawable.ic_sel_flip_v, has, actions.onFlipVertical)
                        Action(R.string.sel_move_left, R.drawable.ic_arrow_left, has) { actions.onMove(-1, 0) }
                        Action(R.string.sel_move_right, R.drawable.ic_arrow_right, has) { actions.onMove(1, 0) }
                        Action(R.string.sel_move_up, R.drawable.ic_arrow_up, has) { actions.onMove(0, -1) }
                        Action(R.string.sel_move_down, R.drawable.ic_arrow_down, has) { actions.onMove(0, 1) }
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(top = 4.dp)) {
                for (i in 0 until 2) {
                    val color = if (pager.currentPage == i) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                    Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(color))
                }
            }
        }
    }
}

@Composable
private fun Action(labelRes: Int, iconRes: Int, enabled: Boolean, onClick: () -> Unit) {
    val base = MaterialTheme.colorScheme.onSurfaceVariant
    val tint = if (enabled) base else base.copy(alpha = 0.38f)
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .width(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(vertical = 4.dp),
    ) {
        Icon(painterResource(iconRes), contentDescription = null, tint = tint, modifier = Modifier.size(22.dp))
        Text(stringResource(labelRes), style = MaterialTheme.typography.labelSmall, color = tint, maxLines = 1, overflow = TextOverflow.Clip)
    }
}

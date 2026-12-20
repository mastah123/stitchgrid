package com.example.stitchgrid.ui.library

import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.example.stitchgrid.R
import com.example.stitchgrid.domain.PatternSummary
import com.example.stitchgrid.domain.capabilities

/** What the menu of one pattern can do. */
class PatternActions(
    val onPreview: () -> Unit,
    val onDetails: () -> Unit,
    val onTrack: () -> Unit,
    val onExport: () -> Unit,
    val onMove: () -> Unit,
    val onRename: () -> Unit,
    val onDuplicate: (copyName: String) -> Unit,
    val onDelete: () -> Unit,
    val onFavorite: (favorite: Boolean) -> Unit,
)

/** The three-dot menu of a pattern, shared by the card and the list row. */
@Composable
fun PatternMenu(expanded: Boolean, onDismiss: () -> Unit, summary: PatternSummary, actions: PatternActions) {
    val copyName = stringResource(R.string.library_copy_name, summary.name)
    DropdownMenu(expanded = expanded, onDismissRequest = onDismiss) {
        if (summary.craftType.capabilities().tracking) {
            Item(R.string.action_track, onDismiss, actions.onTrack)
        }
        Item(if (summary.favorite) R.string.fav_remove else R.string.fav_add, onDismiss) {
            actions.onFavorite(!summary.favorite)
        }
        Item(R.string.action_preview, onDismiss, actions.onPreview)
        Item(R.string.menu_export, onDismiss, actions.onExport)
        Item(R.string.action_details, onDismiss, actions.onDetails)
        Item(R.string.action_move, onDismiss, actions.onMove)
        Item(R.string.action_rename, onDismiss, actions.onRename)
        Item(R.string.action_duplicate, onDismiss) { actions.onDuplicate(copyName) }
        Item(R.string.action_delete, onDismiss, actions.onDelete)
    }
}

@Composable
private fun Item(labelRes: Int, dismiss: () -> Unit, onClick: () -> Unit) {
    DropdownMenuItem(
        text = { Text(stringResource(labelRes)) },
        onClick = {
            dismiss()
            onClick()
        },
    )
}

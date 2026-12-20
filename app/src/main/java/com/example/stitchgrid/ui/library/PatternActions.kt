package com.example.stitchgrid.ui.library

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.stitchgrid.R
import com.example.stitchgrid.domain.PatternSummary
import com.example.stitchgrid.domain.capabilities

/** What the menu of one pattern can do. */
class PatternActions(
    val onPreview: () -> Unit,
    val onDetails: () -> Unit,
    val onTrack: () -> Unit,
    val onExport: () -> Unit,
    val onExportFile: () -> Unit,
    val onMove: () -> Unit,
    val onRename: () -> Unit,
    val onDuplicate: (copyName: String) -> Unit,
    val onDelete: () -> Unit,
    val onFavorite: (favorite: Boolean) -> Unit,
)

/** The menu of a pattern, shown as a bottom sheet. Shared by the card and the list row. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PatternMenu(expanded: Boolean, onDismiss: () -> Unit, summary: PatternSummary, actions: PatternActions) {
    if (!expanded) return
    val copyName = stringResource(R.string.library_copy_name, summary.name)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    ) {
        SheetContent(summary) {
            if (summary.craftType.capabilities().tracking) {
                Item(rememberVectorPainter(Icons.Default.PlayArrow), R.string.action_track, onDismiss, actions.onTrack)
            }
            Item(
                painterResource(if (summary.favorite) R.drawable.ic_star_outline else R.drawable.ic_star),
                if (summary.favorite) R.string.fav_remove else R.string.fav_add,
                onDismiss,
            ) { actions.onFavorite(!summary.favorite) }
            Item(painterResource(R.drawable.ic_menu_eye), R.string.action_preview, onDismiss, actions.onPreview)
            Item(rememberVectorPainter(Icons.Default.Share), R.string.menu_export, onDismiss, actions.onExport)
            Item(painterResource(R.drawable.ic_menu_file), R.string.action_export_file, onDismiss, actions.onExportFile)
            Item(painterResource(R.drawable.ic_menu_folder), R.string.action_folder, onDismiss, actions.onMove)
            Item(rememberVectorPainter(Icons.Default.Edit), R.string.action_rename, onDismiss, actions.onRename)
            Item(painterResource(R.drawable.ic_sel_copy), R.string.action_duplicate, onDismiss) { actions.onDuplicate(copyName) }
            Item(rememberVectorPainter(Icons.Default.Delete), R.string.action_delete, onDismiss, actions.onDelete)
            Item(rememberVectorPainter(Icons.Default.Info), R.string.action_details, onDismiss, actions.onDetails)
        }
    }
}

@Composable
private fun SheetContent(summary: PatternSummary, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).navigationBarsPadding().padding(bottom = 16.dp),
    ) {
        Text(
            text = summary.name,
            style = MaterialTheme.typography.titleMedium,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp),
        )
        content()
    }
}

@Composable
private fun Item(icon: Painter, labelRes: Int, dismiss: () -> Unit, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .clickable {
                dismiss()
                onClick()
            }
            .padding(horizontal = 24.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null)
        Spacer(Modifier.width(24.dp))
        Text(stringResource(labelRes), style = MaterialTheme.typography.bodyLarge)
    }
}

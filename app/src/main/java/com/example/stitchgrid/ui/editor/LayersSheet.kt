package com.example.stitchgrid.ui.editor

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.stitchgrid.R
import com.example.stitchgrid.domain.Layers

/** What the layer panel can ask the editor to do. */
class LayerActions(
    val onSelect: (Int) -> Unit,
    val onAdd: () -> Unit,
    val onDelete: (Int) -> Unit,
    val onMove: (index: Int, delta: Int) -> Unit,
    val onVisible: (Int) -> Unit,
    val onLocked: (Int) -> Unit,
    val onRename: (Int, String) -> Unit,
)

/** The layer list, top layer first. Tap a layer to draw on it; the selected one shows more actions. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LayersSheet(state: EditorUiState, actions: LayerActions, onDismiss: () -> Unit) {
    var renaming by remember { mutableStateOf<Int?>(null) }
    var deleting by remember { mutableStateOf<Int?>(null) }
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(modifier = Modifier.padding(horizontal = 16.dp).padding(bottom = 24.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    stringResource(R.string.layers_title),
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.weight(1f),
                )
                IconButton(onClick = actions.onAdd) {
                    Icon(Icons.Default.Add, contentDescription = stringResource(R.string.layers_add))
                }
            }
            Text(
                stringResource(R.string.layers_hint),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 8.dp),
            )
            for (index in state.layers.indices.reversed()) {
                val layer = state.layers[index]
                val selected = index == state.activeLayer
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface)
                        .clickable { actions.onSelect(index) },
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RowIcon(
                            painter = painterResource(R.drawable.ic_menu_eye),
                            description = stringResource(if (layer.visible) R.string.layer_hide else R.string.layer_show),
                            on = layer.visible,
                        ) { actions.onVisible(index) }
                        Text(layer.name, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                        RowIcon(
                            painter = painterResource(R.drawable.ic_lock),
                            description = stringResource(if (layer.locked) R.string.layer_unlock else R.string.layer_lock),
                            on = layer.locked,
                        ) { actions.onLocked(index) }
                    }
                    if (selected) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                        ) {
                            RowIcon(rememberVectorPainter(Icons.Default.Edit), stringResource(R.string.layer_rename), true) { renaming = index }
                            RowIcon(
                                painterResource(R.drawable.ic_arrow_up),
                                stringResource(R.string.layer_move_up),
                                index < state.layers.lastIndex,
                            ) { actions.onMove(index, 1) }
                            RowIcon(
                                painterResource(R.drawable.ic_arrow_down),
                                stringResource(R.string.layer_move_down),
                                index > 0,
                            ) { actions.onMove(index, -1) }
                            RowIcon(rememberVectorPainter(Icons.Default.Delete), stringResource(R.string.layer_delete), true) { deleting = index }
                        }
                    }
                }
            }
        }
    }
    renaming?.let { index ->
        RenameLayerDialog(
            initial = state.layers.getOrNull(index)?.name.orEmpty(),
            onDismiss = { renaming = null },
            onSave = {
                renaming = null
                actions.onRename(index, it)
            },
        )
    }
    deleting?.let { index ->
        AlertDialog(
            onDismissRequest = { deleting = null },
            title = { Text(stringResource(R.string.layer_delete_title)) },
            text = { Text(stringResource(R.string.layer_delete_body)) },
            confirmButton = {
                TextButton(onClick = {
                    deleting = null
                    actions.onDelete(index)
                }) { Text(stringResource(R.string.action_delete)) }
            },
            dismissButton = { TextButton(onClick = { deleting = null }) { Text(stringResource(R.string.action_cancel)) } },
        )
    }
}

/** An icon button that looks dimmed when [on] is false. */
@Composable
private fun RowIcon(painter: Painter, description: String, on: Boolean, onClick: () -> Unit) {
    IconButton(onClick = onClick) {
        Icon(
            painter = painter,
            contentDescription = description,
            modifier = Modifier.size(24.dp).alpha(if (on) 1f else 0.35f),
        )
    }
}

@Composable
private fun RenameLayerDialog(initial: String, onDismiss: () -> Unit, onSave: (String) -> Unit) {
    var text by remember { mutableStateOf(initial) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.layer_rename)) },
        text = {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it.take(Layers.MAX_NAME_LENGTH) },
                label = { Text(stringResource(R.string.layer_name_label)) },
                singleLine = true,
            )
        },
        confirmButton = {
            TextButton(onClick = { onSave(text) }, enabled = text.isNotBlank()) { Text(stringResource(R.string.action_save)) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) } },
    )
}

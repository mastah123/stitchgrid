package com.example.stitchgrid.ui.editor

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Surface
import androidx.compose.runtime.key
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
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
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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

/**
 * The layer list in a panel that slides in from the right, top layer first, each with a small
 * picture of what is on it. Tap a layer to draw on it; the selected one shows more actions.
 */
@Composable
fun LayersSheet(state: EditorUiState, actions: LayerActions, onDismiss: () -> Unit) {
    var renaming by remember { mutableStateOf<Int?>(null) }
    var deleting by remember { mutableStateOf<Int?>(null) }
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false),
    ) {
      Row(modifier = Modifier.fillMaxSize()) {
        Box(modifier = Modifier.weight(1f).fillMaxHeight().clickable(onClick = onDismiss))
        Surface(
            modifier = Modifier.width(PANEL_WIDTH).fillMaxHeight(),
            color = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(topStart = 24.dp, bottomStart = 24.dp),
            shadowElevation = 8.dp,
        ) {
        Column(
            modifier = Modifier
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(top = 12.dp, bottom = 24.dp),
        ) {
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
                        LayerThumbnail(state, layer.cells, state.revision, Modifier.alpha(if (layer.visible) 1f else 0.4f))
                        Text(
                            layer.name,
                            style = MaterialTheme.typography.bodyLarge,
                            maxLines = 2,
                            modifier = Modifier.weight(1f).padding(horizontal = 8.dp),
                        )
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

private val PANEL_WIDTH = 320.dp
private val THUMB_SIZE = 48.dp

/** A small picture of one layer's own stitches on a light background. */
@Composable
private fun LayerThumbnail(state: EditorUiState, cells: ShortArray, revision: Int, modifier: Modifier = Modifier) {
    val palette = state.palette
    val width = state.width
    val height = state.height
    val line = MaterialTheme.colorScheme.outline
    val background = MaterialTheme.colorScheme.surfaceVariant
    // [revision] is only here so the picture is drawn again after every edit.
    key(revision) {
        Canvas(
            modifier = modifier
                .size(THUMB_SIZE)
                .clip(RoundedCornerShape(8.dp))
                .border(1.dp, line, RoundedCornerShape(8.dp)),
        ) {
            drawRect(background)
            if (width <= 0 || height <= 0) return@Canvas
            val cell = minOf(size.width / width, size.height / height)
            val left = (size.width - cell * width) / 2f
            val top = (size.height - cell * height) / 2f
            for (y in 0 until height) {
                for (x in 0 until width) {
                    val value = cells.getOrNull(y * width + x)?.toInt() ?: 0
                    if (value <= 0) continue
                    val color = palette.getOrNull(value - 1) ?: continue
                    drawRect(
                        Color(color.argb),
                        Offset(left + x * cell, top + y * cell),
                        Size(cell + 0.5f, cell + 0.5f),
                    )
                }
            }
        }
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

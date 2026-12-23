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
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.zIndex
import kotlin.math.roundToInt
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import com.example.stitchgrid.ui.grid.partialEnds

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
 * picture of what is on it. Tap a layer to draw on it; press and hold, then drag to reorder.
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
            DraggableLayerList(
                state = state,
                onSelect = actions.onSelect,
                onMove = actions.onMove,
                onVisible = actions.onVisible,
                onLocked = actions.onLocked,
                onRename = { renaming = it },
                onDelete = { deleting = it },
            )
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

private val PANEL_WIDTH = 340.dp
private val THUMB_SIZE = 48.dp

/**
 * A small picture of one layer's own stitches on a light background. Half, quarter and back
 * stitches belong to the whole pattern, not to one layer, so they are drawn on the selected
 * layer's picture ([withLines]).
 */
@Composable
private fun LayerThumbnail(
    state: EditorUiState,
    cells: ShortArray,
    withLines: Boolean,
    revision: Int,
    modifier: Modifier = Modifier,
) {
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
            if (!withLines) return@Canvas
            val partialWidth = maxOf(1f, cell * 0.25f)
            for (p in state.partials) {
                val color = palette.getOrNull(p.colorIndex) ?: continue
                val (a, b) = partialEnds(p.kind)
                drawLine(
                    Color(color.argb),
                    Offset(left + (p.x + a.first) * cell, top + (p.y + a.second) * cell),
                    Offset(left + (p.x + b.first) * cell, top + (p.y + b.second) * cell),
                    strokeWidth = partialWidth,
                )
            }
            val lineWidth = maxOf(1f, cell * 0.2f)
            for (b in state.backstitches) {
                val color = palette.getOrNull(b.colorIndex) ?: continue
                drawLine(
                    Color(color.argb),
                    Offset(left + b.x1 * cell, top + b.y1 * cell),
                    Offset(left + b.x2 * cell, top + b.y2 * cell),
                    strokeWidth = lineWidth,
                )
            }
        }
    }
}

/** An icon button that looks dimmed when [on] is false. */
@Composable
private fun RowIcon(painter: Painter, description: String, on: Boolean, onClick: () -> Unit) {
    IconButton(onClick = onClick, modifier = Modifier.size(38.dp)) {
        Icon(
            painter = painter,
            contentDescription = description,
            modifier = Modifier.size(22.dp).alpha(if (on) 1f else 0.35f),
        )
    }
}

/**
 * The layers, top first. Press and hold a row, then drag it up or down to change the stacking order;
 * the order is changed when the finger is lifted.
 */
@Composable
private fun DraggableLayerList(
    state: EditorUiState,
    onSelect: (Int) -> Unit,
    onMove: (index: Int, delta: Int) -> Unit,
    onVisible: (Int) -> Unit,
    onLocked: (Int) -> Unit,
    onRename: (Int) -> Unit,
    onDelete: (Int) -> Unit,
) {
    val count = state.layers.size
    var rowHeight by remember { mutableFloatStateOf(0f) }
    var dragging by remember { mutableStateOf<Int?>(null) } // layer index
    var dragY by remember { mutableFloatStateOf(0f) }

    // Row position on screen: 0 is the top layer.
    fun positionOf(layerIndex: Int) = count - 1 - layerIndex
    val draggedFrom = dragging?.let(::positionOf)
    val draggedTo = if (draggedFrom != null && rowHeight > 0f) {
        (draggedFrom + (dragY / rowHeight).roundToInt()).coerceIn(0, count - 1)
    } else {
        draggedFrom
    }

    for (index in state.layers.indices.reversed()) {
        val layer = state.layers[index]
        val selected = index == state.activeLayer
        val isDragged = dragging == index
        val position = positionOf(index)
        // The rows the dragged one passes over make room by one row.
        val shift = when {
            isDragged -> dragY
            draggedFrom == null || draggedTo == null -> 0f
            draggedTo > draggedFrom && position in (draggedFrom + 1)..draggedTo -> -rowHeight
            draggedTo < draggedFrom && position in draggedTo until draggedFrom -> rowHeight
            else -> 0f
        }
        val currentIndex by rememberUpdatedState(index)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .onSizeChanged { if (position == 0) rowHeight = it.height.toFloat() }
                .zIndex(if (isDragged) 1f else 0f)
                .graphicsLayer { translationY = shift }
                .shadow(if (isDragged) 8.dp else 0.dp, RoundedCornerShape(12.dp))
                .clip(RoundedCornerShape(12.dp))
                .background(if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface)
                .clickable { onSelect(index) }
                .pointerInput(count) {
                    detectDragGesturesAfterLongPress(
                        onDragStart = {
                            dragging = currentIndex
                            dragY = 0f
                        },
                        onDrag = { change, amount ->
                            change.consume()
                            dragY += amount.y
                        },
                        onDragEnd = {
                            val from = dragging
                            dragging = null
                            if (from != null && rowHeight > 0f) {
                                // Position counts from the top, layer index from the bottom.
                                val start = positionOf(from)
                                val target = (start + (dragY / rowHeight).roundToInt()).coerceIn(0, count - 1)
                                if (target != start) onMove(from, start - target)
                            }
                            dragY = 0f
                        },
                        onDragCancel = {
                            dragging = null
                            dragY = 0f
                        },
                    )
                },
        ) {
            RowIcon(
                painter = painterResource(R.drawable.ic_menu_eye),
                description = stringResource(if (layer.visible) R.string.layer_hide else R.string.layer_show),
                on = layer.visible,
            ) { onVisible(index) }
            LayerThumbnail(state, layer.cells, selected, state.revision, Modifier.alpha(if (layer.visible) 1f else 0.4f))
            Text(
                layer.name,
                style = MaterialTheme.typography.bodyLarge,
                maxLines = 2,
                modifier = Modifier.weight(1f).padding(horizontal = 8.dp),
            )
            RowIcon(rememberVectorPainter(Icons.Default.Edit), stringResource(R.string.layer_rename), true) { onRename(index) }
            RowIcon(rememberVectorPainter(Icons.Default.Delete), stringResource(R.string.layer_delete), true) { onDelete(index) }
            RowIcon(
                painter = painterResource(R.drawable.ic_lock),
                description = stringResource(if (layer.locked) R.string.layer_unlock else R.string.layer_lock),
                on = layer.locked,
            ) { onLocked(index) }
        }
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

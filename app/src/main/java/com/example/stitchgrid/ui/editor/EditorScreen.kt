package com.example.stitchgrid.ui.editor

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.stitchgrid.R
import com.example.stitchgrid.domain.ViewStateStore
import com.example.stitchgrid.domain.PatternShape
import com.example.stitchgrid.ui.grid.Viewport
import com.example.stitchgrid.ui.grid.braceletLayoutHeight
import com.example.stitchgrid.ui.grid.braceletLayoutWidth
import com.example.stitchgrid.ui.grid.rememberSavedViewport

@Composable
fun EditorScreen(
    viewModel: EditorViewModel,
    viewStore: ViewStateStore,
    viewKey: String,
    onBack: () -> Unit,
    onOpenTracker: () -> Unit,
    onOpenExport: () -> Unit,
) {
    val loadState by viewModel.state.collectAsStateWithLifecycle()
    val threadColors by viewModel.threadColors.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    val viewport = rememberSavedViewport(viewStore, viewKey)

    var showAdd by rememberSaveable { mutableStateOf(false) }
    var showLayers by rememberSaveable { mutableStateOf(false) }
    var editIndex by rememberSaveable { mutableStateOf<Int?>(null) }
    var showCrop by rememberSaveable { mutableStateOf(false) }
    var showReplace by rememberSaveable { mutableStateOf(false) }
    var showClear by rememberSaveable { mutableStateOf(false) }
    var showReference by rememberSaveable { mutableStateOf(false) }
    var stripExpanded by rememberSaveable { mutableStateOf(viewModel.startWithStripOpen) }
    val selectionActions = remember(viewModel) {
        SelectionActions(
            onCopy = viewModel::copySelection,
            onDelete = viewModel::deleteSelection,
            onPaste = viewModel::pasteClipboard,
            onFlipHorizontal = viewModel::flipSelectionHorizontally,
            onFlipVertical = viewModel::flipSelectionVertically,
            onRotate = viewModel::rotateSelection,
            onMove = viewModel::moveSelection,
            onSelectAll = viewModel::selectAll,
            onDeselect = viewModel::deselect,
            onInvert = viewModel::invertSelection,
        )
    }

    LaunchedEffect(viewModel) {
        viewModel.messages.collect { message ->
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(message.text(context))
        }
    }

    val ready = (loadState as? EditorLoadState.Ready)?.ui
    val menuActions = EditorMenuActions(
            onExport = onOpenExport,
            onCrop = { showCrop = true },
            onReplaceColor = { showReplace = true },
            onReference = { showReference = true },
            onMirror = viewModel::cycleMirror,
            onTiles = viewModel::cycleTiles,
            onSymbols = viewModel::toggleSymbols,
            onNumbers = viewModel::toggleNumbers,
            onGrid = viewModel::toggleGrid,
            onFit = {
                ready?.let {
                    if (it.shape == PatternShape.BRACELET) {
                        viewport.fit(braceletLayoutWidth(it.width), braceletLayoutHeight(it.width, it.height))
                    } else {
                        viewport.fit(it.width, it.height)
                    }
                }
            },
            onCenter = viewModel::centerContent,
            onClear = { showClear = true },
            onRemoveUnused = viewModel::removeUnusedColors,
            onLock = viewModel::toggleCanvasLock,
            onOutline = viewModel::outlineSubject,
            onAssistantGrid = viewModel::cycleAssistantGrid,
            onLongPressPick = viewModel::toggleLongPressPick,
    )

    Scaffold(
        topBar = {
            EditorTopBar(
                canUndo = ready?.canUndo == true,
                canRedo = ready?.canRedo == true,
                menuEnabled = ready != null,
                onBack = onBack,
                onUndo = viewModel::undo,
                onRedo = viewModel::redo,
                extraActions = {
                    if (ready?.craft?.tracking == true) {
                        IconButton(onClick = onOpenTracker) {
                            Icon(painterResource(R.drawable.ic_menu_eye), contentDescription = stringResource(R.string.action_track))
                        }
                    }
                },
            ) { dismiss ->
                if (ready != null) EditorMenuItems(ready, menuActions, dismiss)
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            when (val current = loadState) {
                EditorLoadState.Loading -> CircularProgressIndicator(Modifier.align(Alignment.Center))
                EditorLoadState.NotFound -> CenteredMessage(stringResource(R.string.details_not_found))
                EditorLoadState.Failed -> CenteredMessage(stringResource(R.string.load_error))
                is EditorLoadState.Ready -> EditorBody(
                    state = current.ui,
                    viewModel = viewModel,
                    viewport = viewport,
                    stripExpanded = stripExpanded,
                    onToggleStrip = { stripExpanded = !stripExpanded },
                    onAddColor = { showAdd = true },
                    onLayers = { showLayers = true },
                    onEditColor = { editIndex = it },
                    selectionActions = selectionActions,
                )
            }
        }
    }

    if (showLayers && ready != null) {
        LayersSheet(
            state = ready,
            actions = LayerActions(
                onSelect = viewModel::selectLayer,
                onAdd = viewModel::addLayer,
                onDelete = viewModel::deleteLayer,
                onMove = viewModel::moveLayer,
                onVisible = viewModel::toggleLayerVisible,
                onLocked = viewModel::toggleLayerLocked,
                onRename = viewModel::renameLayer,
            ),
            onDismiss = { showLayers = false },
        )
    }
    if (showAdd && ready != null) {
        ColorDialog(
            initial = null,
            threadColors = threadColors,
            recent = ready.palette,
            onDismiss = { showAdd = false },
            onLoadThreads = viewModel::loadThreadColors,
            onAddCustom = { argb ->
                showAdd = false
                viewModel.addColor(argb, null, null, null)
            },
            onAddThread = { thread ->
                showAdd = false
                viewModel.addColor(thread.argb, thread.name, thread.brand, thread.code)
            },
            onSelectRecent = { index ->
                showAdd = false
                viewModel.selectColor(index)
            },
            onSaveEdit = {},
            onRemove = {},
        )
    }

    if (showCrop && ready != null) {
        CropDialog(
            width = ready.width,
            height = ready.height,
            cells = ready.cells,
            palette = ready.palette,
            onDismiss = { showCrop = false },
            onApply = { margins ->
                showCrop = false
                viewModel.crop(margins)
            },
        )
    }
    if (showReference && ready != null) {
        ReferenceDialog(
            hasImage = ready.reference != null,
            settings = ready.referenceSettings,
            onPick = viewModel::setReferenceImage,
            onVisible = viewModel::setReferenceVisible,
            onOpacity = viewModel::setReferenceOpacity,
            onStretch = viewModel::setReferenceStretch,
            onRemove = viewModel::removeReference,
            onDismiss = { showReference = false },
        )
    }
    if (showClear) {
        AlertDialog(
            onDismissRequest = { showClear = false },
            title = { Text(stringResource(R.string.clear_title)) },
            text = { Text(stringResource(R.string.clear_body)) },
            confirmButton = {
                TextButton(onClick = {
                    showClear = false
                    viewModel.clearLayer()
                }) { Text(stringResource(R.string.clear_confirm)) }
            },
            dismissButton = { TextButton(onClick = { showClear = false }) { Text(stringResource(R.string.action_cancel)) } },
        )
    }
    if (showReplace && ready != null && ready.palette.isNotEmpty()) {
        ReplaceColorDialog(
            palette = ready.palette,
            initialFrom = ready.selectedColor,
            threadColors = threadColors,
            onLoadThreads = viewModel::loadThreadColors,
            onDismiss = { showReplace = false },
            onReplace = { from, to ->
                showReplace = false
                viewModel.replaceColor(from, to)
            },
            onReplaceCustom = { from, argb ->
                showReplace = false
                viewModel.replaceWithNewColor(from, argb)
            },
        )
    }

    val index = editIndex
    val editing = if (index != null) ready?.palette?.getOrNull(index) else null
    if (index != null && editing != null) {
        ColorDialog(
            initial = editing,
            threadColors = emptyList(),
            recent = emptyList(),
            onDismiss = { editIndex = null },
            onLoadThreads = {},
            onAddCustom = {},
            onAddThread = {},
            onSelectRecent = {},
            onSaveEdit = { argb ->
                editIndex = null
                viewModel.updateColor(index, argb)
            },
            onRemove = {
                editIndex = null
                viewModel.removeColor(index)
            },
        )
    }
}

@Composable
private fun EditorBody(
    state: EditorUiState,
    viewModel: EditorViewModel,
    viewport: Viewport,
    stripExpanded: Boolean,
    onToggleStrip: () -> Unit,
    onAddColor: () -> Unit,
    onLayers: () -> Unit,
    onEditColor: (Int) -> Unit,
    selectionActions: SelectionActions,
) {
    var arrowsOpen by remember { mutableStateOf(false) }
    Column(modifier = Modifier.fillMaxSize()) {
        // The color strip and the tool options float over the canvas, so the canvas never moves.
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            GridCanvas(
                state = state,
                viewport = viewport,
                onStrokeStart = viewModel::beginStroke,
                onStrokeMove = viewModel::moveStroke,
                onStrokeEnd = viewModel::endStroke,
                onStrokeCancel = viewModel::cancelStroke,
                onLongPress = viewModel::pickColorAt,
                onKnotString = viewModel::setKnotString,
                onKnotEdge = viewModel::setKnotEdge,
                modifier = Modifier.fillMaxSize(),
            )
            ColorStrip(
                palette = state.palette,
                selectedIndex = state.selectedColor,
                showSymbols = state.showSymbols,
                expanded = stripExpanded,
                onToggle = onToggleStrip,
                onSelect = viewModel::selectColor,
                onEdit = onEditColor,
                onColor = onAddColor,
                modifier = Modifier.align(Alignment.TopCenter),
            )
            if (state.shape == PatternShape.BRACELET && arrowsOpen) {
                BraceletArrows(
                    selected = state.knotArrow,
                    onSelect = {
                        viewModel.selectKnotArrow(it)
                        arrowsOpen = false
                    },
                    modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 8.dp),
                )
            }
            ToolOptions(
                state = state,
                onTool = viewModel::selectTool,
                onBrushSize = viewModel::setBrushSize,
                onPartialKind = viewModel::selectPartialKind,
                onFilled = viewModel::toggleFilledShapes,
                selectionActions = selectionActions,
                modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 8.dp),
            )
        }
        EditorBottomBar(
            state = state,
            onTool = {
                arrowsOpen = false
                viewModel.selectTool(it)
            },
            onDeselect = viewModel::deselectTool,
            onWandWhole = viewModel::setWandWhole,
            onLayers = onLayers,
            bracelet = state.shape == PatternShape.BRACELET,
            onArrows = { arrowsOpen = !arrowsOpen },
        )
    }
}

@Composable
private fun BoxScope.CenteredMessage(text: String) {
    Text(
        text = text,
        modifier = Modifier.align(Alignment.Center).padding(32.dp),
        style = MaterialTheme.typography.bodyLarge,
    )
}

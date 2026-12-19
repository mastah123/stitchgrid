package com.example.stitchgrid.ui.editor

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.stitchgrid.R
import com.example.stitchgrid.ui.grid.Viewport

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditorScreen(
    viewModel: EditorViewModel,
    onBack: () -> Unit,
    onOpenTracker: () -> Unit,
    onOpenExport: () -> Unit,
) {
    val loadState by viewModel.state.collectAsStateWithLifecycle()
    val threadColors by viewModel.threadColors.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    val viewport = remember { Viewport() }

    var showAdd by rememberSaveable { mutableStateOf(false) }
    var editIndex by rememberSaveable { mutableStateOf<Int?>(null) }
    var showResize by rememberSaveable { mutableStateOf(false) }
    var showReplace by rememberSaveable { mutableStateOf(false) }
    var menuOpen by remember { mutableStateOf(false) }
    val selectionActions = remember(viewModel) {
        SelectionActions(
            onCopy = viewModel::copySelection,
            onCut = viewModel::cutSelection,
            onDelete = viewModel::deleteSelection,
            onPaste = viewModel::pasteClipboard,
            onFlipHorizontal = viewModel::flipSelectionHorizontally,
            onFlipVertical = viewModel::flipSelectionVertically,
            onRotate = viewModel::rotateSelection,
            onMove = viewModel::moveSelection,
            onSelectAll = viewModel::selectAll,
            onDeselect = viewModel::deselect,
        )
    }

    LaunchedEffect(viewModel) {
        viewModel.messages.collect { message ->
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(message.text(context))
        }
    }

    val ready = (loadState as? EditorLoadState.Ready)?.ui

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = ready?.name.orEmpty(), maxLines = 1, overflow = TextOverflow.Ellipsis) },
                actions = {
                    TextButton(onClick = onOpenTracker) { Text(stringResource(R.string.action_track)) }
                    if (ready != null) {
                        IconButton(onClick = { menuOpen = true }) {
                            Icon(Icons.Default.MoreVert, contentDescription = stringResource(R.string.menu_more))
                        }
                        DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.menu_export)) },
                                onClick = {
                                    menuOpen = false
                                    onOpenExport()
                                },
                            )
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.menu_resize)) },
                                onClick = {
                                    menuOpen = false
                                    showResize = true
                                },
                            )
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.menu_replace_color)) },
                                enabled = ready.palette.size > 1,
                                onClick = {
                                    menuOpen = false
                                    showReplace = true
                                },
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.action_back),
                        )
                    }
                },
            )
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
                    onAddColor = { showAdd = true },
                    onEditColor = { editIndex = it },
                    selectionActions = selectionActions,
                )
            }
        }
    }

    if (showAdd && ready != null) {
        ColorDialog(
            initial = null,
            threadColors = threadColors,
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
            onSaveEdit = {},
            onRemove = {},
        )
    }

    if (showResize && ready != null) {
        ResizeDialog(
            currentWidth = ready.width,
            currentHeight = ready.height,
            onDismiss = { showResize = false },
            onResize = { w, h, ax, ay ->
                showResize = false
                viewModel.resize(w, h, ax, ay)
            },
        )
    }
    if (showReplace && ready != null && ready.palette.size > 1) {
        ReplaceColorDialog(
            palette = ready.palette,
            initialFrom = ready.selectedColor,
            onDismiss = { showReplace = false },
            onReplace = { from, to ->
                showReplace = false
                viewModel.replaceColor(from, to)
            },
        )
    }

    val index = editIndex
    val editing = if (index != null) ready?.palette?.getOrNull(index) else null
    if (index != null && editing != null) {
        ColorDialog(
            initial = editing,
            threadColors = emptyList(),
            onDismiss = { editIndex = null },
            onLoadThreads = {},
            onAddCustom = {},
            onAddThread = {},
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
    onAddColor: () -> Unit,
    onEditColor: (Int) -> Unit,
    selectionActions: SelectionActions,
) {
    Column(modifier = Modifier.fillMaxSize()) {
        GridCanvas(
            state = state,
            viewport = viewport,
            onStrokeStart = viewModel::beginStroke,
            onStrokeMove = viewModel::moveStroke,
            onStrokeEnd = viewModel::endStroke,
            onStrokeCancel = viewModel::cancelStroke,
            modifier = Modifier.weight(1f),
        )
        EditorToolbar(
            state = state,
            onTool = viewModel::selectTool,
            onPartialKind = viewModel::selectPartialKind,
            onUndo = viewModel::undo,
            onRedo = viewModel::redo,
            onMirror = viewModel::cycleMirror,
            onFilled = viewModel::toggleFilledShapes,
            onSymbols = viewModel::toggleSymbols,
            onGrid = viewModel::toggleGrid,
            onNumbers = viewModel::toggleNumbers,
            selectionActions = selectionActions,
            onFit = { viewport.fit(state.width, state.height) },
        )
        PaletteBar(
            palette = state.palette,
            selectedIndex = state.selectedColor,
            showSymbols = state.showSymbols,
            onSelect = viewModel::selectColor,
            onAdd = onAddColor,
            onEdit = onEditColor,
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

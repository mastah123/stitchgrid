package com.example.stitchgrid.ui.track

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleStartEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.stitchgrid.ui.durationText
import kotlinx.coroutines.delay
import com.example.stitchgrid.R
import com.example.stitchgrid.ui.editor.EditorTopBar
import com.example.stitchgrid.domain.ViewStateStore
import com.example.stitchgrid.domain.export.ThreadKnotChart
import com.example.stitchgrid.ui.grid.Viewport
import com.example.stitchgrid.ui.grid.rememberSavedViewport

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrackScreen(
    viewModel: TrackViewModel,
    viewStore: ViewStateStore,
    viewKey: String,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onPreview: () -> Unit,
    onExport: () -> Unit,
    onDetails: () -> Unit,
) {
    val loadState by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    val view = LocalView.current
    val viewport = rememberSavedViewport(viewStore, viewKey)
    val knotViewport = rememberSavedViewport(viewStore, "$viewKey:knots")
    var showColors by rememberSaveable { mutableStateOf(false) }
    var showNote by rememberSaveable { mutableStateOf(false) }
    var showReset by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(viewModel) {
        viewModel.messages.collect { message ->
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(message.text(context))
        }
    }

    val ready = (loadState as? TrackLoadState.Ready)?.ui
    val menuActions = TrackMenuActions(
        onDimDone = viewModel::toggleDimDone,
        onSymbols = viewModel::toggleSymbols,
        onKnotView = viewModel::toggleKnotView,
        onKeepAwake = viewModel::toggleKeepScreenOn,
        onFit = {
            ready?.let {
                viewport.fit(it.layoutWidth, it.layoutHeight)
                knotViewport.fit(it.width, it.height)
            }
        },
        onColorProgress = { showColors = true },
        onLock = viewModel::toggleLock,
        onNote = { showNote = true },
        onReset = { showReset = true },
        onPreview = onPreview,
        onExport = onExport,
        onDetails = onDetails,
    )

    // Count stitching time only while this screen is showing.
    LifecycleStartEffect(viewModel) {
        viewModel.onVisible()
        onStopOrDispose { viewModel.onHidden() }
    }
    LaunchedEffect(viewModel) {
        while (true) {
            delay(TIMER_TICK_MS)
            viewModel.tick()
        }
    }

    // Keep the screen on while stitching, and always give it back when leaving.
    val keepOn = ready?.settings?.keepScreenOn ?: false
    DisposableEffect(keepOn) {
        view.keepScreenOn = keepOn
        onDispose { view.keepScreenOn = false }
    }

    TrackDialogs(
        ready = ready,
        viewModel = viewModel,
        showColors = showColors,
        showNote = showNote,
        showReset = showReset,
        onCloseReset = { showReset = false },
        onCloseColors = { showColors = false },
        onCloseNote = { showNote = false },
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
                    IconButton(onClick = onEdit) {
                        Icon(
                            painterResource(R.drawable.ic_tool_pencil),
                            contentDescription = stringResource(R.string.track_edit),
                        )
                    }
                },
                menuContent = { dismiss ->
                    if (ready != null) TrackMenuItems(ready, menuActions, dismiss)
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            when (val current = loadState) {
                TrackLoadState.Loading -> CircularProgressIndicator(Modifier.align(Alignment.Center))
                TrackLoadState.NotFound -> CenteredMessage(stringResource(R.string.details_not_found))
                TrackLoadState.Failed -> CenteredMessage(stringResource(R.string.load_error))
                is TrackLoadState.Ready -> TrackBody(current.ui, viewModel, viewport, knotViewport)
            }
        }
    }
}

@Composable
private fun TrackDialogs(
    ready: TrackUiState?,
    viewModel: TrackViewModel,
    showColors: Boolean,
    showNote: Boolean,
    showReset: Boolean,
    onCloseReset: () -> Unit,
    onCloseColors: () -> Unit,
    onCloseNote: () -> Unit,
) {
    if (ready == null) return
    if (showColors) ColorProgressDialog(ready, onCloseColors)
    if (showReset) {
        ResetProgressDialog(
            onDismiss = onCloseReset,
            onConfirm = {
                onCloseReset()
                viewModel.resetProgress()
            },
        )
    }
    if (showNote) {
        RowNoteDialog(
            rowNumber = ready.rowNumber,
            initial = ready.rowNotes[ready.currentRow].orEmpty(),
            onDismiss = onCloseNote,
            onSave = {
                onCloseNote()
                viewModel.setRowNote(it)
            },
        )
    }
}

@Composable
private fun TrackBody(state: TrackUiState, viewModel: TrackViewModel, viewport: Viewport, knotViewport: Viewport) {
    val chart = if (state.settings.knotView && !state.isBracelet) state.threadChart else null
    Column(modifier = Modifier.fillMaxSize()) {
        ProgressHeader(state)
        BoxWithConstraints(modifier = Modifier.weight(1f).fillMaxWidth()) {
            // Both side by side on a wide screen or a narrow pattern; otherwise the knots take the whole screen.
            val split = maxWidth > maxHeight || state.width <= SPLIT_MAX_COLUMNS
            if (chart == null) {
                PixelPane(state, viewModel, viewport, Modifier.fillMaxSize())
            } else if (split) {
                Row(modifier = Modifier.fillMaxSize()) {
                    PixelPane(state, viewModel, viewport, Modifier.weight(1f).fillMaxHeight())
                    KnotPane(state, chart, viewModel, knotViewport, Modifier.weight(1f).fillMaxHeight())
                }
            } else {
                KnotPane(state, chart, viewModel, knotViewport, Modifier.fillMaxSize())
            }
        }
        TrackBottomBar(
            onColumn = viewModel::moveColumn,
            onRow = viewModel::moveRow,
            onCheckCell = viewModel::checkCell,
            onCheckRow = viewModel::checkRow,
            onCheckColumn = viewModel::checkColumn,
            bracelet = state.isBracelet,
        )
    }
}

@Composable
private fun PixelPane(state: TrackUiState, viewModel: TrackViewModel, viewport: Viewport, modifier: Modifier) {
    Box(modifier = modifier) {
        TrackCanvas(state = state, viewport = viewport, onTap = viewModel::select, modifier = Modifier.fillMaxSize())
        TrackRowInfo(state, modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 8.dp))
    }
}

@Composable
private fun KnotPane(state: TrackUiState, chart: ThreadKnotChart, viewModel: TrackViewModel, viewport: Viewport, modifier: Modifier) {
    Box(modifier = modifier) {
        KnotTrackCanvas(state = state, chart = chart, viewport = viewport, onTap = viewModel::select, modifier = Modifier.fillMaxSize())
        KnotRowInfo(state, chart, modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 8.dp))
    }
}

@Composable
private fun ProgressHeader(state: TrackUiState) {
    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)) {
        Text(
            text = state.name,
            style = MaterialTheme.typography.titleSmall,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        if (state.stitchCount == 0) {
            Text(
                text = stringResource(R.string.track_no_stitches),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else {
            LinearProgressIndicator(
                progress = { state.percent / 100f },
                modifier = Modifier.fillMaxWidth(),
            )
            Text(
                text = stringResource(R.string.track_progress, state.percent, state.doneCount, state.stitchCount),
                style = MaterialTheme.typography.labelMedium,
                modifier = Modifier.padding(top = 4.dp),
            )
        }
        val time = durationText(state.trackedMillis)
        Text(
            text = if (state.timerRunning) {
                stringResource(R.string.track_time, time)
            } else {
                stringResource(R.string.track_time_paused, time)
            },
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

private const val TIMER_TICK_MS = 15_000L

/** In portrait, patterns up to this many columns are shown beside their knots. */
private const val SPLIT_MAX_COLUMNS = 20

@Composable
private fun BoxScope.CenteredMessage(text: String) {
    Text(
        text = text,
        modifier = Modifier.align(Alignment.Center).padding(32.dp),
        style = MaterialTheme.typography.bodyLarge,
    )
}

package com.example.stitchgrid.ui.track

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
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
import com.example.stitchgrid.ui.grid.Viewport

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrackScreen(
    viewModel: TrackViewModel,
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
    val viewport = remember { Viewport() }
    var showColors by rememberSaveable { mutableStateOf(false) }
    var showNote by rememberSaveable { mutableStateOf(false) }
    var showGoal by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(viewModel) {
        viewModel.messages.collect { message ->
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(message.text(context))
        }
    }

    val ready = (loadState as? TrackLoadState.Ready)?.ui
    val menuActions = TrackMenuActions(
        onHighlight = viewModel::cycleHighlight,
        onDimDone = viewModel::toggleDimDone,
        onDirection = viewModel::cycleDirection,
        onStartFromBottom = viewModel::toggleStartFromBottom,
        onSymbols = viewModel::toggleSymbols,
        onKeepAwake = viewModel::toggleKeepScreenOn,
        onFit = { ready?.let { viewport.fit(it.width, it.height) } },
        onColorProgress = { showColors = true },
        onGoal = { showGoal = true },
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
        showGoal = showGoal,
        onCloseGoal = { showGoal = false },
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
                is TrackLoadState.Ready -> TrackBody(current.ui, viewModel, viewport, onNote = { showNote = true })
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
    showGoal: Boolean,
    onCloseGoal: () -> Unit,
    onCloseColors: () -> Unit,
    onCloseNote: () -> Unit,
) {
    if (ready == null) return
    if (showColors) ColorProgressDialog(ready, onCloseColors)
    if (showGoal) {
        GoalDialog(
            initial = ready.goal,
            onDismiss = onCloseGoal,
            onSave = {
                onCloseGoal()
                viewModel.setGoal(it)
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
private fun TrackBody(state: TrackUiState, viewModel: TrackViewModel, viewport: Viewport, onNote: () -> Unit) {
    Column(modifier = Modifier.fillMaxSize()) {
        ProgressHeader(state)
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            TrackCanvas(
                state = state,
                viewport = viewport,
                onTap = viewModel::tap,
                modifier = Modifier.fillMaxSize(),
            )
            TrackRowInfo(state, modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 8.dp))
        }
        TrackBottomBar(
            state = state,
            onPreviousRow = viewModel::previousRow,
            onNextRow = viewModel::nextRow,
            onMarkRow = viewModel::markRowDone,
            onLock = viewModel::toggleLock,
            onNote = onNote,
        )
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
        Text(
            text = dayLine(state),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (state.goal > 0) {
            LinearProgressIndicator(
                progress = { (state.todayCount.toFloat() / state.goal).coerceIn(0f, 1f) },
                modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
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

@Composable
private fun dayLine(state: TrackUiState): String {
    val today = if (state.goal > 0) {
        stringResource(R.string.day_today_goal, state.todayCount, state.goal)
    } else {
        stringResource(R.string.day_today, state.todayCount)
    }
    if (state.streak <= 0) return today
    val streak = LocalContext.current.resources.getQuantityString(R.plurals.day_streak, state.streak, state.streak)
    return stringResource(R.string.day_line, today, streak)
}

private const val TIMER_TICK_MS = 15_000L

@Composable
private fun BoxScope.CenteredMessage(text: String) {
    Text(
        text = text,
        modifier = Modifier.align(Alignment.Center).padding(32.dp),
        style = MaterialTheme.typography.bodyLarge,
    )
}

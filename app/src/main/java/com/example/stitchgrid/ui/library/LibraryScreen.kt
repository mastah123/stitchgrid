package com.example.stitchgrid.ui.library

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.IconButton
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.stitchgrid.R
import com.example.stitchgrid.domain.PatternSummary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LibraryScreen(
    viewModel: LibraryViewModel,
    onOpenPattern: (Long) -> Unit,
    onOpenDetails: (Long) -> Unit,
    onOpenTracker: (Long) -> Unit,
    onImportImage: () -> Unit,
    onExport: (Long) -> Unit,
    onOpenBackup: () -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    val reminderDays by viewModel.backupReminderDays.collectAsStateWithLifecycle()
    var menuOpen by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { viewModel.refreshReminder() }

    var showCreate by rememberSaveable { mutableStateOf(false) }
    var renameId by rememberSaveable { mutableStateOf<Long?>(null) }
    var deleteId by rememberSaveable { mutableStateOf<Long?>(null) }

    LaunchedEffect(viewModel) {
        viewModel.messages.collect { message ->
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(context.getString(message.textRes()))
        }
    }

    Scaffold(
        topBar = {
            Column {
                TopAppBar(
                    title = { Text(stringResource(R.string.library_title)) },
                    actions = {
                        TextButton(onClick = onImportImage) { Text(stringResource(R.string.library_import_image)) }
                        IconButton(onClick = { menuOpen = true }) {
                            Icon(Icons.Default.MoreVert, contentDescription = stringResource(R.string.menu_more))
                        }
                        DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.menu_backup)) },
                                onClick = {
                                    menuOpen = false
                                    onOpenBackup()
                                },
                            )
                        }
                    },
                )
                reminderDays?.let { days ->
                    BackupReminderBanner(days = days, onBackup = onOpenBackup, onLater = viewModel::dismissReminder)
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showCreate = true },
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text(stringResource(R.string.library_new_pattern)) },
            )
        },
    ) { padding ->
        when (val current = state) {
            LibraryUiState.Loading -> Box(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center,
            ) { CircularProgressIndicator() }

            LibraryUiState.Failed -> Box(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center,
            ) { Text(stringResource(R.string.load_error)) }

            is LibraryUiState.Loaded ->
                if (current.patterns.isEmpty()) {
                    EmptyLibrary(modifier = Modifier.fillMaxSize().padding(padding))
                } else {
                    PatternList(
                        patterns = current.patterns,
                        modifier = Modifier.fillMaxSize().padding(padding),
                        onOpen = onOpenPattern,
                        onDetails = onOpenDetails,
                        onTrack = onOpenTracker,
                        onExport = onExport,
                        onRename = { renameId = it },
                        onDuplicate = viewModel::duplicate,
                        onDelete = { deleteId = it },
                    )
                }
        }
    }

    val patterns = (state as? LibraryUiState.Loaded)?.patterns.orEmpty()

    if (showCreate) {
        NewPatternDialog(
            onDismiss = { showCreate = false },
            onCreate = { name, craftType, width, height ->
                showCreate = false
                viewModel.createPattern(name, craftType, width, height)
            },
        )
    }

    renameId?.let { id ->
        patterns.firstOrNull { it.id == id }?.let { target ->
            RenamePatternDialog(
                initialName = target.name,
                onDismiss = { renameId = null },
                onConfirm = { newName ->
                    renameId = null
                    viewModel.rename(id, newName)
                },
            )
        }
    }

    deleteId?.let { id ->
        patterns.firstOrNull { it.id == id }?.let { target ->
            DeletePatternDialog(
                patternName = target.name,
                onDismiss = { deleteId = null },
                onConfirm = {
                    deleteId = null
                    viewModel.delete(id)
                },
            )
        }
    }
}

@Composable
private fun PatternList(
    patterns: List<PatternSummary>,
    modifier: Modifier,
    onOpen: (Long) -> Unit,
    onDetails: (Long) -> Unit,
    onTrack: (Long) -> Unit,
    onExport: (Long) -> Unit,
    onRename: (Long) -> Unit,
    onDuplicate: (Long, String) -> Unit,
    onDelete: (Long) -> Unit,
) {
    LazyColumn(
        modifier = modifier,
        // Extra bottom space so the last card is not hidden behind the floating button.
        contentPadding = PaddingValues(start = 16.dp, top = 8.dp, end = 16.dp, bottom = 88.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(patterns, key = { it.id }) { summary ->
            PatternListItem(
                summary = summary,
                onOpen = { onOpen(summary.id) },
                onDetails = { onDetails(summary.id) },
                onTrack = { onTrack(summary.id) },
                onExport = { onExport(summary.id) },
                onRename = { onRename(summary.id) },
                onDuplicate = { copyName -> onDuplicate(summary.id, copyName) },
                onDelete = { onDelete(summary.id) },
            )
        }
    }
}

@StringRes
private fun LibraryMessage.textRes(): Int = when (this) {
    LibraryMessage.CREATED -> R.string.message_created
    LibraryMessage.RENAMED -> R.string.message_renamed
    LibraryMessage.DUPLICATED -> R.string.message_duplicated
    LibraryMessage.DELETED -> R.string.message_deleted
    LibraryMessage.ERROR -> R.string.message_error
}

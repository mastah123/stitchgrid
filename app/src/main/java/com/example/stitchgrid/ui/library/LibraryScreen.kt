package com.example.stitchgrid.ui.library

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.IconButton
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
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
import com.example.stitchgrid.ui.importer.ImportMode
import com.example.stitchgrid.ui.importer.ImportTypeDialog
import com.example.stitchgrid.domain.PatternSummary
import com.example.stitchgrid.domain.capabilities
import com.example.stitchgrid.domain.library.LibraryFilter
import androidx.compose.ui.graphics.ImageBitmap

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LibraryScreen(
    viewModel: LibraryViewModel,
    onOpenPattern: (Long) -> Unit,
    onOpenDetails: (Long) -> Unit,
    onOpenTracker: (Long) -> Unit,
    onImportImage: (ImportMode) -> Unit,
    onExport: (Long) -> Unit,
    onOpenBackup: () -> Unit,
    onOpenPrivacy: () -> Unit,
    loadThumbnail: suspend (PatternSummary) -> ImageBitmap?,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    val reminderDays by viewModel.backupReminderDays.collectAsStateWithLifecycle()
    var menuOpen by remember { mutableStateOf(false) }
    var addMenuOpen by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { viewModel.refreshReminder() }

    var showCreate by rememberSaveable { mutableStateOf(false) }
    var showImportType by rememberSaveable { mutableStateOf(false) }
    var renameId by rememberSaveable { mutableStateOf<Long?>(null) }
    var deleteId by rememberSaveable { mutableStateOf<Long?>(null) }
    var moveId by rememberSaveable { mutableStateOf<Long?>(null) }
    var query by rememberSaveable { mutableStateOf("") }
    var folderFilter by rememberSaveable { mutableStateOf<String?>(null) }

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
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.menu_privacy)) },
                                onClick = {
                                    menuOpen = false
                                    onOpenPrivacy()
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
            Box {
                FloatingActionButton(onClick = { addMenuOpen = true }) {
                    Icon(Icons.Default.Add, contentDescription = stringResource(R.string.library_new_pattern))
                }
                DropdownMenu(expanded = addMenuOpen, onDismissRequest = { addMenuOpen = false }) {
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.add_image)) },
                        onClick = {
                            addMenuOpen = false
                            showImportType = true
                        },
                    )
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.add_pattern)) },
                        onClick = {
                            addMenuOpen = false
                            showCreate = true
                        },
                    )
                }
            }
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
                    val folders = LibraryFilter.folders(current.patterns)
                    val activeFolder = LibraryFilter.validFolder(folderFilter, current.patterns)
                    val shown = remember(current.patterns, query, activeFolder) {
                        LibraryFilter.apply(current.patterns, query, activeFolder)
                    }
                    Column(modifier = Modifier.fillMaxSize().padding(padding)) {
                        LibraryFilterBar(
                            query = query,
                            onQueryChange = { query = it },
                            folders = folders,
                            selectedFolder = activeFolder,
                            onSelectFolder = { folderFilter = it },
                        )
                        if (shown.isEmpty()) {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Text(stringResource(R.string.library_no_match))
                            }
                        } else {
                            PatternList(
                                patterns = shown,
                                modifier = Modifier.fillMaxSize(),
                                loadThumbnail = loadThumbnail,
                                onOpen = { summary ->
                                    if (summary.craftType.capabilities().tracking) {
                                        onOpenTracker(summary.id)
                                    } else {
                                        onOpenPattern(summary.id)
                                    }
                                },
                                onDetails = onOpenDetails,
                                onTrack = onOpenTracker,
                                onExport = onExport,
                                onMove = { moveId = it },
                                onRename = { renameId = it },
                                onDuplicate = viewModel::duplicate,
                                onDelete = { deleteId = it },
                            )
                        }
                    }
                }
        }
    }

    val patterns = (state as? LibraryUiState.Loaded)?.patterns.orEmpty()

    if (showCreate) {
        NewPatternDialog(
            onDismiss = { showCreate = false },
            onCreate = { name, craftType, width, height, shape ->
                showCreate = false
                viewModel.createPattern(name, craftType, width, height, shape)
            },
        )
    }

    if (showImportType) {
        ImportTypeDialog(
            onDismiss = { showImportType = false },
            onChoose = { mode ->
                showImportType = false
                onImportImage(mode)
            },
        )
    }

    moveId?.let { id ->
        patterns.firstOrNull { it.id == id }?.let { target ->
            MoveToFolderDialog(
                currentFolder = target.folder,
                folders = LibraryFilter.folders(patterns),
                onDismiss = { moveId = null },
                onConfirm = { folder ->
                    moveId = null
                    viewModel.moveToFolder(id, folder)
                },
            )
        }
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
    onOpen: (PatternSummary) -> Unit,
    onDetails: (Long) -> Unit,
    onTrack: (Long) -> Unit,
    onExport: (Long) -> Unit,
    onMove: (Long) -> Unit,
    loadThumbnail: suspend (PatternSummary) -> ImageBitmap?,
    onRename: (Long) -> Unit,
    onDuplicate: (Long, String) -> Unit,
    onDelete: (Long) -> Unit,
) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = modifier,
        // Extra bottom space so the last card is not hidden behind the floating button.
        contentPadding = PaddingValues(start = 16.dp, top = 8.dp, end = 16.dp, bottom = 88.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(patterns, key = { it.id }) { summary ->
            PatternCard(
                summary = summary,
                onOpen = { onOpen(summary) },
                onDetails = { onDetails(summary.id) },
                onTrack = { onTrack(summary.id) },
                onExport = { onExport(summary.id) },
                onMove = { onMove(summary.id) },
                loadThumbnail = loadThumbnail,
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
    LibraryMessage.MOVED -> R.string.message_moved
    LibraryMessage.ERROR -> R.string.message_error
}

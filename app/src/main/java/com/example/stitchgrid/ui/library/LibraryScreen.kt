package com.example.stitchgrid.ui.library

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import com.example.stitchgrid.data.backup.BackupFormat
import com.example.stitchgrid.domain.export.ExportFileName

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.IconButton
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import com.example.stitchgrid.ui.AppTopBar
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
    onOpenPreview: (Long) -> Unit,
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
    var showFilters by rememberSaveable { mutableStateOf(false) }
    var folderFilter by rememberSaveable { mutableStateOf<String?>(null) }
    var favoritesOnly by rememberSaveable { mutableStateOf(false) }
    var moveSelected by rememberSaveable { mutableStateOf(false) }
    var deleteSelected by rememberSaveable { mutableStateOf(false) }

    val sort by viewModel.sort.collectAsStateWithLifecycle()
    val gridView by viewModel.gridView.collectAsStateWithLifecycle()
    val selection by viewModel.selection.collectAsStateWithLifecycle()
    // Ignore selected patterns that no longer exist.
    val loadedPatterns = (state as? LibraryUiState.Loaded)?.patterns.orEmpty()
    val selectedIds = remember(selection, loadedPatterns) { loadedPatterns.map { it.id }.filter { it in selection }.toSet() }
    val selecting = selectedIds.isNotEmpty()

    var fileExportId by rememberSaveable { mutableStateOf<Long?>(null) }
    val saveFileLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/octet-stream"),
    ) { uri ->
        val id = fileExportId
        fileExportId = null
        if (uri != null && id != null) viewModel.exportFile(id, uri)
    }
    val openFileLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) viewModel.importFile(uri)
    }

    LaunchedEffect(viewModel) {
        viewModel.messages.collect { message ->
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(context.getString(message.textRes()))
        }
    }

    Scaffold(
        topBar = {
            Column {
                if (selecting) {
                    LibrarySelectionBar(
                        count = selectedIds.size,
                        allFavorites = loadedPatterns.filter { it.id in selectedIds }.all { it.favorite },
                        onClose = viewModel::clearSelection,
                        onFavorite = { viewModel.favoriteSelected(it) },
                        onMove = { moveSelected = true },
                        onSelectAll = { viewModel.selectAll(loadedPatterns.map { it.id }) },
                        onDelete = { deleteSelected = true },
                    )
                } else AppTopBar(
                    title = { Text(stringResource(R.string.library_title)) },
                    actions = {
                        IconButton(
                            onClick = {
                                // Closing the panel also clears what was typed or picked in it, so
                                // no filter stays active out of sight.
                                if (showFilters) {
                                    query = ""
                                    folderFilter = null
                                    favoritesOnly = false
                                }
                                showFilters = !showFilters
                            },
                        ) {
                            Icon(
                                painterResource(R.drawable.ic_filter),
                                contentDescription = stringResource(R.string.action_search_sort),
                                tint = if (showFilters) MaterialTheme.colorScheme.primary else LocalContentColor.current,
                            )
                        }
                        IconButton(onClick = { menuOpen = true }) {
                            Icon(painterResource(R.drawable.ic_menu_lines), contentDescription = stringResource(R.string.menu_main))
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
        bottomBar = {
            if (!selecting) BottomAppBar {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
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
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.add_source_file)) },
                        onClick = {
                            addMenuOpen = false
                            openFileLauncher.launch(arrayOf("*/*"))
                        },
                    )
                }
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
                    val hasFavorites = current.patterns.any { it.favorite }
                    val onlyFavorites = favoritesOnly && hasFavorites
                    val shown = remember(current.patterns, query, activeFolder, onlyFavorites, sort) {
                        sort.apply(LibraryFilter.apply(current.patterns, query, activeFolder, onlyFavorites))
                    }
                    Column(modifier = Modifier.fillMaxSize().padding(padding)) {
                        if (showFilters) {
                            LibraryFilterBar(
                                query = query,
                                onQueryChange = { query = it },
                                folders = folders,
                                selectedFolder = activeFolder,
                                onSelectFolder = { folderFilter = it },
                            )
                            LibraryToolbar(
                                sort = sort,
                                onSort = viewModel::setSort,
                                hasFavorites = hasFavorites,
                                favoritesOnly = onlyFavorites,
                                onFavoritesOnly = { favoritesOnly = it },
                                gridView = gridView,
                                onGridView = viewModel::setGridView,
                            )
                        }
                        if (shown.isEmpty()) {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Text(stringResource(R.string.library_no_match))
                            }
                        } else {
                            PatternList(
                                patterns = shown,
                                grid = gridView,
                                selected = selectedIds,
                                modifier = Modifier.fillMaxSize(),
                                loadThumbnail = loadThumbnail,
                                onClick = { summary ->
                                    when {
                                        selecting -> viewModel.toggleSelected(summary.id)
                                        summary.craftType.capabilities().tracking -> onOpenTracker(summary.id)
                                        else -> onOpenPattern(summary.id)
                                    }
                                },
                                onLongClick = { summary -> viewModel.toggleSelected(summary.id) },
                                actionsFor = { summary ->
                                    PatternActions(
                                        onPreview = { onOpenPreview(summary.id) },
                                        onDetails = { onOpenDetails(summary.id) },
                                        onTrack = { onOpenTracker(summary.id) },
                                        onExport = { onExport(summary.id) },
                                        onExportFile = {
                                            fileExportId = summary.id
                                            saveFileLauncher.launch("${ExportFileName.base(summary.name)}.${BackupFormat.EXTENSION}")
                                        },
                                        onMove = { moveId = summary.id },
                                        onRename = { renameId = summary.id },
                                        onDuplicate = { copyName -> viewModel.duplicate(summary.id, copyName) },
                                        onDelete = { deleteId = summary.id },
                                        onFavorite = { viewModel.setFavorite(summary.id, it) },
                                    )
                                },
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
                viewModel.createPattern(name, craftType, width, height, shape, onOpenPattern)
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

    if (moveSelected && selecting) {
        MoveToFolderDialog(
            currentFolder = "",
            folders = LibraryFilter.folders(patterns),
            onDismiss = { moveSelected = false },
            onConfirm = { folder ->
                moveSelected = false
                viewModel.moveSelected(folder)
            },
        )
    }

    if (deleteSelected && selecting) {
        DeletePatternsDialog(
            count = selectedIds.size,
            onDismiss = { deleteSelected = false },
            onConfirm = {
                deleteSelected = false
                viewModel.deleteSelected()
            },
        )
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
    grid: Boolean,
    selected: Set<Long>,
    modifier: Modifier,
    loadThumbnail: suspend (PatternSummary) -> ImageBitmap?,
    onClick: (PatternSummary) -> Unit,
    onLongClick: (PatternSummary) -> Unit,
    actionsFor: (PatternSummary) -> PatternActions,
) {
    val selecting = selected.isNotEmpty()
    val padding = PaddingValues(start = 16.dp, top = 8.dp, end = 16.dp, bottom = 16.dp)
    if (grid) {
        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            modifier = modifier,
            contentPadding = padding,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(patterns, key = { it.id }) { summary ->
                PatternCard(
                    summary = summary,
                    selected = summary.id in selected,
                    selecting = selecting,
                    onClick = { onClick(summary) },
                    onLongClick = { onLongClick(summary) },
                    actions = actionsFor(summary),
                    loadThumbnail = loadThumbnail,
                )
            }
        }
    } else {
        LazyColumn(
            modifier = modifier,
            contentPadding = padding,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(patterns, key = { it.id }) { summary ->
                PatternRow(
                    summary = summary,
                    selected = summary.id in selected,
                    selecting = selecting,
                    onClick = { onClick(summary) },
                    onLongClick = { onLongClick(summary) },
                    actions = actionsFor(summary),
                    loadThumbnail = loadThumbnail,
                )
            }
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
    LibraryMessage.FILE_SAVED -> R.string.message_file_saved
    LibraryMessage.FILE_IMPORTED -> R.string.message_file_imported
    LibraryMessage.ERROR -> R.string.message_error
}

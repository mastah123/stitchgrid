package com.example.stitchgrid.ui.library

import androidx.activity.compose.rememberLauncherForActivityResult
import kotlinx.coroutines.launch
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.material3.SnackbarDuration
import android.os.SystemClock
import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.activity.result.contract.ActivityResultContracts
import com.example.stitchgrid.data.backup.BackupFormat
import com.example.stitchgrid.domain.export.ExportFileName

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.IconButton
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FabPosition
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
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
import com.example.stitchgrid.domain.CraftType
import com.example.stitchgrid.ui.importer.ImportMode
import com.example.stitchgrid.ui.importer.ImportTypeDialog
import com.example.stitchgrid.domain.PatternSummary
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
    onOpenSettings: () -> Unit,
    defaultCraft: CraftType,
    loadThumbnail: suspend (PatternSummary) -> ImageBitmap?,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    val reminderDays by viewModel.backupReminderDays.collectAsStateWithLifecycle()
    var menuOpen by remember { mutableStateOf(false) }
    var addMenuOpen by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { viewModel.refreshReminder() }

    var craftFirstName by rememberSaveable { mutableStateOf<String?>(null) }
    val craftFirst = craftFirstName?.let { CraftType.fromName(it) }
    var showNewFolder by rememberSaveable { mutableStateOf(false) }
    var showCreate by rememberSaveable { mutableStateOf(false) }
    var showImportType by rememberSaveable { mutableStateOf(false) }
    var renameId by rememberSaveable { mutableStateOf<Long?>(null) }
    var deleteId by rememberSaveable { mutableStateOf<Long?>(null) }
    var moveId by rememberSaveable { mutableStateOf<Long?>(null) }
    var query by rememberSaveable { mutableStateOf("") }
    var tabName by rememberSaveable { mutableStateOf(LibraryTab.PATTERNS.name) }
    val tab = LibraryTab.fromName(tabName)
    var showSortDialog by rememberSaveable { mutableStateOf(false) }
    var folderFilter by rememberSaveable { mutableStateOf<String?>(null) }
    var favoritesOnly by rememberSaveable { mutableStateOf(false) }
    // The crafts to show, as their names joined by commas (empty: all).
    var craftNames by rememberSaveable { mutableStateOf("") }
    val craftFilter = remember(craftNames) { craftNames.split(',').filter { it.isNotBlank() }.map { CraftType.fromName(it) }.toSet() }
    var moveSelected by rememberSaveable { mutableStateOf(false) }
    var deleteSelected by rememberSaveable { mutableStateOf(false) }

    val sort by viewModel.sort.collectAsStateWithLifecycle()
    val gridView by viewModel.gridView.collectAsStateWithLifecycle()
    val selection by viewModel.selection.collectAsStateWithLifecycle()
    // Ignore selected patterns that no longer exist.
    val loadedPatterns = (state as? LibraryUiState.Loaded)?.patterns.orEmpty()
    val selectedIds = remember(selection, loadedPatterns) { loadedPatterns.map { it.id }.filter { it in selection }.toSet() }
    val selecting = selectedIds.isNotEmpty()
    val extraFolders by viewModel.extraFolders.collectAsStateWithLifecycle()

    // Back clears a selection first; at the top level a second press within two seconds exits.
    var lastBackAt by remember { mutableStateOf(0L) }
    val exitHint = stringResource(R.string.exit_hint)
    val scope = rememberCoroutineScope()
    BackHandler(enabled = selecting) { viewModel.clearSelection() }
    BackHandler(enabled = !selecting) {
        val now = SystemClock.elapsedRealtime()
        if (now - lastBackAt <= 2_000L) {
            (context as? Activity)?.finish()
        } else {
            lastBackAt = now
            scope.launch {
                snackbarHostState.currentSnackbarData?.dismiss()
                snackbarHostState.showSnackbar(exitHint, duration = SnackbarDuration.Short)
            }
        }
    }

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

    val showPatternList: @Composable (List<PatternSummary>, Boolean, Modifier) -> Unit = { list, grid, modifier ->
        PatternList(
            patterns = list,
            grid = grid,
            selected = selectedIds,
            modifier = modifier,
            loadThumbnail = loadThumbnail,
            onClick = { summary ->
                if (selecting) viewModel.toggleSelected(summary.id) else onOpenTracker(summary.id)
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

    Scaffold(
        topBar = {
            Column {
                if (selecting) {
                    LibrarySelectionBar(count = selectedIds.size, onClose = viewModel::clearSelection)
                } else if (tab == LibraryTab.PATTERNS) {
                    LibrarySearchBar(
                        query = query,
                        onQueryChange = { query = it },
                        filterActive = craftFilter.isNotEmpty() || favoritesOnly,
                        onFilter = { showSortDialog = true },
                        onMenu = { menuOpen = true },
                    )
                } else AppTopBar(
                    title = { Text(stringResource(tab.labelRes)) },
                    actions = {
                        IconButton(onClick = { menuOpen = true }) {
                            Icon(painterResource(R.drawable.ic_more), contentDescription = stringResource(R.string.menu_main))
                        }
                    },
                )
                reminderDays?.let { days ->
                    BackupReminderBanner(days = days, onBackup = onOpenBackup, onLater = viewModel::dismissReminder)
                }
            }
        },
        bottomBar = {
            if (selecting) {
                LibrarySelectionActions(
                    count = selectedIds.size,
                    allFavorites = loadedPatterns.filter { it.id in selectedIds }.all { it.favorite },
                    onFavorite = { viewModel.favoriteSelected(it) },
                    onMove = { moveSelected = true },
                    onSelectAll = { viewModel.selectAll(loadedPatterns.map { it.id }) },
                    onDelete = { deleteSelected = true },
                )
            } else {
                LibraryBottomBar(tab = tab, onTab = { tabName = it.name })
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButtonPosition = FabPosition.End,
        floatingActionButton = {
            if (!selecting && tab != LibraryTab.PROGRESS) {
                Box {
                    FloatingActionButton(onClick = { if (tab == LibraryTab.FOLDERS) showNewFolder = true else addMenuOpen = true }) {
                        Icon(
                            painterResource(R.drawable.ic_add),
                            contentDescription = stringResource(if (tab == LibraryTab.FOLDERS) R.string.folder_new else R.string.library_new_pattern),
                        )
                    }
                    if (addMenuOpen) {
                        AddMenuPopup(
                            onDismiss = { addMenuOpen = false },
                            onImage = {
                                addMenuOpen = false
                                showImportType = true
                            },
                            onPattern = {
                                addMenuOpen = false
                                showCreate = true
                            },
                            onSourceFile = {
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

            is LibraryUiState.Loaded -> when {
                tab == LibraryTab.FOLDERS -> LibraryFoldersTab(
                    patterns = current.patterns,
                    extraFolders = extraFolders,
                    onRemoveFolder = viewModel::removeFolder,
                    onOpenFolder = { folder ->
                        folderFilter = folder
                        tabName = LibraryTab.PATTERNS.name
                    },
                    loadThumbnail = loadThumbnail,
                    modifier = Modifier.padding(padding),
                )

                current.patterns.isEmpty() -> EmptyLibrary(modifier = Modifier.fillMaxSize().padding(padding))

                tab == LibraryTab.PROGRESS -> {
                    // Started but not finished, the one worked on last first.
                    val inProgress = remember(current.patterns) {
                        current.patterns.filter { it.doneCount > 0 && it.progressPercent < 100 }.sortedByDescending { it.updatedAt }
                    }
                    if (inProgress.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                            Text(stringResource(R.string.progress_empty), modifier = Modifier.padding(32.dp))
                        }
                    } else {
                        showPatternList(inProgress, false, Modifier.fillMaxSize().padding(padding))
                    }
                }

                else -> {
                    val activeFolder = LibraryFilter.validFolder(folderFilter, current.patterns)
                    val hasFavorites = current.patterns.any { it.favorite }
                    val onlyFavorites = favoritesOnly && hasFavorites
                    val shown = remember(current.patterns, query, activeFolder, onlyFavorites, craftFilter, sort, craftFirst) {
                        sort.apply(LibraryFilter.apply(current.patterns, query, activeFolder, onlyFavorites, craftFilter), craftFirst)
                    }
                    Column(modifier = Modifier.fillMaxSize().padding(padding)) {
                        if (activeFolder != null) {
                            FilterChip(
                                selected = true,
                                onClick = { folderFilter = null },
                                label = {
                                    Text(if (activeFolder == LibraryFilter.UNFILED) stringResource(R.string.library_filter_unfiled) else activeFolder)
                                },
                                trailingIcon = {
                                    Icon(
                                        painterResource(R.drawable.ic_close),
                                        contentDescription = stringResource(R.string.library_folder_clear),
                                        modifier = Modifier.size(18.dp),
                                    )
                                },
                                modifier = Modifier.padding(horizontal = 16.dp),
                            )
                        }
                        if (shown.isEmpty()) {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Text(stringResource(R.string.library_no_match))
                            }
                        } else {
                            showPatternList(shown, gridView, Modifier.fillMaxSize())
                        }
                    }
                }
            }
        }
    }

    if (menuOpen) {
        LibraryMenuPanel(
            onDismiss = { menuOpen = false },
            onSettings = {
                menuOpen = false
                onOpenSettings()
            },
            onBackup = {
                menuOpen = false
                onOpenBackup()
            },
            onPrivacy = {
                menuOpen = false
                onOpenPrivacy()
            },
        )
    }

    if (showSortDialog) {
        LibrarySortDialog(
            crafts = craftFilter,
            onCrafts = { craftNames = it.joinToString(",") { type -> type.name } },
            favoritesOnly = favoritesOnly,
            hasFavorites = loadedPatterns.any { it.favorite },
            onFavoritesOnly = { favoritesOnly = it },
            sort = sort,
            onSort = viewModel::setSort,
            craftFirst = craftFirst,
            onCraftFirst = { craftFirstName = it?.name },
            gridView = gridView,
            onGridView = viewModel::setGridView,
            onDismiss = { showSortDialog = false },
        )
    }

    val patterns = (state as? LibraryUiState.Loaded)?.patterns.orEmpty()

    if (showCreate) {
        NewPatternDialog(
            initialCraft = defaultCraft,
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

    if (showNewFolder) {
        NewFolderDialog(
            onDismiss = { showNewFolder = false },
            onCreate = { name ->
                showNewFolder = false
                viewModel.addFolder(name)
            },
        )
    }

    moveId?.let { id ->
        patterns.firstOrNull { it.id == id }?.let { target ->
            MoveToFolderDialog(
                currentFolder = target.folder,
                folders = LibraryFilter.allFolders(patterns, extraFolders),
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
            folders = LibraryFilter.allFolders(patterns, extraFolders),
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
    val padding = PaddingValues(start = 16.dp, top = 8.dp, end = 16.dp, bottom = 88.dp)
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

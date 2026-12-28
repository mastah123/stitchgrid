package com.example.stitchgrid.ui.importer

import android.content.ActivityNotFoundException
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.TextButton
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.stitchgrid.R
import com.example.stitchgrid.domain.CraftType
import com.example.stitchgrid.domain.PatternRules
import com.example.stitchgrid.ui.labelRes

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ImportScreen(
    viewModel: ImportViewModel,
    onBack: () -> Unit,
    onCreated: (CreatedPattern) -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    // No permission is needed: the system picker hands over just the chosen picture.
    val onPicked = { uri: Uri? -> if (uri != null) viewModel.load(uri) else viewModel.pickCancelled() }
    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia(), onPicked)
    val filePicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent(), onPicked)
    val openPicker = {
        // The photo picker where the phone has one, otherwise (or if it cannot start) the file chooser.
        val usePhotoPicker = ActivityResultContracts.PickVisualMedia.isPhotoPickerAvailable(context)
        try {
            if (usePhotoPicker) {
                photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            } else {
                filePicker.launch("image/*")
            }
        } catch (e: ActivityNotFoundException) {
            try {
                filePicker.launch("image/*")
            } catch (e2: ActivityNotFoundException) {
                viewModel.pickUnavailable()
            }
        }
    }

    // Open the picker once when the screen opens, not again after a rotation.
    var launched by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        if (!launched && viewModel.state.value is ImportUiState.Idle) {
            launched = true
            openPicker()
        }
    }
    LaunchedEffect(viewModel) { viewModel.created.collect { onCreated(it) } }
    LaunchedEffect(viewModel) {
        viewModel.messages.collect { message ->
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(
                when (message) {
                    ImportMessage.CREATE_FAILED -> context.getString(R.string.message_import_create_failed)
                },
            )
        }
    }

    Scaffold(
        topBar = {
            AppTopBar(
                title = { Text(stringResource(R.string.import_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.action_back))
                    }
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            when (val current = state) {
                ImportUiState.Loading -> CircularProgressIndicator(Modifier.align(Alignment.Center))
                ImportUiState.Idle -> Prompt(R.string.import_choose_hint, R.string.import_choose, openPicker)
                ImportUiState.Failed -> Prompt(R.string.import_failed, R.string.import_choose_other, openPicker)
                is ImportUiState.Ready -> ReadyContent(current.ui, viewModel, openPicker)
            }
        }
    }
}

@Composable
private fun BoxScope.Prompt(messageRes: Int, buttonRes: Int, onClick: () -> Unit) {
    Column(
        modifier = Modifier.align(Alignment.Center).padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(stringResource(messageRes), style = MaterialTheme.typography.bodyLarge)
        Button(onClick = onClick) { Text(stringResource(buttonRes)) }
    }
}

private enum class ImportTab(val label: Int) {
    PREVIEW(R.string.import_tab_preview),
    SIZE(R.string.import_tab_size),
    COLORS(R.string.import_tab_colors),
    CLEANUP(R.string.import_tab_cleanup),
    DETAILS(R.string.import_tab_details),
}

@Composable
private fun ReadyContent(ui: ImportReady, viewModel: ImportViewModel, onChooseOther: () -> Unit) {
    val result = ui.result
    val canCreate = result != null && result.palette.isNotEmpty() && PatternRules.isValidName(ui.name) && !ui.creating
    var tabIndex by rememberSaveable { mutableStateOf(0) }
    // A knot chart has no size, color or clean-up options.
    val tabs = if (ui.bracelet) listOf(ImportTab.PREVIEW, ImportTab.DETAILS) else ImportTab.entries
    val tab = tabs[tabIndex.coerceIn(0, tabs.size - 1)]

    Column(modifier = Modifier.fillMaxSize()) {
        // The picture with its crop frame takes the room above the tabs.
        Box(modifier = Modifier.weight(1f).fillMaxWidth().background(Color.Black)) {
            CropView(ui.image, ui.crop, onCrop = viewModel::setCrop, modifier = Modifier.fillMaxSize())
        }
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TextButton(onClick = onChooseOther) { Text(stringResource(R.string.import_choose_other)) }
            if (ui.busy) CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
            TextButton(onClick = viewModel::resetCrop) { Text(stringResource(R.string.import_crop_reset)) }
        }
        ScrollableTabRow(selectedTabIndex = tabIndex, edgePadding = 8.dp) {
            tabs.forEachIndexed { index, entry ->
                Tab(selected = index == tabIndex, onClick = { tabIndex = index }, text = { Text(stringResource(entry.label)) })
            }
        }
        Column(
            modifier = Modifier.heightIn(min = 120.dp, max = 260.dp).fillMaxWidth()
                .verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            when (tab) {
                ImportTab.PREVIEW -> PreviewTab(ui)
                ImportTab.SIZE -> SizeOptions(ui, viewModel, Modifier.fillMaxWidth())
                ImportTab.COLORS -> ColorOptions(ui, viewModel, Modifier.fillMaxWidth())
                ImportTab.CLEANUP -> CleanupOptions(ui, viewModel, Modifier.fillMaxWidth())
                ImportTab.DETAILS -> DetailsTab(ui, viewModel)
            }
        }
        Button(
            onClick = viewModel::create,
            enabled = canCreate,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
        ) {
            Text(stringResource(R.string.action_create_pattern))
        }
    }
}

@Composable
private fun PreviewTab(ui: ImportReady) {
    val result = ui.result
    if (result == null) {
        if (ui.bracelet && !ui.busy) {
            Text(
                stringResource(R.string.import_no_knots),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error,
            )
        }
        return
    }
    PatternPreview(result, modifier = Modifier.fillMaxWidth(), bracelet = ui.bracelet)
    Text(
        stringResource(R.string.import_preview_info, result.width, result.height, result.palette.size),
        style = MaterialTheme.typography.labelLarge,
    )
    if (result.palette.isEmpty()) {
        Text(
            stringResource(R.string.import_empty_result),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.error,
        )
    }
}

@Composable
private fun DetailsTab(ui: ImportReady, viewModel: ImportViewModel) {
    OutlinedTextField(
        value = ui.name,
        onValueChange = viewModel::setName,
        label = { Text(stringResource(R.string.field_name)) },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
    )
    Text(stringResource(R.string.field_craft), style = MaterialTheme.typography.labelLarge)
    Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        // A bracelet chart can only become a bracelet.
        val crafts = if (ui.bracelet) listOf(CraftType.BRACELET) else CraftType.entries
        crafts.forEach { type ->
            FilterChip(
                selected = ui.craft == type,
                onClick = { viewModel.setCraft(type) },
                label = { Text(stringResource(type.labelRes())) },
            )
        }
    }
}

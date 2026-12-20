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
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import com.example.stitchgrid.domain.CraftType
import com.example.stitchgrid.domain.PatternRules
import com.example.stitchgrid.ui.labelRes

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ImportScreen(
    viewModel: ImportViewModel,
    onBack: () -> Unit,
    onCreated: (Long) -> Unit,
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
            TopAppBar(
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

@Composable
private fun ReadyContent(ui: ImportReady, viewModel: ImportViewModel, onChooseOther: () -> Unit) {
    val result = ui.result
    val canCreate = result != null && result.palette.isNotEmpty() && PatternRules.isValidName(ui.name) && !ui.creating

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(stringResource(R.string.import_crop_hint), style = MaterialTheme.typography.bodyMedium)
        CropView(ui.image, ui.crop, onCrop = viewModel::setCrop, modifier = Modifier.fillMaxWidth())
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = viewModel::resetCrop) { Text(stringResource(R.string.import_crop_reset)) }
            OutlinedButton(onClick = onChooseOther) { Text(stringResource(R.string.import_choose_other)) }
        }

        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(stringResource(R.string.import_preview_title), style = MaterialTheme.typography.titleMedium)
            if (ui.busy) CircularProgressIndicator(modifier = Modifier.padding(2.dp), strokeWidth = 2.dp)
        }
        if (result != null) {
            PatternPreview(result, modifier = Modifier.fillMaxWidth())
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

        ImportOptionsPanel(ui, viewModel, modifier = Modifier.fillMaxWidth())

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
            CraftType.entries.forEach { type ->
                FilterChip(
                    selected = ui.craft == type,
                    onClick = { viewModel.setCraft(type) },
                    label = { Text(stringResource(type.labelRes())) },
                )
            }
        }
        Button(onClick = viewModel::create, enabled = canCreate, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.action_create_pattern))
        }
    }
}

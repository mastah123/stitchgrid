package com.example.stitchgrid.ui.create

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import com.example.stitchgrid.R
import com.example.stitchgrid.domain.CanvasPresets
import com.example.stitchgrid.domain.CraftType
import com.example.stitchgrid.domain.PatternRules
import com.example.stitchgrid.domain.PatternShape
import com.example.stitchgrid.ui.importer.ImportMode
import com.example.stitchgrid.ui.labelRes

/** The place to start a pattern: import a picture or pick a canvas size. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateCanvasScreen(
    viewModel: CreateCanvasViewModel,
    defaultName: String,
    onBack: () -> Unit,
    onImport: (ImportMode) -> Unit,
    onCreated: (Long) -> Unit,
) {
    var name by rememberSaveable { mutableStateOf(defaultName) }
    var craftName by rememberSaveable { mutableStateOf(CraftType.CROSS_STITCH.name) }
    var dialog by rememberSaveable { mutableStateOf(CanvasDialog.NONE.name) }
    val craft = CraftType.fromName(craftName)
    val nameValid = PatternRules.isValidName(name)

    val failed by viewModel.failed.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    LaunchedEffect(viewModel) { viewModel.created.collect { onCreated(it) } }
    LaunchedEffect(failed) {
        if (failed) {
            snackbarHostState.showSnackbar(context.getString(R.string.message_error))
            viewModel.failureShown()
        }
    }

    fun create(width: Int, height: Int, shape: PatternShape = PatternShape.SQUARE) {
        dialog = CanvasDialog.NONE.name
        viewModel.create(name, craft, width, height, shape)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.create_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.action_back))
                    }
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            Column(modifier = Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it.take(PatternRules.MAX_NAME_LENGTH) },
                    label = { Text(stringResource(R.string.field_name)) },
                    isError = !nameValid,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    CraftType.entries.forEach { type ->
                        FilterChip(
                            selected = type == craft,
                            onClick = { craftName = type.name },
                            label = { Text(stringResource(type.labelRes())) },
                        )
                    }
                }
            }
            HorizontalDivider(modifier = Modifier.padding(top = 8.dp))
            LazyColumn(modifier = Modifier.fillMaxSize()) {
                item {
                    SizeRow(stringResource(R.string.create_import_image), null) { dialog = CanvasDialog.IMPORT.name }
                }
                item {
                    SizeRow(
                        stringResource(R.string.create_standard),
                        stringResource(R.string.pattern_size_format, craft.defaultWidth, craft.defaultHeight),
                        enabled = nameValid,
                    ) { create(craft.defaultWidth, craft.defaultHeight) }
                }
                items(CanvasPresets.SIZES) { size ->
                    SizeRow(
                        stringResource(R.string.pattern_size_format, size, size),
                        null,
                        enabled = nameValid,
                    ) { create(size, size) }
                }
                item {
                    SizeRow(stringResource(R.string.create_custom), null, enabled = nameValid) {
                        dialog = CanvasDialog.CUSTOM.name
                    }
                }
                if (craft == CraftType.PERLER) {
                    item {
                        SizeRow(stringResource(R.string.create_circle), null, enabled = nameValid) {
                            dialog = CanvasDialog.CIRCLE.name
                        }
                    }
                    item {
                        SizeRow(stringResource(R.string.create_hexagon), null, enabled = nameValid) {
                            dialog = CanvasDialog.HEXAGON.name
                        }
                    }
                }
            }
        }
    }

    when (CanvasDialog.valueOf(dialog)) {
        CanvasDialog.NONE -> Unit
        CanvasDialog.IMPORT -> ImportTypeDialog(
            onDismiss = { dialog = CanvasDialog.NONE.name },
            onChoose = { mode ->
                dialog = CanvasDialog.NONE.name
                onImport(mode)
            },
        )
        CanvasDialog.CUSTOM -> CustomSizeDialog(
            initialWidth = craft.defaultWidth,
            initialHeight = craft.defaultHeight,
            onDismiss = { dialog = CanvasDialog.NONE.name },
            onConfirm = { w, h -> create(w, h) },
        )
        CanvasDialog.CIRCLE -> ShapeSizeDialog(
            shape = PatternShape.CIRCLE,
            onDismiss = { dialog = CanvasDialog.NONE.name },
            onConfirm = { w, h -> create(w, h, PatternShape.CIRCLE) },
        )
        CanvasDialog.HEXAGON -> ShapeSizeDialog(
            shape = PatternShape.HEXAGON,
            onDismiss = { dialog = CanvasDialog.NONE.name },
            onConfirm = { w, h -> create(w, h, PatternShape.HEXAGON) },
        )
    }
}

private enum class CanvasDialog { NONE, IMPORT, CUSTOM, CIRCLE, HEXAGON }

@Composable
private fun SizeRow(title: String, supporting: String?, enabled: Boolean = true, onClick: () -> Unit) {
    ListItem(
        headlineContent = { Text(title) },
        supportingContent = supporting?.let { { Text(it) } },
        modifier = Modifier.clickable(enabled = enabled, onClick = onClick),
    )
}

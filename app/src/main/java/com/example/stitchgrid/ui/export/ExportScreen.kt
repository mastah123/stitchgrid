package com.example.stitchgrid.ui.export

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.stitchgrid.R
import com.example.stitchgrid.data.backup.BackupFormat
import com.example.stitchgrid.domain.export.ExportFileName
import com.example.stitchgrid.domain.export.ExportFormat
import com.example.stitchgrid.domain.export.ExportLayout
import com.example.stitchgrid.domain.export.ExportOptions
import com.example.stitchgrid.domain.export.KnotChartBuilder
import com.example.stitchgrid.domain.export.KnotProblem
import com.example.stitchgrid.domain.export.KnotStyle
import com.example.stitchgrid.domain.export.ExportPreset
import com.example.stitchgrid.domain.export.ExportShape
import com.example.stitchgrid.domain.export.ExportSize
import com.example.stitchgrid.ui.AppTopBar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExportScreen(viewModel: ExportViewModel, onBack: () -> Unit) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    val pngLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("image/png")) { uri ->
        if (uri != null) viewModel.saveChart(uri)
    }
    val pdfLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/pdf")) { uri ->
        if (uri != null) viewModel.saveChart(uri)
    }
    val textLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/plain")) { uri ->
        if (uri != null) viewModel.saveShoppingList(uri)
    }
    val backupLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/octet-stream")) { uri ->
        if (uri != null) viewModel.saveBackup(uri)
    }

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            val done = when (event) {
                is ExportEvent.Share -> shareFile(context, event.file, event.mime)
                is ExportEvent.Print -> printPdf(context, event.file, event.jobName)
            }
            if (!done) {
                snackbarHostState.currentSnackbarData?.dismiss()
                snackbarHostState.showSnackbar(context.getString(R.string.message_share_unavailable))
            }
        }
    }

    LaunchedEffect(viewModel) {
        viewModel.messages.collect { message ->
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(
                context.getString(
                    if (message == ExportMessage.SAVED) R.string.message_export_saved else R.string.message_export_failed,
                ),
            )
        }
    }

    val ready = (state as? ExportLoadState.Ready)?.ui
    val base = ready?.let { ExportFileName.base(it.name) }

    Scaffold(
        topBar = {
            AppTopBar(
                title = { Text(ready?.name ?: stringResource(R.string.export_title), maxLines = 1) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.action_back))
                    }
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            if (ready != null && base != null) {
                ExportBottomBar(
                    enabled = !ready.busy && ready.knotProblem == null,
                    onShare = viewModel::share,
                    onSave = {
                        if (ready.options.format == ExportFormat.PDF) pdfLauncher.launch("$base.pdf") else pngLauncher.launch("$base.png")
                    },
                )
            }
        },
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            when (val current = state) {
                ExportLoadState.Loading -> CircularProgressIndicator(Modifier.align(Alignment.Center))
                ExportLoadState.NotFound -> CenteredMessage(stringResource(R.string.details_not_found))
                ExportLoadState.Failed -> CenteredMessage(stringResource(R.string.load_error))
                is ExportLoadState.Ready -> {
                    val ui = current.ui
                    ExportContent(
                        ui = ui,
                        viewModel = viewModel,
                        onSaveShopping = { textLauncher.launch("$base-shopping-list.txt") },
                        onSaveBackup = { backupLauncher.launch("$base.${BackupFormat.EXTENSION}") },
                    )
                }
            }
        }
    }
}

@Composable
private fun ExportContent(
    ui: ExportUi,
    viewModel: ExportViewModel,
    onSaveShopping: () -> Unit,
    onSaveBackup: () -> Unit,
) {
    val o = ui.options
    val isPng = o.format == ExportFormat.PNG
    val guidesOff = stringResource(R.string.export_guides_off)
    val shapeBox = stringResource(R.string.export_shape_box)
    val shapeCross = stringResource(R.string.export_shape_cross)
    val shapeBead = stringResource(R.string.export_shape_bead)
    val layoutPixels = stringResource(R.string.export_layout_pixels)
    val layoutKnots = stringResource(R.string.export_layout_knots)
    val knotAlpha = stringResource(R.string.export_knot_alpha)
    val knotNormal = stringResource(R.string.export_knot_normal)
    var addingPreset by rememberSaveable { mutableStateOf(false) }
    var deleting by remember { mutableStateOf<ExportPreset?>(null) }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        PreviewCard(ui)
        if (!ui.bracelet) {
            PresetsRow(
                presets = ui.presets,
                onApply = viewModel::applyPreset,
                onDelete = { deleting = it },
                onAdd = { addingPreset = true },
            )
            if (ui.presets.isNotEmpty()) {
                Text(stringResource(R.string.export_preset_hint), style = MaterialTheme.typography.bodySmall)
            }
        }

        ExportCard {
            if (!ui.bracelet) {
                LabeledRow(stringResource(R.string.export_layout)) {
                    SegmentedChoice(
                        options = ExportLayout.entries,
                        selected = o.layout,
                        label = { if (it == ExportLayout.PIXELS) layoutPixels else layoutKnots },
                        onSelect = { l -> viewModel.update { it.copy(layout = l) } },
                    )
                }
            }
            if (o.layout == ExportLayout.KNOTS && !ui.bracelet) {
                LabeledRow(stringResource(R.string.export_knot_type)) {
                    SegmentedChoice(
                        options = KnotStyle.entries,
                        selected = o.knotStyle,
                        label = { if (it == KnotStyle.ALPHA) knotAlpha else knotNormal },
                        onSelect = { k -> viewModel.update { it.copy(knotStyle = k) } },
                    )
                }
            }
            LabeledRow(stringResource(R.string.export_format)) {
                SegmentedChoice(
                    options = ExportFormat.entries,
                    selected = o.format,
                    label = { it.name },
                    onSelect = { f -> viewModel.update { it.copy(format = f) } },
                )
            }
            LabeledRow(stringResource(R.string.export_size), enabled = isPng) {
                SegmentedChoice(
                    options = ExportSize.entries,
                    selected = o.size,
                    label = { it.name },
                    onSelect = { s -> viewModel.update { it.copy(size = s) } },
                    enabled = isPng,
                )
            }
        }

        if (o.layout == ExportLayout.KNOTS) {
            ExportCard {
                SwitchRow(stringResource(R.string.export_arrows), o.showSymbols) { on -> viewModel.update { it.copy(showSymbols = on) } }
                if (ui.knotStrings.isNotEmpty() && !ui.bracelet) {
                    KnotStringsRow(
                        strings = ui.knotStrings,
                        anyFixed = o.knotPins.isNotEmpty(),
                        onTap = viewModel::cycleKnotString,
                        onClear = viewModel::clearKnotPins,
                    )
                }
            }
        } else {
            ExportCard {
                SwitchRow(stringResource(R.string.export_grid), o.showGrid) { on -> viewModel.update { it.copy(showGrid = on) } }
                if (o.showGrid) {
                    LabeledRow(stringResource(R.string.export_guides)) {
                        SegmentedChoice(
                            options = ExportOptions.GUIDE_CHOICES,
                            selected = o.guideEvery,
                            label = { if (it == 0) guidesOff else it.toString() },
                            onSelect = { g -> viewModel.update { it.copy(guideEvery = g) } },
                        )
                    }
                }
                LabeledRow(stringResource(R.string.export_shape)) {
                    SegmentedChoice(
                        options = ExportShape.entries,
                        selected = o.shape,
                        label = {
                            when (it) {
                                ExportShape.BOX -> shapeBox
                                ExportShape.CROSS -> shapeCross
                                ExportShape.BEAD -> shapeBead
                            }
                        },
                        onSelect = { s -> viewModel.update { it.copy(shape = s) } },
                    )
                }
                SwitchRow(stringResource(R.string.export_symbols), o.showSymbols) { on -> viewModel.update { it.copy(showSymbols = on) } }
            }
        }

        ExportCard {
            SwitchRow(stringResource(R.string.export_title_legend), o.showTitle) { on -> viewModel.update { it.copy(showTitle = on) } }
            SwitchRow(stringResource(R.string.export_watermark), o.watermark) { on -> viewModel.update { it.copy(watermark = on) } }
            SwitchRow(stringResource(R.string.export_shadow), o.shadow, enabled = isPng) { on -> viewModel.update { it.copy(shadow = on) } }
        }

        if (!ui.bracelet) ExportCard {
            Text(stringResource(R.string.export_shopping_title), style = MaterialTheme.typography.titleMedium)
            if (ui.items.isEmpty()) {
                Text(stringResource(R.string.export_shopping_empty), style = MaterialTheme.typography.bodyMedium)
            } else {
                Text(
                    text = ui.shoppingText,
                    style = MaterialTheme.typography.bodySmall,
                    fontFamily = FontFamily.Monospace,
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                )
            }
            OutlinedButton(
                onClick = onSaveShopping,
                enabled = !ui.busy && ui.items.isNotEmpty(),
                modifier = Modifier.fillMaxWidth(),
            ) { Text(stringResource(R.string.export_shopping)) }
        }

        ExportCard {
            Text(stringResource(R.string.export_backup_title), style = MaterialTheme.typography.titleMedium)
            Text(stringResource(R.string.export_backup_hint), style = MaterialTheme.typography.bodyMedium)
            OutlinedButton(onClick = onSaveBackup, enabled = !ui.busy, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.export_backup))
            }
            OutlinedButton(onClick = viewModel::print, enabled = !ui.busy && ui.knotProblem == null, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.export_print))
            }
        }
        if (ui.busy) CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
    }

    if (addingPreset) {
        AddPresetDialog(onDismiss = { addingPreset = false }, onSave = viewModel::addPreset)
    }
    deleting?.let { preset ->
        AlertDialog(
            onDismissRequest = { deleting = null },
            title = { Text(stringResource(R.string.export_preset_delete_title, preset.name)) },
            confirmButton = {
                TextButton(onClick = { viewModel.deletePreset(preset); deleting = null }) {
                    Text(stringResource(R.string.action_delete))
                }
            },
            dismissButton = { TextButton(onClick = { deleting = null }) { Text(stringResource(R.string.action_cancel)) } },
        )
    }
}

/** The picture as it will be exported. */
@Composable
private fun PreviewCard(ui: ExportUi) {
    val bitmap = ui.preview
    val image = remember(bitmap) { bitmap?.asImageBitmap() }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 160.dp, max = 420.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White),
        contentAlignment = Alignment.Center,
    ) {
        if (image != null) {
            Image(
                bitmap = image,
                contentDescription = stringResource(R.string.export_preview_description),
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxWidth().heightIn(max = 420.dp),
            )
        } else if (ui.knotProblem != null) {
            Text(
                text = knotProblemText(ui.knotProblem),
                style = MaterialTheme.typography.bodyMedium,
                color = Color.DarkGray,
                modifier = Modifier.padding(16.dp),
            )
        } else {
            CircularProgressIndicator()
        }
    }
}

@Composable
private fun knotProblemText(problem: KnotProblem): String = when (problem) {
    KnotProblem.Empty -> stringResource(R.string.knot_problem_empty)
    KnotProblem.TooBig -> stringResource(R.string.knot_problem_big, KnotChartBuilder.MAX_WIDTH, KnotChartBuilder.MAX_ROWS)
    is KnotProblem.TooManyColors -> stringResource(R.string.knot_problem_colors, KnotChartBuilder.MAX_COLORS, problem.count)
    KnotProblem.CannotBeKnotted -> stringResource(R.string.knot_problem_impossible)
}

@Composable
private fun ExportBottomBar(enabled: Boolean, onShare: () -> Unit, onSave: () -> Unit) {
    Surface(tonalElevation = 3.dp, color = MaterialTheme.colorScheme.surface) {
        Row(
            modifier = Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            OutlinedButton(onClick = onShare, enabled = enabled, modifier = Modifier.weight(1f)) {
                Text(stringResource(R.string.export_share))
            }
            Button(onClick = onSave, enabled = enabled, modifier = Modifier.weight(1f)) {
                Text(stringResource(R.string.export_save))
            }
        }
    }
}

@Composable
private fun AddPresetDialog(onDismiss: () -> Unit, onSave: (String) -> Boolean) {
    var name by rememberSaveable { mutableStateOf("") }
    var failed by rememberSaveable { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.export_preset_add)) },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it; failed = false },
                singleLine = true,
                isError = failed,
                label = { Text(stringResource(R.string.export_preset_name)) },
                supportingText = if (failed) {
                    { Text(stringResource(R.string.export_preset_failed)) }
                } else {
                    null
                },
            )
        },
        confirmButton = {
            TextButton(onClick = { if (onSave(name)) onDismiss() else failed = true }) {
                Text(stringResource(R.string.action_save))
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) } },
    )
}

@Composable
private fun BoxScope.CenteredMessage(text: String) {
    Text(
        text = text,
        modifier = Modifier.align(Alignment.Center).padding(32.dp),
        style = MaterialTheme.typography.bodyLarge,
    )
}

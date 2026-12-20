package com.example.stitchgrid.ui.export

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.stitchgrid.R
import com.example.stitchgrid.data.backup.BackupFormat
import com.example.stitchgrid.domain.export.ExportFileName

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExportScreen(viewModel: ExportViewModel, onBack: () -> Unit) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    val pngLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("image/png")) { uri ->
        if (uri != null) viewModel.savePng(uri)
    }
    val pdfLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/pdf")) { uri ->
        if (uri != null) viewModel.savePdf(uri)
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

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.export_title)) },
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
                ExportLoadState.Loading -> CircularProgressIndicator(Modifier.align(Alignment.Center))
                ExportLoadState.NotFound -> CenteredMessage(stringResource(R.string.details_not_found))
                ExportLoadState.Failed -> CenteredMessage(stringResource(R.string.load_error))
                is ExportLoadState.Ready -> {
                    val ui = current.ui
                    val base = ExportFileName.base(ui.name)
                    Column(
                        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(ui.name, style = MaterialTheme.typography.titleLarge)

                        Text(stringResource(R.string.export_picture_options), style = MaterialTheme.typography.titleMedium)
                        SwitchRow(R.string.option_symbols, ui.showSymbols, viewModel::setShowSymbols)
                        SwitchRow(R.string.option_grid, ui.showGrid, viewModel::setShowGrid)
                        ExportButton(R.string.export_png, !ui.busy) { pngLauncher.launch("$base.png") }
                        ExportButton(R.string.export_pdf, !ui.busy) { pdfLauncher.launch("$base.pdf") }

                        Text(stringResource(R.string.export_share_title), style = MaterialTheme.typography.titleMedium)
                        ExportButton(R.string.export_share_png, !ui.busy, viewModel::sharePng)
                        ExportButton(R.string.export_share_pdf, !ui.busy, viewModel::sharePdf)
                        ExportButton(R.string.export_print, !ui.busy, viewModel::print)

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
                        ExportButton(R.string.export_shopping, !ui.busy && ui.items.isNotEmpty()) {
                            textLauncher.launch("$base-shopping-list.txt")
                        }

                        Text(stringResource(R.string.export_backup_title), style = MaterialTheme.typography.titleMedium)
                        Text(stringResource(R.string.export_backup_hint), style = MaterialTheme.typography.bodyMedium)
                        ExportButton(R.string.export_backup, !ui.busy) {
                            backupLauncher.launch("$base.${BackupFormat.EXTENSION}")
                        }
                        if (ui.busy) CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
                    }
                }
            }
        }
    }
}

@Composable
private fun ExportButton(labelRes: Int, enabled: Boolean, onClick: () -> Unit) {
    OutlinedButton(onClick = onClick, enabled = enabled, modifier = Modifier.fillMaxWidth()) {
        Text(stringResource(labelRes))
    }
}

@Composable
private fun SwitchRow(labelRes: Int, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(stringResource(labelRes), style = MaterialTheme.typography.bodyLarge)
        Switch(checked = checked, onCheckedChange = onChange)
    }
}

@Composable
private fun BoxScope.CenteredMessage(text: String) {
    Text(
        text = text,
        modifier = Modifier.align(Alignment.Center).padding(32.dp),
        style = MaterialTheme.typography.bodyLarge,
    )
}

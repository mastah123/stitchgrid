package com.example.stitchgrid.ui.backup

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.stitchgrid.R
import com.example.stitchgrid.data.backup.BackupError
import com.example.stitchgrid.data.backup.BackupFormat
import java.text.DateFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BackupScreen(viewModel: BackupViewModel, onBack: () -> Unit) {
    val ui by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    val saveLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/octet-stream")) { uri ->
        if (uri != null) viewModel.backupAll(uri)
    }
    val openLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) viewModel.restore(uri)
    }

    LaunchedEffect(viewModel) {
        viewModel.messages.collect { message ->
            val text = when (message) {
                is BackupMessage.BackedUp -> context.resources.getQuantityString(R.plurals.message_backed_up, message.count, message.count)
                is BackupMessage.Restored -> context.resources.getQuantityString(R.plurals.message_restored, message.count, message.count)
                BackupMessage.WriteFailed -> context.getString(R.string.message_backup_write_failed)
                BackupMessage.ReadFailed -> context.getString(R.string.message_backup_read_failed)
                is BackupMessage.RestoreFailed -> context.getString(
                    when (message.error) {
                        BackupError.NOT_A_BACKUP -> R.string.message_restore_not_backup
                        BackupError.NEWER_VERSION -> R.string.message_restore_newer
                        BackupError.CORRUPT -> R.string.message_restore_corrupt
                    },
                )
            }
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(text)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.backup_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.action_back))
                    }
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(stringResource(R.string.backup_hint), style = MaterialTheme.typography.bodyMedium)
            val last = ui.lastBackupAt
            Text(
                text = if (last == null) {
                    stringResource(R.string.backup_never)
                } else {
                    stringResource(R.string.backup_last, DateFormat.getDateTimeInstance().format(Date(last)))
                },
                style = MaterialTheme.typography.titleMedium,
            )
            Button(
                onClick = { saveLauncher.launch(defaultFileName()) },
                enabled = !ui.busy,
                modifier = Modifier.fillMaxWidth(),
            ) { Text(stringResource(R.string.backup_all)) }

            Text(stringResource(R.string.restore_hint), style = MaterialTheme.typography.bodyMedium)
            OutlinedButton(
                onClick = { openLauncher.launch(arrayOf("*/*")) },
                enabled = !ui.busy,
                modifier = Modifier.fillMaxWidth(),
            ) { Text(stringResource(R.string.restore_from_file)) }

            Text(stringResource(R.string.reminder_title), style = MaterialTheme.typography.titleMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ReminderChip(R.string.reminder_off, 0, ui.reminderDays, viewModel::setReminderDays)
                ReminderChip(R.string.reminder_weekly, 7, ui.reminderDays, viewModel::setReminderDays)
                ReminderChip(R.string.reminder_monthly, 30, ui.reminderDays, viewModel::setReminderDays)
            }
            if (ui.busy) CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
        }
    }
}

@Composable
private fun ReminderChip(labelRes: Int, days: Int, current: Int, onSelect: (Int) -> Unit) {
    FilterChip(selected = current == days, onClick = { onSelect(days) }, label = { Text(stringResource(labelRes)) })
}

private fun defaultFileName(): String =
    "stitchgrid-backup-" + SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date()) + "." + BackupFormat.EXTENSION

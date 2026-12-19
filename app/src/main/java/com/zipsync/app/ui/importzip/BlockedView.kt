package com.zipsync.app.ui.importzip

import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.zipsync.app.git.SyncState
import com.zipsync.app.ui.common.ConfirmDialog

@Composable
fun BlockedView(imports: ImportController, session: ImportSession, stage: ImportStage.Blocked) {
    var confirm by remember(stage) { mutableStateOf(false) }
    val state = stage.state
    val explanation = when (state) {
        is SyncState.Uncommitted -> "The folder has uncommitted changes:\n" +
            state.files.take(15).joinToString("\n") +
            if (state.files.size > 15) "\n…and ${state.files.size - 15} more" else ""
        is SyncState.Unpushed ->
            if (state.diverged) "This phone and GitHub both have new commits. ZipSync doesn't merge or force push."
            else "A commit on this phone has not reached GitHub."
        SyncState.Ready -> ""
    }

    stage.reason?.let { Text(it, color = MaterialTheme.colorScheme.error) }
    Text(explanation)
    if (state is SyncState.Unpushed && !state.diverged) {
        Button(onClick = { imports.retryPush(session) }) { Text("Retry push") }
    }
    OutlinedButton(onClick = { imports.retry(session) }) { Text("Check again") }
    OutlinedButton(onClick = { confirm = true }) {
        Text(if (state is SyncState.Uncommitted) "Discard changes…" else "Discard local commits…")
    }
    TextButton(onClick = { imports.dismiss(session.projectId) }) { Text("Cancel import") }

    if (confirm) {
        ConfirmDialog(
            title = "Discard permanently?",
            text = if (state is SyncState.Uncommitted) {
                "All uncommitted changes and new files in this folder will be lost. Ignored files stay."
            } else {
                "The unpushed commits and any uncommitted changes will be lost. The branch resets to GitHub's version."
            },
            action = "Discard",
            onConfirm = { confirm = false; imports.discard(session) },
            onDismiss = { confirm = false },
        )
    }
}

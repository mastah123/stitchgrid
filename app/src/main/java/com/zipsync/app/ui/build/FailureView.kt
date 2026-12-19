package com.zipsync.app.ui.build

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import com.zipsync.app.build.BuildRecord
import com.zipsync.app.build.ClaudePrompt
import com.zipsync.app.share.FileSharing
import com.zipsync.app.ui.AppViewModel
import com.zipsync.app.ui.Screen
import java.io.File

private const val PREVIEW = 12

@Composable
fun FailureView(model: AppViewModel, record: BuildRecord, busy: Boolean) {
    val context = LocalContext.current
    val failure = record.failure ?: return
    Text("Job: ${failure.job}")
    failure.step?.let { Text("Failed step: $it") }
    SelectionContainer {
        Text(
            failure.errorLines.take(PREVIEW).joinToString("\n"),
            fontFamily = FontFamily.Monospace,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.error,
        )
    }
    Button(
        onClick = { FileSharing.copy(context, ClaudePrompt.forFailure(record)) },
        modifier = Modifier.fillMaxWidth(),
    ) { Text("Copy error for Claude") }
    val log = failure.logPath?.let(::File)
    if (log != null) {
        OutlinedButton(onClick = { model.show(Screen.Log(record.projectId)) }, Modifier.fillMaxWidth()) {
            Text("View full log")
        }
        OutlinedButton(onClick = { FileSharing.shareText(context, log) }, Modifier.fillMaxWidth()) {
            Text("Share log")
        }
    }
    OutlinedButton(onClick = { model.builds.rerun(record) }, Modifier.fillMaxWidth(), enabled = !busy) {
        Text("Re-run failed jobs")
    }
}

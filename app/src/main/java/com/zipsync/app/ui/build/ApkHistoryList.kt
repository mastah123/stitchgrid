package com.zipsync.app.ui.build

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.zipsync.app.build.ApkHistory
import com.zipsync.app.install.ApkInstaller
import java.text.DateFormat
import java.util.Date

/** The last few downloaded builds, in a collapsed row, so an earlier one can be installed again. */
@Composable
fun ApkHistoryList(projectId: String, currentPaths: List<String>) {
    val context = LocalContext.current
    var open by rememberSaveable(projectId) { mutableStateOf(false) }
    val older = remember(projectId, currentPaths) {
        ApkHistory.list(context.filesDir, projectId).filter { it.path !in currentPaths }
    }
    if (older.isEmpty()) return
    TextButton(onClick = { open = !open }) { Text("Earlier builds (${older.size})${if (open) " ▲" else " ▼"}") }
    if (!open) return
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        older.forEach { entry ->
            val date = DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT).format(Date(entry.builtAt))
            OutlinedButton(onClick = { ApkInstaller.install(context, entry.path) }, modifier = Modifier.fillMaxWidth()) {
                Text("Install ${entry.sha} · $date")
            }
        }
    }
}

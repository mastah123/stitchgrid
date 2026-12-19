package com.zipsync.app.ui.build

import com.zipsync.app.ui.common.SkeletonLines
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import com.zipsync.app.build.BuildHub
import com.zipsync.app.build.LogParser
import com.zipsync.app.share.FileSharing
import com.zipsync.app.ui.AppViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

private const val SHOWN = 5_000

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LogScreen(model: AppViewModel, projectId: String) {
    val context = LocalContext.current
    val file = BuildHub.record(projectId)?.failure?.logPath?.let(::File)
    val lines by produceState<List<String>?>(null, file) {
        value = withContext(Dispatchers.IO) {
            runCatching {
                val kept = ArrayDeque<String>()
                file!!.forEachLine {
                    kept.addLast(LogParser.clean(it))
                    if (kept.size > SHOWN) kept.removeFirst()
                }
                kept.toList()
            }.getOrDefault(listOf("The log is no longer available."))
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Build log") },
                navigationIcon = {
                    IconButton(onClick = model::back) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
            )
        },
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize()) {
            val loaded = lines
            if (loaded == null) {
                SkeletonLines(8, Modifier.padding(16.dp))
            } else {
                Row {
                    TextButton(onClick = { FileSharing.copy(context, loaded.joinToString("\n")) }) { Text("Copy") }
                    TextButton(onClick = { file?.let { FileSharing.shareText(context, it) } }) { Text("Share") }
                }
                SelectionContainer {
                    LazyColumn(Modifier.fillMaxSize()) {
                        items(loaded) {
                            Text(
                                it,
                                Modifier.padding(horizontal = 12.dp),
                                fontFamily = FontFamily.Monospace,
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }
                    }
                }
            }
        }
    }
}

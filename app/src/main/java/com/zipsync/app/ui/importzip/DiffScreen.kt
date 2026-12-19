package com.zipsync.app.ui.importzip

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.zipsync.app.ui.AppViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DiffScreen(model: AppViewModel, projectId: String, path: String) {
    val review = model.imports.session(projectId)?.stage as? ImportStage.Review
    val patch = review?.plan?.changes?.firstOrNull { it.path == path }?.patch
    val lines = remember(patch) { patch?.lines() ?: listOf("This review is no longer available.") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(path.substringAfterLast('/'), maxLines = 1, overflow = TextOverflow.Ellipsis) },
                navigationIcon = {
                    IconButton(onClick = model::back) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
            )
        },
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize()) {
            Text(path, Modifier.padding(horizontal = 16.dp, vertical = 4.dp))
            DiffView(lines, Modifier.fillMaxSize())
        }
    }
}

@Composable
fun DiffLine(line: String, wrap: Boolean = true) {
    val tint = when {
        line.startsWith("+") -> Color(0x332E9E44)
        line.startsWith("-") -> Color(0x33D93F3F)
        line.startsWith("@@") -> MaterialTheme.colorScheme.surfaceVariant
        else -> Color.Transparent
    }
    Text(
        line,
        modifier = Modifier.fillMaxWidth().background(tint).padding(horizontal = 12.dp),
        fontFamily = FontFamily.Monospace,
        softWrap = wrap,
        style = MaterialTheme.typography.bodySmall,
    )
}

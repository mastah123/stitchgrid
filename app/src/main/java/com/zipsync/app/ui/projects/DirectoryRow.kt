package com.zipsync.app.ui.projects

import android.content.ActivityNotFoundException
import android.content.Intent
import android.provider.DocumentsContract
import android.widget.Toast
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.zipsync.app.model.Project
import com.zipsync.app.storage.FileAccess
import com.zipsync.app.storage.FolderLink

/** The project's folder on the phone, with a button that opens it in the Files app. */
@Composable
fun DirectoryRow(project: Project, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    Surface(modifier.fillMaxWidth(), shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surfaceContainerHigh) {
        Row(Modifier.padding(start = 12.dp, end = 8.dp, top = 4.dp, bottom = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("DIRECTORY", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(project.folder, style = MaterialTheme.typography.bodyLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            OutlinedButton(onClick = { openFolder(context, project.folder) }) { Text("Open") }
        }
    }
}

private fun openFolder(context: android.content.Context, path: String) {
    val id = FolderLink.documentId(path, FileAccess.root)
    if (id == null) {
        Toast.makeText(context, "This folder can't be opened from here.", Toast.LENGTH_LONG).show()
        return
    }
    val uri = DocumentsContract.buildDocumentUri("com.android.externalstorage.documents", id)
    val intent = Intent(Intent.ACTION_VIEW).setDataAndType(uri, DocumentsContract.Document.MIME_TYPE_DIR)
    try {
        context.startActivity(intent)
    } catch (e: ActivityNotFoundException) {
        Toast.makeText(context, "No Files app could open the folder.", Toast.LENGTH_LONG).show()
    }
}

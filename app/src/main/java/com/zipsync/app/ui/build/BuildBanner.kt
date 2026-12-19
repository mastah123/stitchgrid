package com.zipsync.app.ui.build

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.zipsync.app.build.BuildRecord
import com.zipsync.app.build.BuildState
import java.text.DateFormat
import java.util.Date

/** The headline of the Build pop-up: how the latest build went, for which commit and version. */
@Composable
fun BuildBanner(record: BuildRecord) {
    val status = ProjectStatus.of(record, false)
    val color = status?.color ?: MaterialTheme.colorScheme.outline
    val title = status?.label ?: sentence(record.state)
    val date = remember(record.startedAt) {
        DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(Date(record.startedAt))
    }
    val version = record.packageName?.let { record.versionName?.let { name -> " · $name (code ${record.versionCode})" } }.orEmpty()
    val size = record.sizeLabel()?.let { " · $it" }.orEmpty()
    Surface(
        Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = color.copy(alpha = 0.16f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.55f)),
    ) {
        Row(Modifier.padding(12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(status?.icon ?: Icons.Default.Info, contentDescription = null, tint = color, modifier = Modifier.size(32.dp))
            Column {
                Text(title, style = MaterialTheme.typography.titleLarge)
                Text("Commit ${record.sha.take(7)}$version$size", style = MaterialTheme.typography.bodyMedium)
                record.replacedNote?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                Text(listOfNotNull(date, record.tookLabel()?.let { "took $it" }).joinToString(" · "), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

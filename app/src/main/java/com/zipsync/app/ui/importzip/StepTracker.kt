package com.zipsync.app.ui.importzip

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.zipsync.app.model.ImportSteps

/** Shows Check zip → Sync → Scan → Review → Push. [current] is the active step; [ImportSteps.names].size means all done. */
@Composable
fun StepTracker(current: Int, problem: Boolean = false) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        ImportSteps.names.forEachIndexed { index, name ->
            val done = index < current
            val active = index == current
            val failed = active && problem
            val color = when {
                failed -> MaterialTheme.colorScheme.error
                done || active -> MaterialTheme.colorScheme.primary
                else -> MaterialTheme.colorScheme.surfaceVariant
            }
            val state = when {
                failed -> "problem"
                done -> "done"
                active -> "in progress"
                else -> "waiting"
            }
            Column(
                Modifier.weight(1f).semantics(mergeDescendants = true) { contentDescription = "$name, $state" },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Box(Modifier.size(24.dp).background(color, CircleShape), contentAlignment = Alignment.Center) {
                    val onColor = if (done || active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                    when {
                        failed -> Icon(Icons.Default.Warning, null, Modifier.size(14.dp), tint = MaterialTheme.colorScheme.onError)
                        done -> Icon(Icons.Default.Check, null, Modifier.size(14.dp), tint = onColor)
                        else -> Text("${index + 1}", style = MaterialTheme.typography.labelMedium, color = onColor)
                    }
                }
                Text(
                    name,
                    style = MaterialTheme.typography.labelSmall,
                    textAlign = TextAlign.Center,
                    color = if (done || active) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

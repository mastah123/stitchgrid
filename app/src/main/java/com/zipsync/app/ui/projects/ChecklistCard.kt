package com.zipsync.app.ui.projects

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.zipsync.app.model.ChecklistItem
import com.zipsync.app.model.ChecklistTarget
import com.zipsync.app.ui.AppViewModel
import com.zipsync.app.ui.Screen

/** The getting-started checklist. Each open step opens the place where it is done. */
@Composable
fun ChecklistCard(model: AppViewModel, items: List<ChecklistItem>) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "Get started · ${items.count { it.done }}/${items.size}",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f),
                )
                TextButton(onClick = model::hideChecklist) { Text("Hide") }
            }
            items.forEach { item ->
                val open = {
                    when (item.target) {
                        ChecklistTarget.SETTINGS -> model.show(Screen.Settings)
                        ChecklistTarget.ADD_PROJECT -> model.show(Screen.Form(null))
                        ChecklistTarget.NONE -> Unit
                    }
                }
                Row(
                    Modifier.fillMaxWidth().then(if (item.done || item.target == ChecklistTarget.NONE) Modifier else Modifier.clickable { open() }),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        if (item.done) Icons.Default.CheckCircle else Icons.Default.Info,
                        contentDescription = if (item.done) "Done" else "To do",
                        tint = if (item.done) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(24.dp),
                    )
                    Column(Modifier.weight(1f)) {
                        Text(
                            item.title,
                            style = MaterialTheme.typography.bodyMedium,
                            textDecoration = if (item.done) TextDecoration.LineThrough else null,
                        )
                        if (!item.done) {
                            Text(item.text, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }
}

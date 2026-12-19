package com.example.stitchgrid.ui.library

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.example.stitchgrid.R
import com.example.stitchgrid.domain.PatternRules

/** Choose an existing folder, no folder, or type the name of a new folder. */
@Composable
fun MoveToFolderDialog(
    currentFolder: String,
    folders: List<String>,
    onDismiss: () -> Unit,
    onConfirm: (folder: String) -> Unit,
) {
    var selected by rememberSaveable { mutableStateOf(currentFolder) }
    var newName by rememberSaveable { mutableStateOf("") }
    val chosen = if (newName.isNotBlank()) PatternRules.normalizeFolder(newName) else selected

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.move_title)) },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                FolderChoice(stringResource(R.string.move_no_folder), selected.isEmpty() && newName.isBlank()) {
                    selected = ""
                    newName = ""
                }
                for (name in folders) {
                    FolderChoice(name, selected == name && newName.isBlank()) {
                        selected = name
                        newName = ""
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = newName,
                    onValueChange = { newName = it.take(PatternRules.MAX_FOLDER_LENGTH) },
                    label = { Text(stringResource(R.string.move_new_folder)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(chosen) }) { Text(stringResource(R.string.action_save)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) }
        },
    )
}

@Composable
private fun FolderChoice(label: String, selected: Boolean, onSelect: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .selectable(selected = selected, onClick = onSelect, role = Role.RadioButton)
            .padding(vertical = 4.dp),
    ) {
        RadioButton(selected = selected, onClick = null)
        Text(label, modifier = Modifier.padding(start = 12.dp))
    }
}

package com.zipsync.app.ui.projects

import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.zipsync.app.model.Project

enum class TabAction { PIN, MUTE, CLOSE, EDIT }

/** The dropdown that opens when the active project tab is tapped again. Tabs are reordered by dragging. */
@Composable
fun TabMenu(
    expanded: Boolean,
    project: Project,
    canEdit: Boolean,
    onDismiss: () -> Unit,
    onAction: (TabAction) -> Unit,
) {
    @Composable
    fun Item(text: String, action: TabAction, enabled: Boolean = true) {
        DropdownMenuItem(
            text = { Text(text) },
            enabled = enabled,
            onClick = { onDismiss(); onAction(action) },
        )
    }
    DropdownMenu(expanded = expanded, onDismissRequest = onDismiss) {
        Item(if (project.pinned) "Unpin tab" else "Pin tab", TabAction.PIN)
        Item(if (project.muted) "Unmute notifications" else "Mute notifications", TabAction.MUTE)
        Item("Close tab", TabAction.CLOSE)
        Item("Edit project", TabAction.EDIT, enabled = canEdit)
    }
}

package com.example.stitchgrid.ui.editor

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import com.example.stitchgrid.ui.AppTopBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.example.stitchgrid.R

/** Back, undo, redo and a three-dot menu. The menu items come from [menuContent]. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditorTopBar(
    canUndo: Boolean,
    canRedo: Boolean,
    menuEnabled: Boolean,
    onBack: () -> Unit,
    onUndo: () -> Unit,
    onRedo: () -> Unit,
    /** Extra icon buttons placed just before the three-dot menu. */
    extraActions: @Composable () -> Unit = {},
    menuContent: @Composable ColumnScope.(dismiss: () -> Unit) -> Unit,
) {
    var menuOpen by remember { mutableStateOf(false) }
    AppTopBar(
        title = {
            Row {
                IconButton(onClick = onUndo, enabled = canUndo) {
                    Icon(painterResource(R.drawable.ic_undo), contentDescription = stringResource(R.string.action_undo))
                }
                IconButton(onClick = onRedo, enabled = canRedo) {
                    Icon(painterResource(R.drawable.ic_redo), contentDescription = stringResource(R.string.action_redo))
                }
            }
        },
        navigationIcon = {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = stringResource(R.string.action_back),
                )
            }
        },
        actions = {
            extraActions()
            // The menu is anchored to its button so it opens under it, at the right edge.
            Box {
                IconButton(onClick = { menuOpen = true }, enabled = menuEnabled) {
                    Icon(Icons.Default.MoreVert, contentDescription = stringResource(R.string.menu_more))
                }
                DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                    menuContent(this) { menuOpen = false }
                }
            }
        },
        modifier = Modifier,
    )
}

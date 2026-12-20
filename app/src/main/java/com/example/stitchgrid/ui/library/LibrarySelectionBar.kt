package com.example.stitchgrid.ui.library

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.example.stitchgrid.R

/** The top bar while patterns are being selected: close, count, favorite, delete and a menu. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LibrarySelectionBar(
    count: Int,
    allFavorites: Boolean,
    onClose: () -> Unit,
    onFavorite: (Boolean) -> Unit,
    onMove: () -> Unit,
    onSelectAll: () -> Unit,
    onDelete: () -> Unit,
) {
    var menuOpen by remember { mutableStateOf(false) }
    TopAppBar(
        title = { Text(stringResource(R.string.selected_count, count)) },
        navigationIcon = {
            IconButton(onClick = onClose) {
                Icon(Icons.Default.Close, contentDescription = stringResource(R.string.selection_close))
            }
        },
        actions = {
            IconButton(onClick = { onFavorite(!allFavorites) }, enabled = count > 0) {
                Icon(
                    painter = painterResource(if (allFavorites) R.drawable.ic_star else R.drawable.ic_star_outline),
                    contentDescription = stringResource(if (allFavorites) R.string.fav_remove else R.string.fav_add),
                )
            }
            IconButton(onClick = onDelete, enabled = count > 0) {
                Icon(painterResource(R.drawable.ic_sel_delete), contentDescription = stringResource(R.string.action_delete))
            }
            IconButton(onClick = { menuOpen = true }) {
                Icon(Icons.Default.MoreVert, contentDescription = stringResource(R.string.menu_more))
            }
            DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.select_all)) },
                    onClick = {
                        menuOpen = false
                        onSelectAll()
                    },
                )
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.action_move)) },
                    enabled = count > 0,
                    onClick = {
                        menuOpen = false
                        onMove()
                    },
                )
            }
        },
    )
}

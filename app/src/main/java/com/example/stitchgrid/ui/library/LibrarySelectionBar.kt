package com.example.stitchgrid.ui.library

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.stitchgrid.R
import com.example.stitchgrid.ui.AppTopBar

/** The top bar while patterns are being selected: close and how many are selected. */
@Composable
fun LibrarySelectionBar(count: Int, onClose: () -> Unit) {
    AppTopBar(
        title = { Text(stringResource(R.string.selected_count, count)) },
        navigationIcon = {
            IconButton(onClick = onClose) {
                Icon(painterResource(R.drawable.ic_close), contentDescription = stringResource(R.string.selection_close))
            }
        },
    )
}

/** What can be done with the selected patterns, at the bottom where the tabs are otherwise. */
@Composable
fun LibrarySelectionActions(
    count: Int,
    allFavorites: Boolean,
    onFavorite: (Boolean) -> Unit,
    onMove: () -> Unit,
    onSelectAll: () -> Unit,
    onDelete: () -> Unit,
) {
    Surface(modifier = Modifier.fillMaxWidth(), color = MaterialTheme.colorScheme.surfaceContainer) {
        Row(
            modifier = Modifier.navigationBarsPadding().padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
            val enabled = count > 0
            SelectionAction(
                icon = if (allFavorites) R.drawable.ic_star else R.drawable.ic_star_outline,
                label = if (allFavorites) R.string.library_unfavorite_short else R.string.library_favorite_short,
                enabled = enabled,
            ) { onFavorite(!allFavorites) }
            SelectionAction(R.drawable.ic_tab_folders, R.string.library_move_short, enabled, onMove)
            SelectionAction(R.drawable.ic_sel_all, R.string.select_all, true, onSelectAll)
            SelectionAction(R.drawable.ic_sel_delete, R.string.action_delete, enabled, onDelete)
        }
    }
}

@Composable
private fun SelectionAction(icon: Int, label: Int, enabled: Boolean, onClick: () -> Unit) {
    CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onSurface) {
        Column(
            modifier = Modifier
                .alpha(if (enabled) 1f else 0.4f)
                .clickable(enabled = enabled, onClick = onClick)
                .padding(horizontal = 12.dp, vertical = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Icon(painterResource(icon), contentDescription = null)
            Text(stringResource(label), style = MaterialTheme.typography.labelSmall)
        }
    }
}

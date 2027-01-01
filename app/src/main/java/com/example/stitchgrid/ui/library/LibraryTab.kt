package com.example.stitchgrid.ui.library

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.example.stitchgrid.R

/** The three parts of the library, shown as tabs at the bottom. */
enum class LibraryTab(@StringRes val labelRes: Int, @DrawableRes val iconRes: Int) {
    PATTERNS(R.string.tab_patterns, R.drawable.ic_tab_patterns),
    FOLDERS(R.string.tab_folders, R.drawable.ic_tab_folders),
    PROGRESS(R.string.tab_progress, R.drawable.ic_tab_progress),
    ;

    companion object {
        fun fromName(name: String?): LibraryTab = entries.firstOrNull { it.name == name } ?: PATTERNS
    }
}

@Composable
fun LibraryBottomBar(tab: LibraryTab, onTab: (LibraryTab) -> Unit) {
    NavigationBar {
        LibraryTab.entries.forEach { item ->
            NavigationBarItem(
                selected = item == tab,
                onClick = { onTab(item) },
                icon = { Icon(painterResource(item.iconRes), contentDescription = null) },
                label = { Text(stringResource(item.labelRes)) },
            )
        }
    }
}

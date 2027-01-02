package com.example.stitchgrid.data

import android.content.Context
import com.example.stitchgrid.domain.library.LibraryPrefs
import com.example.stitchgrid.domain.library.LibrarySort

/** Keeps the library's sort order and view in SharedPreferences. */
class SharedPrefsLibraryPrefs(context: Context) : LibraryPrefs {
    private val prefs = context.getSharedPreferences("library", Context.MODE_PRIVATE)

    override fun sort(): LibrarySort = LibrarySort.fromName(prefs.getString(KEY_SORT, null))

    override fun setSort(sort: LibrarySort) {
        prefs.edit().putString(KEY_SORT, sort.name).apply()
    }

    override fun gridView(): Boolean = prefs.getBoolean(KEY_GRID, true)

    override fun setGridView(grid: Boolean) {
        prefs.edit().putBoolean(KEY_GRID, grid).apply()
    }

    override fun emptyFolders(): Set<String> = prefs.getStringSet(KEY_FOLDERS, null)?.toSet().orEmpty()

    override fun setEmptyFolders(folders: Set<String>) {
        prefs.edit().putStringSet(KEY_FOLDERS, folders.toSet()).apply()
    }

    private companion object {
        const val KEY_FOLDERS = "empty_folders"

        const val KEY_SORT = "sort"
        const val KEY_GRID = "grid"
    }
}

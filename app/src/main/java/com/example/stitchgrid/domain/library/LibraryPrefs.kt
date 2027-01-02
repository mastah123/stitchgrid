package com.example.stitchgrid.domain.library

/** How the person likes the library to look. Kept on the device. */
interface LibraryPrefs {
    fun sort(): LibrarySort
    fun setSort(sort: LibrarySort)

    /** True for the grid of cards, false for the compact list. */
    fun gridView(): Boolean
    fun setGridView(grid: Boolean)

    /** Folders made by hand that have no pattern yet (a folder with patterns exists through its patterns). */
    fun emptyFolders(): Set<String> = emptySet()
    fun setEmptyFolders(folders: Set<String>) {}
}

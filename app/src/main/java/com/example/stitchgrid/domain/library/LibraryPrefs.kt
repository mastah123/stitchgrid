package com.example.stitchgrid.domain.library

/** How the person likes the library to look. Kept on the device. */
interface LibraryPrefs {
    fun sort(): LibrarySort
    fun setSort(sort: LibrarySort)

    /** True for the grid of cards, false for the compact list. */
    fun gridView(): Boolean
    fun setGridView(grid: Boolean)
}

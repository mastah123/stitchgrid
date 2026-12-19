package com.zipsync.app

import com.zipsync.app.model.Project
import com.zipsync.app.model.ProjectSort
import org.junit.Assert.assertEquals
import org.junit.Test

class ProjectSortTest {
    private fun p(id: String, name: String, pinned: Boolean = false) = Project(id, name, "u", "master", "/f", pinned = pinned)
    private val list = listOf(p("1", "beta"), p("2", "Alpha"), p("3", "gamma", pinned = true), p("4", "Delta"))

    @Test fun nameIsCaseInsensitiveWithPinnedFirst() {
        assertEquals(listOf("3", "2", "1", "4"), ProjectSort.NAME.apply(list, emptyMap()).map { it.id })
    }

    @Test fun recentPutsLatestOpenedFirstAndNeverOpenedByName() {
        val opened = mapOf("1" to 100L, "4" to 200L)
        assertEquals(listOf("3", "4", "1", "2"), ProjectSort.RECENT.apply(list, opened).map { it.id })
    }

    @Test fun openedTimesRoundTripAndBadTextIsEmpty() {
        val map = mapOf("a" to 5L, "b" to 9L)
        assertEquals(map, ProjectSort.decodeOpened(ProjectSort.encodeOpened(map)))
        assertEquals(emptyMap<String, Long>(), ProjectSort.decodeOpened("oops"))
        assertEquals(ProjectSort.RECENT, ProjectSort.fromName(null))
    }
}

package com.zipsync.app

import com.zipsync.app.model.RepoUrl
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class RepoUrlTest {
    @Test fun parsesCommonForms() {
        listOf(
            "https://github.com/me/app", "https://github.com/me/app.git",
            " https://github.com/me/app/ ", "git@github.com:me/app.git",
        ).forEach { assertEquals(it, "https://github.com/me/app.git", RepoUrl.parse(it)?.cloneUrl) }
    }

    @Test fun rejectsOtherInput() {
        listOf(
            "", "https://gitlab.com/me/app", "http://github.com/me/app",
            "https://github.com/me", "https://token@github.com/me/app", "https://github.com/me/..",
        ).forEach { assertNull(it, RepoUrl.parse(it)) }
    }
}

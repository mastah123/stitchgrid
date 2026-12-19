package com.zipsync.app

import com.zipsync.app.model.Project
import com.zipsync.app.model.ProjectValidator
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class ProjectValidatorTest {
    private val root = "/storage/test"
    private val good = Project("1", "App", "https://github.com/me/app", "master", "$root/code/app")

    private fun check(project: Project, others: List<Project> = emptyList()) =
        ProjectValidator.validate(project, others, root)

    @Test fun acceptsValidProject() = assertNull(check(good))

    @Test fun rejectsBadFields() {
        assertNotNull(check(good.copy(name = " ")))
        assertNotNull(check(good.copy(repoUrl = "nope")))
        assertNotNull(check(good.copy(branch = "a b")))
        assertNotNull(check(good.copy(branch = "a..b")))
    }

    @Test fun rejectsUnsafeFolders() {
        listOf("", root, "/data/other", "$root/Android/data/x", "$root/code/../..")
            .forEach { assertNotNull(it, check(good.copy(folder = it))) }
    }

    @Test fun rejectsOverlappingFolders() {
        listOf("$root/code/app", "$root/code", "$root/code/app/sub")
            .forEach { assertNotNull(it, check(good.copy(id = "2", folder = it), listOf(good))) }
        assertNull(check(good.copy(id = "2", folder = "$root/code/app2"), listOf(good)))
    }
}

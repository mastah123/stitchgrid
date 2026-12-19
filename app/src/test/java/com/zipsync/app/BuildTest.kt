package com.zipsync.app

import com.zipsync.app.build.ArtifactInfo
import com.zipsync.app.build.ArtifactUnpacker
import com.zipsync.app.build.BuildEvaluator
import com.zipsync.app.build.BuildRecord
import com.zipsync.app.build.BuildState
import com.zipsync.app.build.BuildWatcher
import com.zipsync.app.build.ClaudePrompt
import com.zipsync.app.build.JobInfo
import com.zipsync.app.build.LogParser
import com.zipsync.app.build.RunInfo
import com.zipsync.app.github.ActionsParser
import com.zipsync.app.github.ActionsSource
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File
import java.io.IOException

class BuildTest {
    @get:Rule val temp = TemporaryFolder()

    private fun run(status: String, conclusion: String? = null, attempt: Int = 1) =
        RunInfo(1, "Build", status, conclusion, attempt, "")

    private val start = BuildRecord("p", "P", "me", "app", "abcdef123456", 5)

    private inner class Fake(var results: List<List<RunInfo>>) : ActionsSource {
        override fun runs(sha: String) = results.first().also { if (results.size > 1) results = results.drop(1) }
        override fun jobs(runId: Long) = listOf(JobInfo(2, "build", true, "Test"))
        override fun artifacts(runId: Long) = listOf(ArtifactInfo(3, "apk", 10, false))
        override fun downloadLog(jobId: Long, target: File) =
            target.writeText("2026-01-01T00:00:00.0000000Z ok\n2026-01-01T00:00:01.0000000Z e: Main.kt:3 broken\n")
        override fun downloadArtifact(artifactId: Long, target: File) {
            makeZip(target, "app.apk" to "x")
        }
    }

    private fun watch(fake: Fake, wifi: Boolean = true): BuildRecord {
        var time = 0L
        return runBlocking {
            BuildWatcher(fake, temp.root, { wifi }, {}, { time += it }, { time }).watch(start)
        }
    }

    @Test fun combinesRuns() {
        assertEquals(BuildState.WAITING, BuildEvaluator.state(emptyList(), emptyMap()))
        assertEquals(BuildState.RUNNING, BuildEvaluator.state(listOf(run("completed", "failure"), run("queued")), emptyMap()))
        assertEquals(BuildState.FAILED, BuildEvaluator.state(listOf(run("completed", "cancelled")), emptyMap()))
        assertEquals(BuildState.PASSED, BuildEvaluator.state(listOf(run("completed", "skipped")), emptyMap()))
        assertEquals(BuildState.RUNNING, BuildEvaluator.state(listOf(run("completed", "failure")), mapOf("1" to 2)))
    }

    @Test fun downloadsApkAfterSuccess() {
        val result = watch(Fake(listOf(emptyList(), listOf(run("in_progress")), listOf(run("completed", "success")))))
        assertEquals(BuildState.PASSED, result.state)
        assertEquals("app.apk", File(result.apks.single()).name)
    }

    @Test fun waitsForWifi() {
        val result = watch(Fake(listOf(listOf(run("completed", "success")))), wifi = false)
        assertTrue(result.downloadPending)
        assertTrue(result.apks.isEmpty())
    }

    @Test fun explainsFailure() {
        val result = watch(Fake(listOf(listOf(run("completed", "failure")))))
        assertEquals("Test", result.failure?.step)
        assertEquals(listOf("e: Main.kt:3 broken"), result.failure?.errorLines)
        assertTrue("abcdef1" in ClaudePrompt.forFailure(result))
    }

    @Test fun reportsMissingRun() = assertEquals(BuildState.NO_RUN, watch(Fake(listOf(emptyList()))).state)

    @Test fun logFallsBackToTail() = assertEquals(listOf("a", "b"), LogParser.errorLines(sequenceOf("a", "", "b")))

    @Test fun blocksUnsafeArtifactPaths() {
        val zip = makeZip(temp.newFile(), "../evil.apk" to "x")
        assertThrows(IOException::class.java) { ArtifactUnpacker.unpack(zip, temp.newFolder("out")) }
    }

    @Test fun parsesActionsResponses() {
        val runs = ActionsParser.runs("""{"workflow_runs":[{"id":1,"name":"B","status":"queued","conclusion":null,"run_attempt":2,"html_url":"u"}]}""")
        assertEquals(2, runs.single().attempt)
        val jobs = ActionsParser.jobs("""{"jobs":[{"id":2,"name":"j","conclusion":"failure","steps":[{"name":"s","conclusion":"failure"}]}]}""")
        assertEquals("s", jobs.single().failedStep)
    }
}

package com.zipsync.app.build

object BuildEvaluator {
    private val successful = setOf("success", "skipped", "neutral")

    fun failed(run: RunInfo) = run.status == "completed" && run.conclusion !in successful

    /** Combines every workflow run of one commit. A re-run counts only once its new attempt appears. */
    fun state(runs: List<RunInfo>, requiredAttempts: Map<String, Int>): BuildState = when {
        runs.isEmpty() -> BuildState.WAITING
        runs.any { it.status != "completed" || it.attempt < (requiredAttempts[it.id.toString()] ?: 0) } ->
            BuildState.RUNNING
        runs.any(::failed) -> BuildState.FAILED
        else -> BuildState.PASSED
    }
}

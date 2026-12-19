package com.zipsync.app.build

/** How one workflow run is doing, in four plain states. */
enum class RunStatus {
    PASSED, FAILED, RUNNING, WAITING;

    companion object {
        private val failedResults = setOf("failure", "cancelled", "timed_out", "action_required", "startup_failure")

        fun of(status: String, conclusion: String?): RunStatus = when {
            conclusion == "success" -> PASSED
            conclusion in failedResults -> FAILED
            conclusion != null -> WAITING
            status == "in_progress" -> RUNNING
            else -> WAITING
        }
    }
}

package com.zipsync.app.build

import android.content.Context

/** Picks up what the lost connection interrupted, once the connection is back. */
object Recheck {
    /** Restarts builds that stopped because of a connection problem. Other stopped builds stay stopped. */
    fun resumeBuilds(context: Context) {
        BuildHub.records.value.values
            .filter { it.state == BuildState.STOPPED && it.networkStop }
            .forEach {
                BuildHub.put(
                    it.copy(state = BuildState.WAITING, networkStop = false, note = null, startedAt = System.currentTimeMillis()),
                )
                BuildWatchService.start(context, it.projectId)
            }
    }
}

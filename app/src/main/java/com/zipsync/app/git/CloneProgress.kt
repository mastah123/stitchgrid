package com.zipsync.app.git

import org.eclipse.jgit.lib.ProgressMonitor

class CloneProgress(
    private val cancelled: () -> Boolean,
    private val report: (String) -> Unit,
) : ProgressMonitor {
    private var title = ""
    private var total = 0
    private var done = 0
    private var lastPercent = -1

    override fun start(totalTasks: Int) = Unit

    override fun beginTask(title: String, totalWork: Int) {
        this.title = title
        total = totalWork
        done = 0
        lastPercent = -1
        report(title)
    }

    override fun update(completed: Int) {
        done += completed
        if (total <= 0) return
        val percent = (done * 100L / total).toInt()
        if (percent != lastPercent) {
            lastPercent = percent
            report("$title $percent%")
        }
    }

    override fun endTask() = Unit

    override fun isCancelled(): Boolean = cancelled()
}

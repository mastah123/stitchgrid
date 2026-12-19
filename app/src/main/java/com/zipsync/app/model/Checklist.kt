package com.zipsync.app.model

enum class ChecklistTarget { SETTINGS, ADD_PROJECT, NONE }

data class ChecklistItem(val title: String, val text: String, val done: Boolean, val target: ChecklistTarget)

/** The first-use checklist on the Projects screen. It disappears once everything is done. */
object Checklist {
    fun items(
        tokenSaved: Boolean,
        fileAccess: Boolean,
        installApps: Boolean,
        hasProject: Boolean,
        firstImportDone: Boolean,
    ): List<ChecklistItem> = listOf(
        ChecklistItem("Save a GitHub token", "Needed to push and to read builds.", tokenSaved, ChecklistTarget.SETTINGS),
        ChecklistItem("Allow all files access", "Lets ZipSync write into your project folders.", fileAccess, ChecklistTarget.SETTINGS),
        ChecklistItem("Allow installing apps", "Lets ZipSync open the installer for builds.", installApps, ChecklistTarget.SETTINGS),
        ChecklistItem("Add your first project", "Link a GitHub repository.", hasProject, ChecklistTarget.ADD_PROJECT),
        ChecklistItem("Import your first zip", "Share a zip from Claude into a project.", firstImportDone, ChecklistTarget.NONE),
    )

    fun visible(items: List<ChecklistItem>, hidden: Boolean) = !hidden && items.any { !it.done }
}

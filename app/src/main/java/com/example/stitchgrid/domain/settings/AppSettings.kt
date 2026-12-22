package com.example.stitchgrid.domain.settings

import com.example.stitchgrid.domain.CraftType

/** Light, dark, or whatever the phone uses. */
enum class ThemeMode { SYSTEM, LIGHT, DARK }

/** The tool that is active when the editor opens. */
enum class StartTool { NONE, PENCIL, ERASER }

/** Options that are remembered between sessions and apply to the whole app. */
data class AppSettings(
    val showGrid: Boolean = true,
    val showNumbers: Boolean = true,
    val colorStripOpen: Boolean = true,
    val startTool: StartTool = StartTool.NONE,
    val theme: ThemeMode = ThemeMode.SYSTEM,
    val defaultCraft: CraftType = CraftType.CROSS_STITCH,
)

/** Where [AppSettings] are kept. */
interface SettingsStore {
    fun load(): AppSettings

    fun save(settings: AppSettings)
}

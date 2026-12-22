package com.example.stitchgrid.data

import android.content.Context
import com.example.stitchgrid.domain.CraftType
import com.example.stitchgrid.domain.settings.AppSettings
import com.example.stitchgrid.domain.settings.SettingsStore
import com.example.stitchgrid.domain.settings.StartTool
import com.example.stitchgrid.domain.settings.ThemeMode
import com.example.stitchgrid.domain.tracking.enumOrDefault

/** Keeps [AppSettings] in SharedPreferences on the device. */
class SharedPrefsSettingsStore(context: Context) : SettingsStore {
    private val prefs = context.applicationContext.getSharedPreferences("settings", Context.MODE_PRIVATE)

    override fun load(): AppSettings {
        val d = AppSettings()
        return AppSettings(
            showGrid = prefs.getBoolean("show_grid", d.showGrid),
            showNumbers = prefs.getBoolean("show_numbers", d.showNumbers),
            colorStripOpen = prefs.getBoolean("strip_open", d.colorStripOpen),
            startTool = enumOrDefault<StartTool>(prefs.getString("start_tool", null), d.startTool),
            theme = enumOrDefault<ThemeMode>(prefs.getString("theme", null), d.theme),
            defaultCraft = CraftType.fromName(prefs.getString("default_craft", null) ?: d.defaultCraft.name),
        )
    }

    override fun save(settings: AppSettings) {
        prefs.edit()
            .putBoolean("show_grid", settings.showGrid)
            .putBoolean("show_numbers", settings.showNumbers)
            .putBoolean("strip_open", settings.colorStripOpen)
            .putString("start_tool", settings.startTool.name)
            .putString("theme", settings.theme.name)
            .putString("default_craft", settings.defaultCraft.name)
            .apply()
    }
}

package com.example.stitchgrid.data

import android.content.Context
import com.example.stitchgrid.domain.export.ExportPreset
import com.example.stitchgrid.domain.export.ExportPresetStore
import com.example.stitchgrid.domain.export.ExportPresets

/** Keeps the export presets in SharedPreferences. Stays on the device. */
class SharedPrefsExportPresets(context: Context) : ExportPresetStore {
    private val prefs = context.applicationContext.getSharedPreferences("stitchgrid_export", Context.MODE_PRIVATE)

    override fun load(): List<ExportPreset> = ExportPresets.decode(prefs.getString(KEY, null))

    override fun save(presets: List<ExportPreset>) {
        prefs.edit().putString(KEY, ExportPresets.encode(presets)).apply()
    }

    private companion object {
        const val KEY = "presets"
    }
}

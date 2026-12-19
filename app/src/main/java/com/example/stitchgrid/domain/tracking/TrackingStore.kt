package com.example.stitchgrid.domain.tracking

/** Remembers tracker settings and, per pattern, where the person stopped. */
interface TrackingStore {
    fun loadSettings(): TrackingSettings

    fun saveSettings(settings: TrackingSettings)

    fun loadPosition(patternId: Long): TrackPosition?

    fun savePosition(patternId: Long, position: TrackPosition)

    fun clearPosition(patternId: Long)
}

/** The enum value called [name], or [default] when [name] is null or no longer exists. */
inline fun <reified T : Enum<T>> enumOrDefault(name: String?, default: T): T =
    enumValues<T>().firstOrNull { it.name == name } ?: default

package com.example.stitchgrid.data

import com.example.stitchgrid.domain.settings.AppSettings
import com.example.stitchgrid.domain.settings.SettingsStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Holds the current [AppSettings] so screens see a change at once, and saves every change. */
class SettingsRepository(private val store: SettingsStore) {
    private val _settings = MutableStateFlow(store.load())
    val settings: StateFlow<AppSettings> = _settings.asStateFlow()

    fun update(change: (AppSettings) -> AppSettings) {
        val next = change(_settings.value)
        _settings.value = next
        store.save(next)
    }
}

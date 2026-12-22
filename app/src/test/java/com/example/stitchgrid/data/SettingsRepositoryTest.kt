package com.example.stitchgrid.data

import com.example.stitchgrid.domain.settings.AppSettings
import com.example.stitchgrid.domain.settings.SettingsStore
import com.example.stitchgrid.domain.settings.ThemeMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class SettingsRepositoryTest {
    private class FakeStore(var saved: AppSettings = AppSettings()) : SettingsStore {
        override fun load() = saved

        override fun save(settings: AppSettings) {
            saved = settings
        }
    }

    @Test
    fun `starts from the stored settings`() {
        val repo = SettingsRepository(FakeStore(AppSettings(showGrid = false)))
        assertFalse(repo.settings.value.showGrid)
    }

    @Test
    fun `an update is published and stored`() {
        val store = FakeStore()
        val repo = SettingsRepository(store)
        repo.update { it.copy(theme = ThemeMode.DARK) }
        assertEquals(ThemeMode.DARK, repo.settings.value.theme)
        assertEquals(ThemeMode.DARK, store.saved.theme)
    }
}

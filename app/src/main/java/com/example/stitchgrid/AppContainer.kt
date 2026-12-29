package com.example.stitchgrid

import android.content.Context
import androidx.room.Room
import com.example.stitchgrid.data.ImageFileLoader
import com.example.stitchgrid.data.ReferenceImageStore
import com.example.stitchgrid.data.PatternRepository
import com.example.stitchgrid.data.SharedPrefsBackupStore
import com.example.stitchgrid.data.SharedPrefsLibraryPrefs
import com.example.stitchgrid.domain.library.LibraryPrefs
import com.example.stitchgrid.data.backup.BackupService
import com.example.stitchgrid.data.export.PatternExporter
import com.example.stitchgrid.domain.backup.BackupStore
import com.example.stitchgrid.ui.library.ThumbnailLoader
import com.example.stitchgrid.data.SettingsRepository
import com.example.stitchgrid.data.SharedPrefsSettingsStore
import com.example.stitchgrid.data.SharedPrefsExportPresets
import com.example.stitchgrid.data.SharedPrefsTrackingStore
import com.example.stitchgrid.data.SharedPrefsViewStateStore
import com.example.stitchgrid.domain.ViewStateStore
import com.example.stitchgrid.domain.export.ExportPresetStore
import com.example.stitchgrid.ui.grid.editorViewKey
import com.example.stitchgrid.ui.grid.previewViewKey
import com.example.stitchgrid.ui.grid.trackViewKey
import com.example.stitchgrid.data.ThreadPalettes
import com.example.stitchgrid.domain.tracking.TrackingStore
import com.example.stitchgrid.data.db.Migrations
import com.example.stitchgrid.data.db.StitchGridDatabase

/** Creates and holds the app-wide objects. Kept simple on purpose, no DI framework. */
class AppContainer(context: Context) {
    private val database: StitchGridDatabase = Room.databaseBuilder(
        context.applicationContext,
        StitchGridDatabase::class.java,
        StitchGridDatabase.NAME,
    ).addMigrations(Migrations.MIGRATION_1_2, Migrations.MIGRATION_2_3, Migrations.MIGRATION_3_4, Migrations.MIGRATION_4_5, Migrations.MIGRATION_5_6, Migrations.MIGRATION_6_7)
        .build()

    val trackingStore: TrackingStore = SharedPrefsTrackingStore(context.applicationContext)


    val exportPresets: ExportPresetStore = SharedPrefsExportPresets(context.applicationContext)

    val viewStates: ViewStateStore = SharedPrefsViewStateStore(context.applicationContext)

    val imageLoader: ImageFileLoader = ImageFileLoader(context.applicationContext)

    val referenceStore: ReferenceImageStore = ReferenceImageStore(context.applicationContext, imageLoader)

    val patternRepository: PatternRepository = PatternRepository(
        dao = database.patternDao(),
        onDeleted = { id ->
            trackingStore.clearPosition(id)
            referenceStore.delete(id)
            viewStates.clear(trackViewKey(id))
            viewStates.clear(editorViewKey(id))
            viewStates.clear(previewViewKey(id))
        },
    )

    val threadPalettes: ThreadPalettes = ThreadPalettes(context.applicationContext)


    val thumbnailLoader: ThumbnailLoader = ThumbnailLoader(patternRepository, java.io.File(context.applicationContext.cacheDir, "thumbnails"))

    val backupStore: BackupStore = SharedPrefsBackupStore(context.applicationContext)

    val settings: SettingsRepository = SettingsRepository(SharedPrefsSettingsStore(context.applicationContext))

    val libraryPrefs: LibraryPrefs = SharedPrefsLibraryPrefs(context.applicationContext)

    val patternExporter: PatternExporter = PatternExporter(context.applicationContext)

    val backupService: BackupService = BackupService(context.applicationContext, patternRepository, backupStore)
}

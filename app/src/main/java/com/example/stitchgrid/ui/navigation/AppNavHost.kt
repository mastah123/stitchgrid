package com.example.stitchgrid.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.stitchgrid.AppContainer
import com.example.stitchgrid.R
import com.example.stitchgrid.ui.details.PatternDetailsScreen
import com.example.stitchgrid.ui.grid.editorViewKey
import com.example.stitchgrid.ui.grid.previewViewKey
import com.example.stitchgrid.ui.grid.trackViewKey
import com.example.stitchgrid.ui.editor.EditorScreen
import com.example.stitchgrid.ui.editor.EditorViewModel
import com.example.stitchgrid.ui.details.PatternDetailsViewModel
import com.example.stitchgrid.ui.backup.BackupScreen
import com.example.stitchgrid.ui.backup.BackupViewModel
import com.example.stitchgrid.ui.export.ExportScreen
import com.example.stitchgrid.ui.export.ExportViewModel
import com.example.stitchgrid.ui.importer.ImportScreen
import com.example.stitchgrid.ui.privacy.PrivacyScreen
import com.example.stitchgrid.ui.importer.ImportMode
import com.example.stitchgrid.ui.preview.PreviewScreen
import com.example.stitchgrid.ui.preview.PreviewViewModel
import com.example.stitchgrid.ui.importer.ImportViewModel
import com.example.stitchgrid.ui.library.LibraryScreen
import com.example.stitchgrid.ui.library.LibraryViewModel
import com.example.stitchgrid.ui.settings.SettingsScreen
import com.example.stitchgrid.ui.settings.SettingsViewModel
import com.example.stitchgrid.ui.simpleFactory
import com.example.stitchgrid.ui.track.TrackScreen
import com.example.stitchgrid.ui.track.TrackViewModel

private object Routes {
    const val LIBRARY = "library"
    const val ARG_MODE = "mode"
    const val IMPORT = "import/{$ARG_MODE}"
    const val BACKUP = "backup"
    const val PRIVACY = "privacy"
    const val SETTINGS = "settings"
    const val ARG_ID = "id"
    const val EXPORT = "export/{$ARG_ID}"
    const val DETAILS = "details/{$ARG_ID}"
    const val PREVIEW = "preview/{$ARG_ID}"
    const val EDITOR = "editor/{$ARG_ID}"
    const val TRACK = "track/{$ARG_ID}"

    fun import(mode: ImportMode) = "import/${mode.name}"

    fun details(id: Long) = "details/$id"

    fun preview(id: Long) = "preview/$id"

    fun editor(id: Long) = "editor/$id"

    fun track(id: Long) = "track/$id"

    fun export(id: Long) = "export/$id"
}

@Composable
fun AppNavHost(container: AppContainer) {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = Routes.LIBRARY) {
        composable(Routes.LIBRARY) {
            val viewModel: LibraryViewModel = viewModel(
                factory = simpleFactory { LibraryViewModel(
                        container.patternRepository,
                        container.backupStore,
                        prefs = container.libraryPrefs,
                        backupService = container.backupService,
                    ) },
            )
            LibraryScreen(
                viewModel = viewModel,
                onOpenPattern = { id -> navController.navigate(Routes.editor(id)) },
                onOpenDetails = { id -> navController.navigate(Routes.details(id)) },
                onOpenPreview = { id -> navController.navigate(Routes.preview(id)) },
                onOpenTracker = { id -> navController.navigate(Routes.track(id)) },
                onImportImage = { mode -> navController.navigate(Routes.import(mode)) },
                onExport = { id -> navController.navigate(Routes.export(id)) },
                onOpenBackup = { navController.navigate(Routes.BACKUP) },
                onOpenPrivacy = { navController.navigate(Routes.PRIVACY) },
                onOpenSettings = { navController.navigate(Routes.SETTINGS) },
                defaultCraft = container.settings.settings.value.defaultCraft,
                loadThumbnail = container.thumbnailLoader::load,
            )
        }
        composable(
            route = Routes.EDITOR,
            arguments = listOf(navArgument(Routes.ARG_ID) { type = NavType.LongType }),
        ) { entry ->
            val patternId = entry.arguments?.getLong(Routes.ARG_ID) ?: return@composable
            val viewModel: EditorViewModel = viewModel(
                factory = simpleFactory {
                    EditorViewModel(container.patternRepository, container.threadPalettes, patternId, container.referenceStore, container.settings.settings.value)
                },
            )
            EditorScreen(
                viewModel = viewModel,
                viewStore = container.viewStates,
                viewKey = editorViewKey(patternId),
                onBack = { navController.popBackStack() },
                onOpenTracker = { navController.navigate(Routes.track(patternId)) },
                onOpenExport = { navController.navigate(Routes.export(patternId)) },
            )
        }
        composable(Routes.SETTINGS) {
            val viewModel: SettingsViewModel = viewModel(
                factory = simpleFactory {
                    SettingsViewModel(container.settings, container.trackingStore, container.backupStore)
                },
            )
            SettingsScreen(viewModel = viewModel, onBack = { navController.popBackStack() })
        }
        composable(Routes.PRIVACY) {
            PrivacyScreen(onBack = { navController.popBackStack() })
        }
        composable(Routes.BACKUP) {
            val viewModel: BackupViewModel = viewModel(
                factory = simpleFactory { BackupViewModel(container.backupService, container.backupStore) },
            )
            BackupScreen(viewModel = viewModel, onBack = { navController.popBackStack() })
        }
        composable(
            route = Routes.EXPORT,
            arguments = listOf(navArgument(Routes.ARG_ID) { type = NavType.LongType }),
        ) { entry ->
            val patternId = entry.arguments?.getLong(Routes.ARG_ID) ?: return@composable
            val viewModel: ExportViewModel = viewModel(
                factory = simpleFactory {
                    ExportViewModel(
                        container.patternRepository,
                        container.patternExporter,
                        container.backupService,
                        container.exportPresets,
                        patternId,
                    )
                },
            )
            ExportScreen(viewModel = viewModel, onBack = { navController.popBackStack() })
        }
        composable(
            route = Routes.IMPORT,
            arguments = listOf(navArgument(Routes.ARG_MODE) { type = NavType.StringType }),
        ) { entry ->
            val mode = entry.arguments?.getString(Routes.ARG_MODE)
                ?.let { name -> ImportMode.entries.firstOrNull { it.name == name } }
                ?: ImportMode.NORMAL
            val defaultName = stringResource(R.string.import_default_name)
            val viewModel: ImportViewModel = viewModel(
                factory = simpleFactory {
                    ImportViewModel(container.patternRepository, container.threadPalettes, container.imageLoader, defaultName, mode)
                },
            )
            ImportScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
                onCreated = { created ->
                    navController.navigate(Routes.track(created.id)) { popUpTo(Routes.LIBRARY) }
                },
            )
        }
        composable(
            route = Routes.TRACK,
            arguments = listOf(navArgument(Routes.ARG_ID) { type = NavType.LongType }),
        ) { entry ->
            val patternId = entry.arguments?.getLong(Routes.ARG_ID) ?: return@composable
            val viewModel: TrackViewModel = viewModel(
                factory = simpleFactory {
                    TrackViewModel(container.patternRepository, container.trackingStore, patternId)
                },
            )
            TrackScreen(
                viewModel = viewModel,
                viewStore = container.viewStates,
                viewKey = trackViewKey(patternId),
                onBack = { navController.popBackStack() },
                onEdit = {
                    navController.navigate(Routes.editor(patternId)) { popUpTo(Routes.LIBRARY) }
                },
                onPreview = { navController.navigate(Routes.preview(patternId)) },
                onExport = { navController.navigate(Routes.export(patternId)) },
                onDetails = { navController.navigate(Routes.details(patternId)) },
            )
        }
        composable(
            route = Routes.PREVIEW,
            arguments = listOf(navArgument(Routes.ARG_ID) { type = NavType.LongType }),
        ) { entry ->
            val patternId = entry.arguments?.getLong(Routes.ARG_ID) ?: return@composable
            val viewModel: PreviewViewModel = viewModel(
                factory = simpleFactory { PreviewViewModel(container.patternRepository, patternId) },
            )
            PreviewScreen(
                viewModel = viewModel,
                viewStore = container.viewStates,
                viewKey = previewViewKey(patternId),
                onBack = { navController.popBackStack() },
            )
        }
        composable(
            route = Routes.DETAILS,
            arguments = listOf(navArgument(Routes.ARG_ID) { type = NavType.LongType }),
        ) { entry ->
            val patternId = entry.arguments?.getLong(Routes.ARG_ID) ?: return@composable
            val viewModel: PatternDetailsViewModel = viewModel(
                factory = simpleFactory {
                    PatternDetailsViewModel(container.patternRepository, patternId)
                },
            )
            PatternDetailsScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
            )
        }
    }
}

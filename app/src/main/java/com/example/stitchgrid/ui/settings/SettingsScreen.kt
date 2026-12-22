package com.example.stitchgrid.ui.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.stitchgrid.R
import com.example.stitchgrid.domain.CraftType
import com.example.stitchgrid.domain.settings.StartTool
import com.example.stitchgrid.domain.settings.ThemeMode
import com.example.stitchgrid.domain.tracking.ReadingDirection
import com.example.stitchgrid.ui.AppTopBar
import com.example.stitchgrid.ui.labelRes
import com.example.stitchgrid.ui.track.GoalDialog

/** App options in groups: editor, tracker and app. Every change is saved at once. */
@Composable
fun SettingsScreen(viewModel: SettingsViewModel, onBack: () -> Unit) {
    val ui by viewModel.state.collectAsStateWithLifecycle()
    var showGoal by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            AppTopBar(
                title = { Text(stringResource(R.string.settings_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.action_back))
                    }
                },
            )
        },
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState())) {
            SectionTitle(stringResource(R.string.settings_editor))
            SwitchRow(stringResource(R.string.settings_show_grid), ui.app.showGrid) { v -> viewModel.updateApp { it.copy(showGrid = v) } }
            SwitchRow(stringResource(R.string.settings_show_numbers), ui.app.showNumbers) { v -> viewModel.updateApp { it.copy(showNumbers = v) } }
            SwitchRow(stringResource(R.string.settings_strip_open), ui.app.colorStripOpen) { v -> viewModel.updateApp { it.copy(colorStripOpen = v) } }
            ChoiceRow(
                title = stringResource(R.string.settings_start_tool),
                options = listOf(
                    StartTool.NONE to stringResource(R.string.settings_tool_none),
                    StartTool.PENCIL to stringResource(R.string.tool_pencil),
                    StartTool.ERASER to stringResource(R.string.tool_eraser),
                ),
                selected = ui.app.startTool,
            ) { v -> viewModel.updateApp { it.copy(startTool = v) } }

            HorizontalDivider()
            SectionTitle(stringResource(R.string.settings_tracker))
            SwitchRow(stringResource(R.string.settings_keep_awake), ui.tracking.keepScreenOn) { v -> viewModel.updateTracking { it.copy(keepScreenOn = v) } }
            SwitchRow(stringResource(R.string.settings_dim_done), ui.tracking.dimDone) { v -> viewModel.updateTracking { it.copy(dimDone = v) } }
            ChoiceRow(
                title = stringResource(R.string.settings_direction),
                options = listOf(
                    ReadingDirection.LEFT_TO_RIGHT to stringResource(R.string.direction_left_to_right),
                    ReadingDirection.RIGHT_TO_LEFT to stringResource(R.string.direction_right_to_left),
                    ReadingDirection.ALTERNATING to stringResource(R.string.direction_alternating),
                ),
                selected = ui.tracking.direction,
                onSelect = viewModel::setDirection,
            )
            ValueRow(
                title = stringResource(R.string.goal_title),
                value = if (ui.dailyGoal > 0) ui.dailyGoal.toString() else stringResource(R.string.settings_goal_off),
            ) { showGoal = true }

            HorizontalDivider()
            SectionTitle(stringResource(R.string.settings_app))
            ChoiceRow(
                title = stringResource(R.string.settings_theme),
                options = listOf(
                    ThemeMode.SYSTEM to stringResource(R.string.settings_theme_system),
                    ThemeMode.LIGHT to stringResource(R.string.settings_theme_light),
                    ThemeMode.DARK to stringResource(R.string.settings_theme_dark),
                ),
                selected = ui.app.theme,
            ) { v -> viewModel.updateApp { it.copy(theme = v) } }
            ChoiceRow(
                title = stringResource(R.string.settings_default_craft),
                options = CraftType.entries.map { it to stringResource(it.labelRes()) },
                selected = ui.app.defaultCraft,
            ) { v -> viewModel.updateApp { it.copy(defaultCraft = v) } }
            ChoiceRow(
                title = stringResource(R.string.reminder_title),
                options = listOf(
                    0 to stringResource(R.string.reminder_off),
                    7 to stringResource(R.string.reminder_weekly),
                    30 to stringResource(R.string.reminder_monthly),
                ),
                selected = ui.reminderDays,
                onSelect = viewModel::setReminderDays,
            )
        }
    }
    if (showGoal) {
        GoalDialog(
            initial = ui.dailyGoal,
            onDismiss = { showGoal = false },
            onSave = {
                showGoal = false
                viewModel.setDailyGoal(it)
            },
        )
    }
}

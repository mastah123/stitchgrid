package com.zipsync.app.ui.build

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Warning
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.zipsync.app.build.BuildRecord
import com.zipsync.app.build.BuildState

enum class ProjectStatus(val color: Color, val description: String, val label: String, val icon: ImageVector) {
    BUILDING(Color(0xFF3B82F6), "building", "Building", Icons.Default.Refresh),
    FAILED(Color(0xFFD64545), "build failed", "Build failed", Icons.Default.Warning),
    UNCOMMITTED(Color(0xFFE0A100), "uncommitted changes", "Uncommitted changes", Icons.Default.Info),
    PASSED(Color(0xFF2E9E44), "build passed", "Build passed", Icons.Default.CheckCircle);

    companion object {
        fun of(record: BuildRecord?, uncommitted: Boolean): ProjectStatus? = when {
            record?.state?.active == true -> BUILDING
            record?.state == BuildState.FAILED -> FAILED
            uncommitted -> UNCOMMITTED
            record?.state == BuildState.PASSED -> PASSED
            else -> null
        }
    }
}

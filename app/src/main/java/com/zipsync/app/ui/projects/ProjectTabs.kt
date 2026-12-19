package com.zipsync.app.ui.projects

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.key
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.zIndex
import kotlin.math.abs
import kotlin.math.roundToInt
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Build
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.zipsync.app.model.Project
import com.zipsync.app.ui.build.ProjectStatus

/**
 * Open projects as tabs, in the style of a code editor: a status icon and the name, with a line under
 * the active tab exactly as wide as its icon and name. Tapping the active tab again opens its menu; a long press picks a tab up to drag it into a new place.
 */
@Composable
fun ProjectTabs(
    open: List<Project>,
    activeId: String?,
    status: (String) -> ProjectStatus?,
    canEdit: (String) -> Boolean,
    onSelect: (String) -> Unit,
    onMove: (String, Int) -> Boolean,
    onAction: (Project, TabAction) -> Unit,
) {
    val selected = open.indexOfFirst { it.id == activeId }.coerceAtLeast(0)
    var menuFor by remember { mutableStateOf<String?>(null) }
    var dragging by remember { mutableStateOf<String?>(null) }
    var dragX by remember { mutableFloatStateOf(0f) }
    val widths = remember { mutableMapOf<String, Int>() }
    val haptics = LocalHapticFeedback.current
    // The drag handler lives across swaps, so it must always read the latest list and callback.
    val latestOpen by rememberUpdatedState(open)
    val latestMove by rememberUpdatedState(onMove)
    Column(Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 8.dp)) {
            open.forEachIndexed { index, project ->
                val isActive = index == selected
                val isDragging = dragging == project.id
                key(project.id) {
                    Box(
                        Modifier
                            .onSizeChanged { widths[project.id] = it.width }
                            .zIndex(if (isDragging) 1f else 0f)
                            .offset { IntOffset(if (isDragging) dragX.roundToInt() else 0, 0) }
                            .alpha(if (isDragging) 0.85f else 1f)
                            .pointerInput(project.id) {
                                detectDragGesturesAfterLongPress(
                                    onDragStart = {
                                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                        menuFor = null
                                        dragging = project.id
                                        dragX = 0f
                                    },
                                    onDragEnd = { dragging = null; dragX = 0f },
                                    onDragCancel = { dragging = null; dragX = 0f },
                                    onDrag = { change, amount ->
                                        change.consume()
                                        dragX += amount.x
                                        // Swap with a neighbour once the tab is dragged over half of it.
                                        val order = latestOpen.map { it.id }
                                        val at = order.indexOf(project.id)
                                        val next = order.getOrNull(at + if (dragX > 0) 1 else -1)
                                        val width = next?.let { widths[it] } ?: 0
                                        if (next != null && abs(dragX) > width / 2f && latestMove(project.id, if (dragX > 0) 1 else -1)) {
                                            dragX -= if (dragX > 0) width else -width
                                        }
                                    },
                                )
                            },
                    ) {
                        ProjectTab(
                            name = project.name,
                            status = status(project.id),
                            active = isActive,
                            onClick = { if (isActive) menuFor = project.id else onSelect(project.id) },
                        )
                        TabMenu(
                            expanded = menuFor == project.id && isActive,
                            project = project,
                            canEdit = canEdit(project.id),
                            onDismiss = { menuFor = null },
                            onAction = { onAction(project, it) },
                        )
                    }
                }
            }
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
    }
}

@Composable
private fun ProjectTab(name: String, status: ProjectStatus?, active: Boolean, onClick: () -> Unit) {
    val primary = MaterialTheme.colorScheme.primary
    val content = if (active) primary else MaterialTheme.colorScheme.onSurfaceVariant
    Column(Modifier.width(IntrinsicSize.Max).clickable(role = Role.Tab, onClick = onClick).padding(horizontal = 4.dp)) {
        Row(
            Modifier.padding(horizontal = 8.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                status?.icon ?: Icons.Default.Build,
                contentDescription = status?.description,
                tint = status?.color ?: content,
                modifier = Modifier.size(20.dp),
            )
            Text(name, color = content, maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.titleSmall)
            if (active) Icon(Icons.Default.ArrowDropDown, contentDescription = "Tab menu", tint = content, modifier = Modifier.size(20.dp))
        }
        Box(Modifier.fillMaxWidth().height(3.dp).background(if (active) primary else androidx.compose.ui.graphics.Color.Transparent))
    }
}

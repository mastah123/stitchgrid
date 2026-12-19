package com.zipsync.app.ui.importzip

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.zipsync.app.git.ChangePlan
import com.zipsync.app.git.ChangeType
import com.zipsync.app.git.FileChange
import com.zipsync.app.ui.common.DiffColors

private fun ChangeType.color(): Color = when (this) {
    ChangeType.ADDED -> DiffColors.Added
    ChangeType.CHANGED -> DiffColors.Changed
    ChangeType.DELETED -> DiffColors.Removed
}

private fun ChangeType.label(): String = when (this) {
    ChangeType.ADDED -> "Added"
    ChangeType.CHANGED -> "Changed"
    ChangeType.DELETED -> "Deleted"
}

/** One changed file, as compact as a history row: a colored label, the path and the line counts. Tap for the diff. */
@Composable
fun ChangeRow(change: FileChange, onClick: () -> Unit) {
    val color = change.type.color()
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.surfaceContainer,
    ) {
        Row(
            Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(shape = MaterialTheme.shapes.extraSmall, color = color.copy(alpha = 0.18f)) {
                Text(
                    change.type.label(),
                    Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = color,
                )
            }
            Text(
                change.path,
                Modifier.weight(1f),
                style = MaterialTheme.typography.bodySmall,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text("+${change.linesAdded}", style = MaterialTheme.typography.labelMedium, color = DiffColors.Added)
            Text("−${change.linesRemoved}", style = MaterialTheme.typography.labelMedium, color = DiffColors.Removed)
        }
    }
}

/** "1 added, 13 changed, 1 deleted · +180 −120 lines", with each part in its own color. */
fun ChangePlan.coloredSummary(): AnnotatedString = buildAnnotatedString {
    fun part(text: String, color: Color) = withStyle(SpanStyle(color = color, fontWeight = FontWeight.SemiBold)) { append(text) }
    part("${count(ChangeType.ADDED)} added", DiffColors.Added)
    append(", ")
    part("${count(ChangeType.CHANGED)} changed", DiffColors.Changed)
    append(", ")
    part("${count(ChangeType.DELETED)} deleted", DiffColors.Removed)
    append(" · ")
    part("+${changes.sumOf { it.linesAdded }}", DiffColors.Added)
    append(" ")
    part("−${changes.sumOf { it.linesRemoved }}", DiffColors.Removed)
    append(" lines")
}

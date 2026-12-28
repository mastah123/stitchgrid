package com.example.stitchgrid.ui.editor

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.ui.res.stringResource
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.unit.dp
import com.example.stitchgrid.R
import com.example.stitchgrid.domain.export.KnotArrowShape
import com.example.stitchgrid.domain.export.KnotKind

/** One of the four knot arrows, drawn in the current content color. */
@Composable
internal fun ArrowIcon(kind: KnotKind) {
    val ink = LocalContentColor.current
    Canvas(modifier = Modifier.size(32.dp)) {
        for (l in KnotArrowShape.lines(kind, true)) {
            drawLine(
                ink,
                Offset(size.width / 2 + l[0] * size.width, size.height / 2 + l[1] * size.height),
                Offset(size.width / 2 + l[2] * size.width, size.height / 2 + l[3] * size.height),
                strokeWidth = 2.5.dp.toPx(),
                cap = StrokeCap.Round,
            )
        }
    }
}

/** The name of a knot type, for screen readers. */
internal fun KnotKind.labelRes(): Int = when (this) {
    KnotKind.F -> R.string.knot_forward
    KnotKind.B -> R.string.knot_backward
    KnotKind.FB -> R.string.knot_forward_backward
    KnotKind.BF -> R.string.knot_backward_forward
}

/** The four arrows in a horizontal pill above the bar, like the options of a tool. */
@Composable
internal fun BraceletArrows(selected: KnotKind?, onSelect: (KnotKind) -> Unit, modifier: Modifier = Modifier) {
    if (selected == null) return
    androidx.compose.foundation.layout.Box(modifier = modifier) {
        Pill {
            for (kind in KnotKind.entries) {
                PillOption(
                    label = stringResource(kind.labelRes()),
                    selected = kind == selected,
                    onClick = { onSelect(kind) },
                    icon = { ArrowIcon(kind) },
                    iconSize = 32.dp,
                    showLabel = false,
                )
            }
        }
    }
}

package com.zipsync.app.ui.common

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/** An arrow pointing up and to the right ("open on GitHub"), drawn with a heavier stroke than the stock icons. */
val ArrowUpRightThick: ImageVector = ImageVector.Builder(
    name = "ArrowUpRightThick",
    defaultWidth = 24.dp,
    defaultHeight = 24.dp,
    viewportWidth = 24f,
    viewportHeight = 24f,
).apply {
    path(
        stroke = SolidColor(Color.Black),
        strokeLineWidth = 3.2f,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round,
    ) {
        moveTo(6.5f, 17.5f)
        lineTo(17f, 7f)
        moveTo(8.5f, 6.5f)
        lineTo(17.5f, 6.5f)
        lineTo(17.5f, 15.5f)
    }
}.build()

private fun icon(name: String, build: ImageVector.Builder.() -> Unit): ImageVector =
    ImageVector.Builder(name, 24.dp, 24.dp, 24f, 24f).apply(build).build()

/** A sun for the theme button: shown in dark mode, tapping it switches to light. */
val SunIcon: ImageVector = icon("Sun") {
    addPath(
        pathData = addPathNodes(
            "M12,2L12,4 M12,20L12,22 M2,12L4,12 M20,12L22,12 M4.9,4.9L6.3,6.3 M17.7,17.7L19.1,19.1 " +
                "M4.9,19.1L6.3,17.7 M17.7,6.3L19.1,4.9 M16,12A4,4 0 1,1 8,12A4,4 0 1,1 16,12",
        ),
        stroke = SolidColor(Color.Black),
        strokeLineWidth = 2.2f,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round,
    )
}

/** A moon for the theme button: shown in light mode, tapping it switches to dark. */
val MoonIcon: ImageVector = icon("Moon") {
    addPath(
        pathData = addPathNodes(
            "M12,3c-4.97,0 -9,4.03 -9,9s4.03,9 9,9 9,-4.03 9,-9c0,-0.46 -0.04,-0.92 -0.1,-1.36 " +
                "-0.98,1.37 -2.58,2.26 -4.4,2.26 -2.98,0 -5.4,-2.42 -5.4,-5.4 0,-1.81 0.89,-3.42 2.26,-4.4 " +
                "-0.44,-0.06 -0.9,-0.1 -1.36,-0.1z",
        ),
        fill = SolidColor(Color.Black),
    )
}

/** An arrow pointing down onto a line ("pull the latest"), drawn with a heavier stroke. */
val ArrowDownThick: ImageVector = icon("ArrowDownThick") {
    addPath(
        pathData = addPathNodes("M12,4 L12,15 M6.5,10 L12,15.5 L17.5,10 M5,20 L19,20"),
        stroke = SolidColor(Color.Black),
        strokeLineWidth = 2.6f,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round,
    )
}

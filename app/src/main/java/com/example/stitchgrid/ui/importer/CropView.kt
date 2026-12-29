package com.example.stitchgrid.ui.importer

import android.graphics.Bitmap
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.example.stitchgrid.R
import com.example.stitchgrid.domain.imaging.CropDrag
import com.example.stitchgrid.domain.imaging.CropHandle
import com.example.stitchgrid.domain.imaging.CropRect
import com.example.stitchgrid.domain.imaging.RgbaImage
import kotlin.math.min
import kotlin.math.roundToInt

private const val PADDING_DP = 24f
private const val GRAB_DP = 40f
private const val HANDLE_DP = 8f

/**
 * The picture, fitted to the space it is given, with a frame around the part to use. Drag a
 * corner or the bar in the middle of a side to resize the frame, or drag inside it to move it.
 */
@Composable
fun CropView(
    image: RgbaImage,
    crop: CropRect,
    onCrop: (CropRect) -> Unit,
    modifier: Modifier = Modifier,
) {
    val bitmap = remember(image) {
        Bitmap.createBitmap(image.pixels, image.width, image.height, Bitmap.Config.ARGB_8888).asImageBitmap()
    }
    var drag by remember { mutableStateOf<CropRect?>(null) }
    val shown = drag ?: crop
    val latestCrop by rememberUpdatedState(crop)
    val description = stringResource(R.string.import_crop_description, image.width, image.height)

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .semantics { contentDescription = description }
            .pointerInput(image) {
                val pad = PADDING_DP * density
                fun scale() = min((size.width - 2 * pad) / image.width, (size.height - 2 * pad) / image.height)
                fun originX() = (size.width - image.width * scale()) / 2f
                fun originY() = (size.height - image.height * scale()) / 2f
                var handle: CropHandle? = null
                var start = latestCrop
                var from = Offset.Zero
                detectDragGestures(
                    onDragStart = { p ->
                        start = latestCrop
                        from = p
                        val s = scale()
                        handle = CropDrag.hit(
                            start,
                            (p.x - originX()) / s.toDouble(),
                            (p.y - originY()) / s.toDouble(),
                            GRAB_DP * density / s.toDouble(),
                        )
                    },
                    onDrag = { change, _ ->
                        val h = handle ?: return@detectDragGestures
                        change.consume()
                        val s = scale()
                        val dx = ((change.position.x - from.x) / s).roundToInt()
                        val dy = ((change.position.y - from.y) / s).roundToInt()
                        drag = CropDrag.apply(h, start, dx, dy, image.width, image.height)
                    },
                    onDragEnd = {
                        drag?.let(onCrop)
                        drag = null
                        handle = null
                    },
                    onDragCancel = {
                        drag = null
                        handle = null
                    },
                )
            },
    ) {
        val pad = PADDING_DP * density
        val scale = min((size.width - 2 * pad) / image.width, (size.height - 2 * pad) / image.height)
        val ox = (size.width - image.width * scale) / 2f
        val oy = (size.height - image.height * scale) / 2f
        drawImage(
            bitmap,
            dstSize = IntSize((image.width * scale).roundToInt(), (image.height * scale).roundToInt()),
            dstOffset = IntOffset(ox.roundToInt(), oy.roundToInt()),
        )
        val left = ox + shown.x * scale
        val top = oy + shown.y * scale
        val w = shown.width * scale
        val h = shown.height * scale
        val shade = Color.Black.copy(alpha = 0.55f)
        val picW = image.width * scale
        val picH = image.height * scale
        // Dim everything outside the chosen part.
        drawRect(shade, Offset(ox, oy), Size(picW, top - oy))
        drawRect(shade, Offset(ox, top + h), Size(picW, oy + picH - top - h))
        drawRect(shade, Offset(ox, top), Size(left - ox, h))
        drawRect(shade, Offset(left + w, top), Size(ox + picW - left - w, h))
        drawRect(Color.White, Offset(left, top), Size(w, h), style = Stroke(width = 3f))
        val r = HANDLE_DP * density
        for (corner in listOf(Offset(left, top), Offset(left + w, top), Offset(left, top + h), Offset(left + w, top + h))) {
            drawCircle(Color.White, r, corner)
        }
        // Edge handles: a short bar in the middle of each side.
        val bar = r * 1.6f
        val thick = r * 0.6f
        val midX = left + w / 2f
        val midY = top + h / 2f
        drawRoundRect(Color.White, Offset(midX - bar, top - thick), Size(2 * bar, 2 * thick), CornerRadius(thick))
        drawRoundRect(Color.White, Offset(midX - bar, top + h - thick), Size(2 * bar, 2 * thick), CornerRadius(thick))
        drawRoundRect(Color.White, Offset(left - thick, midY - bar), Size(2 * thick, 2 * bar), CornerRadius(thick))
        drawRoundRect(Color.White, Offset(left + w - thick, midY - bar), Size(2 * thick, 2 * bar), CornerRadius(thick))
    }
}

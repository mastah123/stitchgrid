package com.example.stitchgrid.ui.importer

import android.graphics.Bitmap
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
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
import com.example.stitchgrid.domain.imaging.CropRect
import com.example.stitchgrid.domain.imaging.RgbaImage
import kotlin.math.roundToInt

/** The picture with the chosen part highlighted. Drag on it to choose a new part. */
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
    val description = stringResource(R.string.import_crop_description, image.width, image.height)

    Canvas(
        modifier = modifier
            .aspectRatio(image.width.toFloat() / image.height)
            .semantics { contentDescription = description }
            .pointerInput(image) {
                var start = Offset.Zero
                fun toImage(p: Offset): Offset =
                    Offset(p.x / size.width * image.width, p.y / size.height * image.height)
                fun rectFor(a: Offset, b: Offset): CropRect? = CropRect.between(
                    a.x.roundToInt(), a.y.roundToInt(), b.x.roundToInt(), b.y.roundToInt(), image.width, image.height,
                )
                detectDragGestures(
                    onDragStart = { start = toImage(it) },
                    onDrag = { change, _ ->
                        change.consume()
                        drag = rectFor(start, toImage(change.position))
                    },
                    onDragEnd = {
                        drag?.let(onCrop)
                        drag = null
                    },
                    onDragCancel = { drag = null },
                )
            },
    ) {
        drawImage(bitmap, dstSize = IntSize(size.width.roundToInt(), size.height.roundToInt()), dstOffset = IntOffset.Zero)
        val sx = size.width / image.width
        val sy = size.height / image.height
        val left = shown.x * sx
        val top = shown.y * sy
        val w = shown.width * sx
        val h = shown.height * sy
        val shade = Color.Black.copy(alpha = 0.5f)
        // Dim everything outside the chosen part.
        drawRect(shade, Offset.Zero, Size(size.width, top))
        drawRect(shade, Offset(0f, top + h), Size(size.width, size.height - top - h))
        drawRect(shade, Offset(0f, top), Size(left, h))
        drawRect(shade, Offset(left + w, top), Size(size.width - left - w, h))
        drawRect(Color.White, Offset(left, top), Size(w, h), style = Stroke(width = 3f))
    }
}

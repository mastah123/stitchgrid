package com.example.stitchgrid.ui.editor

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.example.stitchgrid.R
import com.example.stitchgrid.domain.ColorMath

/**
 * Pick a color: drag in the square for saturation and brightness, slide for the hue, or type a hex
 * code. The red, green and blue values are shown for reference.
 */
@Composable
fun ColorPickerPanel(
    argb: Int,
    hue: Float,
    saturation: Float,
    brightness: Float,
    hex: String,
    showRemoveHint: Boolean,
    onHue: (Float) -> Unit,
    onSaturationBrightness: (saturation: Float, brightness: Float) -> Unit,
    onHex: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val previewDescription = stringResource(R.string.color_preview, ColorMath.toHex(argb))
    Column(
        modifier = modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        SaturationBrightnessSquare(
            hue = hue,
            saturation = saturation,
            brightness = brightness,
            onChange = onSaturationBrightness,
            modifier = Modifier.fillMaxWidth().height(180.dp),
        )
        HueSlider(hue = hue, onHue = onHue)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(Color(argb))
                    .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape)
                    .semantics { contentDescription = previewDescription },
            )
            Text(
                text = stringResource(
                    R.string.color_rgb_value,
                    (argb shr 16) and 0xFF,
                    (argb shr 8) and 0xFF,
                    argb and 0xFF,
                ),
                style = MaterialTheme.typography.bodyLarge,
            )
        }
        OutlinedTextField(
            value = hex,
            onValueChange = onHex,
            label = { Text(stringResource(R.string.color_hex)) },
            prefix = { Text("#") },
            singleLine = true,
            isError = ColorMath.parseHex(hex) == null,
            modifier = Modifier.fillMaxWidth(),
        )
        if (showRemoveHint) {
            Text(
                text = stringResource(R.string.color_remove_hint),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun SaturationBrightnessSquare(
    hue: Float,
    saturation: Float,
    brightness: Float,
    onChange: (Float, Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    val description = stringResource(R.string.color_square_description)
    val currentOnChange by rememberUpdatedState(onChange)
    var box by remember { mutableStateOf(IntSize.Zero) }

    fun update(position: Offset) {
        if (box.width == 0 || box.height == 0) return
        currentOnChange(
            (position.x / box.width).coerceIn(0f, 1f),
            (1f - position.y / box.height).coerceIn(0f, 1f),
        )
    }

    Canvas(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .onSizeChanged { box = it }
            .pointerInput(Unit) { detectTapGestures { update(it) } }
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragStart = { update(it) },
                    onDrag = { change, _ ->
                        change.consume()
                        update(change.position)
                    },
                )
            }
            .semantics { contentDescription = description },
    ) {
        drawRect(Brush.horizontalGradient(listOf(Color.White, Color(ColorMath.hsvToArgb(hue, 1f, 1f)))))
        drawRect(Brush.verticalGradient(listOf(Color.Transparent, Color.Black)))
        val center = Offset(saturation * size.width, (1f - brightness) * size.height)
        drawCircle(Color.Black, radius = 11.dp.toPx(), center = center, style = Stroke(width = 1.5.dp.toPx()))
        drawCircle(Color.White, radius = 9.dp.toPx(), center = center, style = Stroke(width = 2.dp.toPx()))
    }
}

@Composable
private fun HueSlider(hue: Float, onHue: (Float) -> Unit) {
    val label = stringResource(R.string.color_hue)
    val rainbow = remember { (0..6).map { Color(ColorMath.hsvToArgb((it * 60f).coerceAtMost(359f), 1f, 1f)) } }
    Box(contentAlignment = Alignment.Center) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(12.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(Brush.horizontalGradient(rainbow)),
        )
        Slider(
            value = hue,
            onValueChange = onHue,
            valueRange = 0f..360f,
            colors = SliderDefaults.colors(
                activeTrackColor = Color.Transparent,
                inactiveTrackColor = Color.Transparent,
                activeTickColor = Color.Transparent,
                inactiveTickColor = Color.Transparent,
            ),
            modifier = Modifier.semantics { contentDescription = label },
        )
    }
}

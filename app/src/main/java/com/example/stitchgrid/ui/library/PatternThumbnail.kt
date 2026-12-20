package com.example.stitchgrid.ui.library

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.stitchgrid.domain.PatternSummary

/** A small picture of the pattern. It is decoration only, so it has no description for screen readers. */
@Composable
fun PatternThumbnail(
    summary: PatternSummary,
    load: suspend (PatternSummary) -> ImageBitmap?,
    modifier: Modifier = Modifier.size(56.dp),
    cornerRadius: Dp = 6.dp,
) {
    val image by produceState<ImageBitmap?>(initialValue = null, summary.id, summary.updatedAt) {
        value = load(summary)
    }
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(cornerRadius))
            .background(MaterialTheme.colorScheme.surfaceVariant),
        contentAlignment = Alignment.Center,
    ) {
        image?.let {
            Image(
                bitmap = it,
                contentDescription = null,
                contentScale = ContentScale.Fit,
                filterQuality = FilterQuality.None,
                modifier = Modifier.fillMaxSize().padding(8.dp),
            )
        }
    }
}

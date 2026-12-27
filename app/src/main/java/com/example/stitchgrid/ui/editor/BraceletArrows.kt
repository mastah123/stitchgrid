package com.example.stitchgrid.ui.editor

import androidx.compose.foundation.layout.Box
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import com.example.stitchgrid.R
import com.example.stitchgrid.domain.export.KnotInstructions
import com.example.stitchgrid.domain.export.KnotKind

/** The four knot types of a bracelet as arrows: touch a knot after choosing one to tie it that way. */
@Composable
fun BraceletArrows(selected: KnotKind?, onSelect: (KnotKind) -> Unit, modifier: Modifier = Modifier) {
    Box(modifier = modifier) {
      Pill {
        for (kind in KnotKind.entries) {
            PillOption(
                label = stringResource(kind.labelRes()),
                selected = selected == kind,
                onClick = { onSelect(kind) },
                icon = {
                    Text(
                        text = KnotInstructions.arrow(kind),
                        style = MaterialTheme.typography.titleLarge,
                        textAlign = TextAlign.Center,
                    )
                },
            )
        }
      }
    }
}

private fun KnotKind.labelRes(): Int = when (this) {
    KnotKind.F -> R.string.knot_forward
    KnotKind.B -> R.string.knot_backward
    KnotKind.FB -> R.string.knot_forward_backward
    KnotKind.BF -> R.string.knot_backward_forward
}

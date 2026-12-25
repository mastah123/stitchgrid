package com.example.stitchgrid.ui

import androidx.annotation.StringRes
import com.example.stitchgrid.R
import com.example.stitchgrid.domain.PatternShape

@StringRes
fun PatternShape.labelRes(): Int = when (this) {
    PatternShape.SQUARE -> R.string.shape_square
    PatternShape.CIRCLE -> R.string.shape_circle
    PatternShape.HEXAGON -> R.string.shape_hexagon
    PatternShape.BRACELET -> R.string.shape_bracelet
}

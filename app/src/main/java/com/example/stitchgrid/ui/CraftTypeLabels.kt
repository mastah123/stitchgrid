package com.example.stitchgrid.ui

import androidx.annotation.StringRes
import com.example.stitchgrid.R
import com.example.stitchgrid.domain.CraftType

@StringRes
fun CraftType.labelRes(): Int = when (this) {
    CraftType.CROSS_STITCH -> R.string.craft_cross_stitch
    CraftType.PIXEL -> R.string.craft_pixel
    CraftType.PERLER -> R.string.craft_perler
    CraftType.CROCHET -> R.string.craft_crochet
    CraftType.BEADING -> R.string.craft_beading
    CraftType.BRACELET -> R.string.craft_bracelet
    CraftType.EMBROIDERY -> R.string.craft_embroidery
    CraftType.OTHER -> R.string.craft_other
}

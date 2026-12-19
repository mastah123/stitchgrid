package com.example.stitchgrid.domain

/** A ready-made thread color from a brand palette, for example DMC 310 "Black". */
data class ThreadColor(
    val brand: String,
    val code: String,
    val name: String,
    val argb: Int,
)

package com.example.stitchgrid.domain.imaging

/** The parts of the crop frame a finger can grab. */
enum class CropHandle { TOP_LEFT, TOP_RIGHT, BOTTOM_LEFT, BOTTOM_RIGHT, TOP, BOTTOM, LEFT, RIGHT, MOVE }

/** Pure helpers for dragging the crop frame. All numbers are in picture pixels. */
object CropDrag {

    /**
     * The handle under ([x], [y]): the nearest corner or edge middle within [radius], otherwise MOVE when the
     * point is inside the frame, otherwise null.
     */
    fun hit(rect: CropRect, x: Double, y: Double, radius: Double): CropHandle? {
        val corners = listOf(
            CropHandle.TOP_LEFT to (rect.x to rect.y),
            CropHandle.TOP_RIGHT to (rect.x + rect.width to rect.y),
            CropHandle.BOTTOM_LEFT to (rect.x to rect.y + rect.height),
            CropHandle.BOTTOM_RIGHT to (rect.x + rect.width to rect.y + rect.height),
            CropHandle.TOP to (rect.x + rect.width / 2.0 to rect.y.toDouble()),
            CropHandle.BOTTOM to (rect.x + rect.width / 2.0 to rect.y + rect.height.toDouble()),
            CropHandle.LEFT to (rect.x.toDouble() to rect.y + rect.height / 2.0),
            CropHandle.RIGHT to (rect.x + rect.width.toDouble() to rect.y + rect.height / 2.0),
        )
        var best: CropHandle? = null
        var bestDistance = radius
        for ((handle, corner) in corners) {
            val d = Math.hypot(x - corner.first, y - corner.second)
            if (d <= bestDistance) {
                best = handle
                bestDistance = d
            }
        }
        if (best != null) return best
        val inside = x >= rect.x && x <= rect.x + rect.width && y >= rect.y && y <= rect.y + rect.height
        return if (inside) CropHandle.MOVE else null
    }

    /**
     * The frame after dragging [handle] by ([dx], [dy]) from [start]. A corner or edge moves while the
     * opposite one stays; MOVE slides the whole frame. Stays inside the picture, and returns
     * [start] when a corner drag would leave the frame too small.
     */
    fun apply(handle: CropHandle, start: CropRect, dx: Int, dy: Int, imageWidth: Int, imageHeight: Int): CropRect {
        val left = start.x
        val top = start.y
        val right = start.x + start.width
        val bottom = start.y + start.height
        return when (handle) {
            CropHandle.MOVE -> CropRect(
                (left + dx).coerceIn(0, imageWidth - start.width),
                (top + dy).coerceIn(0, imageHeight - start.height),
                start.width,
                start.height,
            )
            CropHandle.TOP_LEFT -> CropRect.between(left + dx, top + dy, right, bottom, imageWidth, imageHeight)
            CropHandle.TOP_RIGHT -> CropRect.between(left, top + dy, right + dx, bottom, imageWidth, imageHeight)
            CropHandle.BOTTOM_LEFT -> CropRect.between(left + dx, top, right, bottom + dy, imageWidth, imageHeight)
            CropHandle.BOTTOM_RIGHT -> CropRect.between(left, top, right + dx, bottom + dy, imageWidth, imageHeight)
            CropHandle.TOP -> CropRect.between(left, top + dy, right, bottom, imageWidth, imageHeight)
            CropHandle.BOTTOM -> CropRect.between(left, top, right, bottom + dy, imageWidth, imageHeight)
            CropHandle.LEFT -> CropRect.between(left + dx, top, right, bottom, imageWidth, imageHeight)
            CropHandle.RIGHT -> CropRect.between(left, top, right + dx, bottom, imageWidth, imageHeight)
        } ?: start
    }
}

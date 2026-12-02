package com.drdisagree.xmorphclock.engine.render

import com.drdisagree.xmorphclock.domain.model.FloatRect
import kotlin.math.cos
import kotlin.math.sin

/**
 * Geometry of the pixels a layer paints.
 *
 * The clock renderer and the preview overlays share these numbers, so a selection box in
 * the live preview always sits on the content it belongs to.
 */
object LayerBounds {

    /** The box a layer covers before any rotation, tilt or animation is applied. */
    fun box(left: Float, top: Float, width: Float, height: Float): FloatRect =
        FloatRect(left, top, left + width, top + height)

    /**
     * Axis aligned envelope of [rect] after turning it by [degrees] around a pivot.
     *
     * The renderer turns the canvas, so the painted pixels leave the layout box; the
     * envelope of that turn is what a selection box has to cover.
     */
    fun rotated(rect: FloatRect, degrees: Float, pivotX: Float, pivotY: Float): FloatRect {
        if (degrees == 0f) return rect
        val radians = Math.toRadians(degrees.toDouble())
        val cosine = cos(radians).toFloat()
        val sine = sin(radians).toFloat()
        var minX = Float.MAX_VALUE
        var minY = Float.MAX_VALUE
        var maxX = -Float.MAX_VALUE
        var maxY = -Float.MAX_VALUE
        val corners = floatArrayOf(
            rect.left, rect.top,
            rect.right, rect.top,
            rect.right, rect.bottom,
            rect.left, rect.bottom
        )
        var index = 0
        while (index < corners.size) {
            val dx = corners[index] - pivotX
            val dy = corners[index + 1] - pivotY
            val rx = pivotX + dx * cosine - dy * sine
            val ry = pivotY + dx * sine + dy * cosine
            if (rx < minX) minX = rx
            if (ry < minY) minY = ry
            if (rx > maxX) maxX = rx
            if (ry > maxY) maxY = ry
            index += 2
        }
        return FloatRect(minX, minY, maxX, maxY)
    }
}

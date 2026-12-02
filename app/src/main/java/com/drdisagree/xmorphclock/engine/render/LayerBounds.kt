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

    /** The size of the renderer's own drawing space. */
    const val BASE = 200f

    /** The box a layer covers before any rotation, tilt or animation is applied. */
    fun box(left: Float, top: Float, width: Float, height: Float): FloatRect =
        FloatRect(left, top, left + width, top + height)

    /** The corners of a box as x/y pairs. */
    fun corners(rect: FloatRect): FloatArray = floatArrayOf(
        rect.left, rect.top,
        rect.right, rect.top,
        rect.right, rect.bottom,
        rect.left, rect.bottom
    )

    /**
     * The box a layer covers in the renderer's own 200 unit space, before it is scaled to
     * the view.
     *
     * Text hangs above its first baseline, wrapped lines stack downwards and the descent
     * is the space below the last baseline.
     */
    fun localBox(
        capRatio: Float,
        widthRatio: Float,
        lines: Int,
        lineHeight: Float,
        descent: Float,
        wrapGap: Float,
        base: Float = BASE
    ): FloatArray {
        val top = -base * capRatio
        val bottom = (lines - 1) * base * capRatio * (lineHeight + wrapGap) + descent
        val width = widthRatio * base
        return floatArrayOf(0f, top, width, top, width, bottom, 0f, bottom)
    }

    /**
     * Axis aligned envelope of [rect] after turning it by [degrees] around a pivot.
     *
     * The renderer turns the canvas, so the painted pixels leave the layout box; the
     * envelope of that turn is what a selection box has to cover.
     */
    fun rotated(rect: FloatRect, degrees: Float, pivotX: Float, pivotY: Float): FloatRect =
        envelope(rotate(corners(rect), degrees, pivotX, pivotY))

    /**
     * Turns x/y pairs around a pivot, the way the canvas does: positive degrees turn
     * clockwise on screen.
     */
    fun rotate(points: FloatArray, degrees: Float, pivotX: Float, pivotY: Float): FloatArray {
        val out = points.copyOf()
        if (degrees == 0f) return out
        val radians = Math.toRadians(degrees.toDouble())
        val cosine = cos(radians).toFloat()
        val sine = sin(radians).toFloat()
        var index = 0
        while (index < out.size) {
            val dx = out[index] - pivotX
            val dy = out[index + 1] - pivotY
            out[index] = pivotX + dx * cosine - dy * sine
            out[index + 1] = pivotY + dx * sine + dy * cosine
            index += 2
        }
        return out
    }

    /** The smallest axis aligned box that holds every x/y pair. */
    fun envelope(points: FloatArray): FloatRect {
        var minX = Float.MAX_VALUE
        var minY = Float.MAX_VALUE
        var maxX = -Float.MAX_VALUE
        var maxY = -Float.MAX_VALUE
        var index = 0
        while (index < points.size) {
            val x = points[index]
            val y = points[index + 1]
            if (x < minX) minX = x
            if (y < minY) minY = y
            if (x > maxX) maxX = x
            if (y > maxY) maxY = y
            index += 2
        }
        return FloatRect(minX, minY, maxX, maxY)
    }
}

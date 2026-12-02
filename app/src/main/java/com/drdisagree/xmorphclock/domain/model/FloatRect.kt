package com.drdisagree.xmorphclock.domain.model

/**
 * Axis aligned rectangle in pixels that does not depend on Android types, so the overlay
 * geometry can be unit tested on the JVM.
 */
data class FloatRect(
    val left: Float,
    val top: Float,
    val right: Float,
    val bottom: Float
) {
    val width: Float
        get() = right - left

    val height: Float
        get() = bottom - top

    fun contains(x: Float, y: Float): Boolean = x >= left && x <= right && y >= top && y <= bottom

    fun distanceTo(x: Float, y: Float): Float {
        val dx = maxOf(left - x, 0f, x - right)
        val dy = maxOf(top - y, 0f, y - bottom)
        return kotlin.math.hypot(dx, dy)
    }

    companion object {
        fun union(rects: Collection<FloatRect>): FloatRect? {
            if (rects.isEmpty()) return null
            return FloatRect(
                left = rects.minOf { it.left },
                top = rects.minOf { it.top },
                right = rects.maxOf { it.right },
                bottom = rects.maxOf { it.bottom }
            )
        }
    }
}

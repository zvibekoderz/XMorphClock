package com.drdisagree.xmorphclock.domain.model

/**
 * One place for the clock's on-screen frame, shared by the LSPosed module and the
 * in-app preview. Every face in assets is authored against this frame: its nodes
 * use fractions of the view width, so a view measured against the whole keyguard
 * root draws a clock several times too large, clipped to a corner.
 */
object ClockSizing {

    /** Matches ui.components.DefaultClockGeometry and the asset authoring grid. */
    const val FRAME_WIDTH = 0.88f
    const val LARGE_TOP = 0.10f
    const val SMALL_TOP = 0.07f
    const val LEFT = 0.06f

    fun frame(screenWidth: Int, screenHeight: Int, large: Boolean): ClockFrame {
        val width = (screenWidth * FRAME_WIDTH).toInt().coerceAtLeast(1)
        val top = (screenHeight * if (large) LARGE_TOP else SMALL_TOP).toInt()
        return ClockFrame(
            left = (screenWidth * LEFT).toInt().toFloat() / screenWidth.coerceAtLeast(1),
            top = top.toFloat() / screenHeight.coerceAtLeast(1),
            width = width.toFloat() / screenWidth.coerceAtLeast(1)
        )
    }

    /** Pixel width the injected ClockFaceView must be measured with. */
    fun contentWidth(slotWidth: Int, screenWidth: Int): Int {
        val bySlot = (slotWidth * FRAME_WIDTH).toInt()
        val byScreen = (screenWidth * FRAME_WIDTH).toInt()
        return if (screenWidth > 0) byScreen.coerceAtMost(bySlot.coerceAtLeast(1)) else bySlot.coerceAtLeast(1)
    }

    /** Reject frames reported by a view that was measured against the whole screen. */
    fun sane(frame: ClockFrame): ClockFrame = frame.copy(
        left = frame.left.coerceIn(0f, 1f - MIN_WIDTH),
        top = frame.top.coerceIn(0f, 1f),
        width = frame.width.coerceIn(MIN_WIDTH, FRAME_WIDTH + MARGIN)
    )

    private const val MIN_WIDTH = 0.2f
    private const val MARGIN = 0.04f
}

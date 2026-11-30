package com.drdisagree.xmorphclock.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ClockSizingTest {

    @Test
    fun frameMatchesAuthoringGrid() {
        val frame = ClockSizing.frame(1080, 2400, large = true)
        assertEquals(0.06f, frame.left, DELTA)
        assertEquals(0.10f, frame.top, DELTA)
        assertEquals(0.88f, frame.width, DELTA)
    }

    @Test
    fun smallAndLargeDifferOnlyInTop() {
        val small = ClockSizing.frame(1080, 2400, large = false)
        val large = ClockSizing.frame(1080, 2400, large = true)
        assertEquals(small.left, large.left, DELTA)
        assertEquals(small.width, large.width, DELTA)
        assertTrue(small.top < large.top)
    }

    @Test
    fun contentWidthIsBoundedBySlotAndScreen() {
        assertEquals(950, ClockSizing.contentWidth(1080, 1080))
        assertEquals(880, ClockSizing.contentWidth(1000, 1080))
    }

    @Test
    fun saneClampsFullScreenFrame() {
        val frame = ClockSizing.sane(ClockFrame(0f, 0f, 1f))
        assertEquals(ClockSizing.FRAME_WIDTH + 0.04f, frame.width, DELTA)
        assertTrue(frame.left >= 0f)
    }

    private companion object {
        const val DELTA = 0.001f
    }
}

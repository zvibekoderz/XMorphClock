package com.drdisagree.xmorphclock.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Geometry of the live preview selection boxes, which is pure Kotlin so it can be tested. */
class FloatRectTest {

    @Test
    fun unionCoversEveryRect() {
        val union = FloatRect.union(
            listOf(
                FloatRect(10f, 20f, 30f, 40f),
                FloatRect(5f, 25f, 12f, 35f),
                FloatRect(40f, 0f, 50f, 10f)
            )
        )!!
        assertEquals(5f, union.left, 0f)
        assertEquals(0f, union.top, 0f)
        assertEquals(50f, union.right, 0f)
        assertEquals(40f, union.bottom, 0f)
        assertEquals(45f, union.width, 0f)
        assertEquals(40f, union.height, 0f)
    }

    @Test
    fun unionOfNothingIsNothing() {
        assertNull(FloatRect.union(emptyList()))
    }

    @Test
    fun containsUsesInclusiveEdges() {
        val rect = FloatRect(10f, 20f, 30f, 40f)
        assertTrue(rect.contains(20f, 30f))
        assertTrue(rect.contains(10f, 20f))
        assertFalse(rect.contains(9.9f, 30f))
        assertFalse(rect.contains(20f, 40.1f))
    }

    @Test
    fun distanceGrowsOutsideTheRect() {
        val rect = FloatRect(0f, 0f, 10f, 10f)
        assertEquals(0f, rect.distanceTo(5f, 5f), 0f)
        assertEquals(5f, rect.distanceTo(15f, 5f), 0.0001f)
        assertEquals(3f, rect.distanceTo(2f, 13f), 0.0001f)
    }
}

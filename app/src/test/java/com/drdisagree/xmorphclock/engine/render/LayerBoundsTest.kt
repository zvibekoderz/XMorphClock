package com.drdisagree.xmorphclock.engine.render

import com.drdisagree.xmorphclock.domain.model.FloatRect
import org.junit.Assert.assertEquals
import org.junit.Test

/** The preview overlays cover what the renderer paints, so the turned box has to grow. */
class LayerBoundsTest {

    @Test
    fun boxKeepsItsOrigin() {
        val box = LayerBounds.box(10f, 20f, 30f, 40f)
        assertEquals(10f, box.left, 0f)
        assertEquals(20f, box.top, 0f)
        assertEquals(40f, box.right, 0f)
        assertEquals(60f, box.bottom, 0f)
    }

    @Test
    fun noTurnKeepsTheBox() {
        val box = LayerBounds.box(0f, 0f, 100f, 20f)
        assertEquals(box, LayerBounds.rotated(box, 0f, 50f, 10f))
    }

    @Test
    fun quarterTurnSwapsTheSides() {
        val box = LayerBounds.box(0f, 0f, 100f, 20f)
        val turned = LayerBounds.rotated(box, 90f, 50f, 10f)
        assertEquals(40f, turned.left, 0.001f)
        assertEquals(-40f, turned.top, 0.001f)
        assertEquals(60f, turned.right, 0.001f)
        assertEquals(60f, turned.bottom, 0.001f)
    }

    @Test
    fun halfTurnKeepsTheSizeAroundThePivot() {
        val box = LayerBounds.box(0f, 0f, 100f, 20f)
        val turned = LayerBounds.rotated(box, 180f, 50f, 10f)
        assertEquals(0f, turned.left, 0.001f)
        assertEquals(0f, turned.top, 0.001f)
        assertEquals(100f, turned.right, 0.001f)
        assertEquals(20f, turned.bottom, 0.001f)
    }

    @Test
    fun smallTurnGrowsTheEnvelope() {
        val box = LayerBounds.box(0f, 0f, 100f, 20f)
        val turned = LayerBounds.rotated(box, 10f, 50f, 10f)
        // 100 * cos(10) + 20 * sin(10) wide, 100 * sin(10) + 20 * cos(10) tall
        assertEquals(101.95f, turned.width, 0.05f)
        assertEquals(37.06f, turned.height, 0.05f)
        assertEquals(true, turned.width >= box.width)
        assertEquals(true, turned.height >= box.height)
    }

    @Test
    fun unionOfPaintedBoxesCoversEveryLayer() {
        val union = FloatRect.union(
            listOf(
                LayerBounds.box(0f, 0f, 10f, 10f),
                LayerBounds.box(20f, 5f, 10f, 10f)
            )
        )!!
        assertEquals(0f, union.left, 0f)
        assertEquals(0f, union.top, 0f)
        assertEquals(30f, union.right, 0f)
        assertEquals(15f, union.bottom, 0f)
    }
}

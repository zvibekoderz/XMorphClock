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

    /** A single line of text sits above its baseline and reaches down by its descent. */
    @Test
    fun oneLineHangsAboveItsBaseline() {
        val points = LayerBounds.localBox(
            capRatio = 0.7f,
            widthRatio = 1.2f,
            lines = 1,
            lineHeight = 1f,
            descent = 20f,
            wrapGap = 0.1f
        )
        assertEquals(0f, points[0], 0f)
        assertEquals(-140f, points[1], 0.001f)
        assertEquals(240f, points[2], 0.001f)
        assertEquals(20f, points[7], 0.001f)
    }

    /** Wrapped lines stack below the first baseline. */
    @Test
    fun wrappedLinesStackDownwards() {
        val points = LayerBounds.localBox(
            capRatio = 0.5f,
            widthRatio = 1f,
            lines = 3,
            lineHeight = 1f,
            descent = 0f,
            wrapGap = 0.2f
        )
        // three lines: 2 steps of 0.5 * 200 * (1 + 0.2)
        assertEquals(-100f, points[1], 0.001f)
        assertEquals(240f, points[7], 0.001f)
    }

    /** The turned envelope of the local box is what the overlay has to cover. */
    @Test
    fun turnedLocalBoxGrows() {
        val points = LayerBounds.localBox(
            capRatio = 0.7f,
            widthRatio = 1.2f,
            lines = 1,
            lineHeight = 1f,
            descent = 20f,
            wrapGap = 0.1f
        )
        val turned = LayerBounds.envelope(LayerBounds.rotate(points, 30f, 120f, 0f))
        val plain = LayerBounds.envelope(points)
        assertEquals(true, turned.width >= plain.width)
        assertEquals(true, turned.height >= plain.height)
    }
}

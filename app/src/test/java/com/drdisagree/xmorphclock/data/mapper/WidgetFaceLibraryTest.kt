package com.drdisagree.xmorphclock.data.mapper

import com.drdisagree.xmorphclock.domain.model.ClockFace
import com.drdisagree.xmorphclock.domain.model.FaceLayerType
import com.drdisagree.xmorphclock.domain.model.FaceNode
import com.drdisagree.xmorphclock.domain.model.FacePreset
import com.drdisagree.xmorphclock.domain.model.LayerNode
import com.drdisagree.xmorphclock.domain.model.RowNode
import com.drdisagree.xmorphclock.domain.model.StackNode
import com.drdisagree.xmorphclock.domain.model.ColumnNode
import com.drdisagree.xmorphclock.ui.home.sectionsOf
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Mirrors FaceLibrary.load() for the WIDGET kind: assets are listed, filtered to
 * ".json" and sorted, then each file is parsed. Parse failures are silently
 * swallowed by the mapper, so every widget file must be asserted individually.
 */
class WidgetFaceLibraryTest {

    private val widgets: List<File> = File(WIDGET_DIR)
        .listFiles { file -> file.extension == "json" }
        .orEmpty()
        .sortedBy { it.name }

    private val clocks: List<File> = File(CLOCK_DIR)
        .listFiles { file -> file.extension == "json" }
        .orEmpty()
        .sortedBy { it.name }

    @Test
    fun widgetPresetsExist() {
        assertTrue(widgets.isNotEmpty())
    }

    @Test
    fun widgetPresetsParse() {
        widgets.forEach { file ->
            val face = ClockFaceJsonMapper.fromJson(file.readText())
            assertNotNull(file.name, face)
            assertTrue(file.name, face!!.layers.isNotEmpty())
        }
    }

    @Test
    fun widgetPresetsRoundTrip() {
        widgets.forEach { file ->
            val face = ClockFaceJsonMapper.fromJson(file.readText())!!
            assertEquals(file.name, face, ClockFaceJsonMapper.fromJson(ClockFaceJsonMapper.toJson(face)))
        }
    }

    @Test
    fun motoWidgetsArePresent() {
        val names = widgets.mapNotNull { ClockFaceJsonMapper.fromJson(it.readText())?.name }
        listOf(
            "Moto Battery Ring",
            "Moto Weather Glance",
            "Moto Adapt",
            "Moto Beyond 3x2",
            "Moto Clean",
            "Moto Car Weather",
            "Moto Ring Large",
            "Moto FX · Rain",
            "Moto FX · Snow",
            "Moto FX · Wind",
            "Moto FX · Fog",
            "Moto FX · Storm"
        ).forEach { expected ->
            assertTrue("missing widget '$expected' in $names", names.contains(expected))
        }
    }

    /** The big ring widget is a round, three cell wide widget with Motorola's battery arc. */
    @Test
    fun motoRingLargeIsARoundWidget() {
        val face = widgets.map { ClockFaceJsonMapper.fromJson(it.readText())!! }
            .first { it.name == "Moto Ring Large" }
        assertEquals(3, face.span)
        val large = face.large as StackNode
        assertEquals(0.576f, large.width!!, 0.0001f)
        assertEquals(0.576f, large.height!!, 0.0001f)
        val ring = face.layers.first { it.id == "ring" }
        assertEquals(FaceLayerType.GAUGE, ring.type)
        assertEquals(90f, ring.gaugeStart, 0.0001f)
        assertEquals(360f, ring.gaugeSweep, 0.0001f)
        val small = face.small as StackNode
        assertEquals(0.3571f, small.width!!, 0.0001f)
        assertEquals(0.3571f, small.height!!, 0.0001f)
    }

    /** Every clock style of the Motorola port has to exist as well. */
    @Test
    fun motoClocksArePresent() {
        val names = clocks.mapNotNull { ClockFaceJsonMapper.fromJson(it.readText())?.name }
        listOf(
            "Moto Classic",
            "Moto Beyond",
            "Moto Adapt",
            "Moto Ring",
            "Moto Weather Mini",
            "Moto Analog"
        ).forEach { expected ->
            assertTrue("missing clock '$expected' in $names", names.contains(expected))
        }
    }

    @Test
    fun motoWidgetsHaveTwoCentredSizes() {
        widgets.filter { it.name.contains("moto_") }.forEach { file ->
            val face = ClockFaceJsonMapper.fromJson(file.readText())!!
            val large = face.large.placement
            val small = face.small.placement
            assertEquals(file.name, 0.5f, large.x, 0.0001f)
            assertEquals(file.name, 0.5f, small.x, 0.0001f)
        }
    }

    /** The Beyond widget recreates Motorola's 3x2 row widget: three cells wide, two rows tall. */
    @Test
    fun motoBeyondIsAThreeByTwoWidget() {
        val face = widgets.map { ClockFaceJsonMapper.fromJson(it.readText())!! }
            .first { it.name == "Moto Beyond 3x2" }
        assertEquals(3, face.span)
        val large = face.large as StackNode
        assertEquals(0.576f, large.width!!, 0.0001f)
        val box = large.children.filterIsInstance<LayerNode>().first { it.id == "box" }
        assertEquals(0.576f, box.size, 0.0001f)
        // 3 cells wide, 2 rows tall -> 0.576 / 0.342 == 1.684
        assertEquals(0.342f, box.size / 1.6842f, 0.001f)
        val small = face.small as StackNode
        assertEquals(0.3571f, small.width!!, 0.0001f)
    }

    @Test
    fun motoFacesShareTheirOwnCategory() {
        val faces = (widgets + clocks).filter { it.name.contains("moto_") }
            .mapNotNull { ClockFaceJsonMapper.fromJson(it.readText()) }
        assertTrue(faces.isNotEmpty())
        faces.forEach { assertEquals(it.name, "moto", it.category) }
    }

    @Test
    fun motoSectionIsPinnedToTheTop() {
        val presets = (widgets + clocks).mapIndexed { index, file ->
            val face = ClockFaceJsonMapper.fromJson(file.readText())!!
            FacePreset(4000 + index, face)
        }
        val sections = sectionsOf(presets)
        assertEquals("moto", sections.first().category)
        assertEquals(0, sections.first().headerIndex)
    }

    @Test
    fun everyPlacementResolvesALayer() {
        (widgets + clocks).forEach { file ->
            val face = ClockFaceJsonMapper.fromJson(file.readText())!!
            val ids = face.layers.map { it.id }.toSet()
            listOf(face.large, face.small).forEach { root ->
                referenced(root).forEach { id ->
                    assertTrue("$file references unknown layer '$id'", ids.contains(id))
                }
            }
        }
    }

    private fun referenced(node: FaceNode): List<String> = when (node) {
        is LayerNode -> listOf(node.id)
        is RowNode -> node.children.flatMap { referenced(it) }
        is ColumnNode -> node.children.flatMap { referenced(it) }
        is StackNode -> node.children.flatMap { referenced(it) }
    }
}

private const val WIDGET_DIR = "src/main/assets/widget_faces"
private const val CLOCK_DIR = "src/main/assets/clock_faces"

package com.drdisagree.xmorphclock.ui.home

import com.drdisagree.xmorphclock.domain.model.FacePreset

data class FaceSection(
    val category: String,
    val headerIndex: Int,
    val faces: List<FacePreset>
)

fun sectionsOf(faces: List<FacePreset>, start: Int = 0): List<FaceSection> {
    var index = start
    return faces.groupBy { it.face.category.ifEmpty { OTHER } }
        .entries
        .sortedBy { (category, _) -> SECTION_ORDER.indexOf(category).let { if (it < 0) SECTION_ORDER.size else it } }
        .map { (category, items) ->
            FaceSection(category, index, items).also { index += items.size + 1 }
        }
}

private const val OTHER = "other"
private const val MOTO = "moto"

/** Sections listed here are pinned to the top of the picker, in this order. */
private val SECTION_ORDER = listOf(MOTO)

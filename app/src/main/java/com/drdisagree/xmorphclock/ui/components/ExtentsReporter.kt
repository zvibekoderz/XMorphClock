package com.drdisagree.xmorphclock.ui.components

import androidx.compose.ui.geometry.Offset
import android.os.SystemClock
import android.view.ViewTreeObserver
import com.drdisagree.xmorphclock.domain.model.FloatRect
import com.drdisagree.xmorphclock.engine.ClockFaceView
import kotlin.math.abs

internal class ExtentsReporter : ViewTreeObserver.OnPreDrawListener {

    var origin: () -> Offset = { Offset.Zero }
    var onChange: ((Map<String, FloatRect>) -> Unit)? = null
    private var view: ClockFaceView? = null
    private var observer: ViewTreeObserver? = null
    private var last: Map<String, FloatRect> = emptyMap()
    private var lastSentAt = 0L

    fun attach(target: ClockFaceView) {
        if (view === target) return
        detach()
        view = target
        observer = target.viewTreeObserver.also { it.addOnPreDrawListener(this) }
    }

    fun detach() {
        observer?.takeIf { it.isAlive }?.removeOnPreDrawListener(this)
        observer = null
        view = null
        last = emptyMap()
    }

    override fun onPreDraw(): Boolean {
        val target = view ?: return true
        val listener = onChange ?: return true
        val shift = origin()
        // Painted bounds, so the preview boxes follow rotated, tilted and animated content.
        val rects = target.renderedRects().mapValues { (_, rect) ->
            FloatRect(rect.left + shift.x, rect.top + shift.y, rect.right + shift.x, rect.bottom + shift.y)
        }
        if (same(rects, last)) return true
        // Animated layers move every frame; report at a calm rate so the preview stays smooth.
        val now = SystemClock.uptimeMillis()
        if (last.isNotEmpty() && now - lastSentAt < UPDATE_INTERVAL_MS) return true
        lastSentAt = now
        last = rects
        listener(rects)
        return true
    }

    private fun same(a: Map<String, FloatRect>, b: Map<String, FloatRect>): Boolean {
        if (a.size != b.size) return false
        return a.all { (id, rect) ->
            val other = b[id] ?: return@all false
            abs(rect.left - other.left) < TOLERANCE && abs(rect.top - other.top) < TOLERANCE &&
                abs(rect.right - other.right) < TOLERANCE && abs(rect.bottom - other.bottom) < TOLERANCE
        }
    }

    private companion object {
        const val TOLERANCE = 0.5f
        const val UPDATE_INTERVAL_MS = 100L
    }
}

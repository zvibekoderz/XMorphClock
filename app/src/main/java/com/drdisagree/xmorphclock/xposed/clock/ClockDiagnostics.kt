package com.drdisagree.xmorphclock.xposed.clock

import android.view.View
import android.view.ViewGroup
import com.drdisagree.xmorphclock.xposed.hook.HookEnv

/**
 * Diagnostics for the injected clock. Logged with the XMorph tag so a single
 * `logcat -d | grep -i xmorph` shows exactly where the view ended up and whether
 * it is scaled, translated, transparent or hidden.
 */
internal object ClockDiagnostics {

    private val views = java.util.Collections.newSetFromMap(java.util.WeakHashMap<View, Boolean>())

    fun register(view: View) {
        views += view
        log(view, "created")
    }

    /** Called when the keyguard reaches the LOCKSCREEN state. */
    fun logShown(trigger: String = "keyguard") {
        views.toList().forEach { view ->
            if (view.isAttachedToWindow) log(view, trigger) else log(view, "$trigger(detached)")
        }
    }

    fun log(view: View, where: String) {
        // Defer to the next frame so width/height and layout params are populated.
        view.post { dump(view, where) }
    }

    fun dump(view: View, where: String) {
        val parent = view.parent
        val index = (parent as? ViewGroup)?.indexOfChild(view) ?: -1
        val label = buildString {
            append("XMorph view [$where] ")
            append("parent=${parent?.javaClass?.name} ")
            append("index=$index ")
            append("size=${view.width}x${view.height} ")
            append("measured=${view.measuredWidth}x${view.measuredHeight} ")
            append("scale=${fmt(view.scaleX)}/${fmt(view.scaleY)} ")
            append("translation=${fmt(view.translationX)}/${fmt(view.translationY)} ")
            append("alpha=${fmt(view.alpha)} ")
            append("visibility=${visibility(view.visibility)} ")
            append("z=${fmt(view.z)} elevation=${fmt(view.elevation)}")
        }
        HookEnv.debug(label)
    }

    private fun fmt(value: Float): String = String.format(java.util.Locale.US, "%.3f", value)

    private fun visibility(value: Int): String = when (value) {
        View.VISIBLE -> "VISIBLE"
        View.INVISIBLE -> "INVISIBLE"
        View.GONE -> "GONE"
        else -> "UNKNOWN($value)"
    }
}

package com.movtery.zalithlauncher.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp

/**
 * Smoothstep-eased color stops. A plain two-stop gradient is linear and shows a visible
 * edge where it starts and ends; easing hides it. RGB comes from the opaque end so
 * fading to [Color.Transparent] does not darken through black.
 */
fun easedColorStops(from: Color, to: Color, steps: Int = 8): Array<Pair<Float, Color>> {
    val opaque = if (from.alpha > 0f) from else to
    return Array(steps + 1) { i ->
        val t = i / steps.toFloat()
        val e = t * t * (3f - 2f * t)
        val c = lerp(from, to, e)
        t to if (from.alpha == 0f || to.alpha == 0f) opaque.copy(alpha = c.alpha) else c
    }
}

package com.movtery.zalithlauncher.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Zooms the whole content slightly while any scrollable inside it scrolls (drag or fling),
 * then eases back. One modifier on the root covers every list below it.
 * shortcut: dialogs are separate windows and do not bubble nested scroll up here; apply it inside them if needed.
 */
@Composable
fun Modifier.scrollZoom(maxZoom: Float = 0.03f): Modifier {
    val zoom = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    val connection = remember {
        object : NestedScrollConnection {
            var settle: Job? = null

            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource
            ): Offset {
                if (consumed == Offset.Zero) return Offset.Zero
                settle?.cancel()
                settle = scope.launch {
                    zoom.animateTo(1f, tween(durationMillis = 150))
                    delay(120)
                    zoom.animateTo(0f, spring(stiffness = Spring.StiffnessLow))
                }
                return Offset.Zero
            }
        }
    }
    return this
        .nestedScroll(connection)
        .graphicsLayer {
            val scale = 1f + maxZoom * zoom.value
            scaleX = scale
            scaleY = scale
        }
}

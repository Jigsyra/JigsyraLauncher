package com.movtery.zalithlauncher.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberUpdatedState
import com.kyant.backdrop.highlight.Highlight
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.effects.vibrancy
import com.movtery.zalithlauncher.ui.theme.glassTint
import com.movtery.zalithlauncher.ui.theme.isLiquidGlass

/** the launcher background, captured once at the root so glass panes can refract it */
val LocalGlassBackdrop = staticCompositionLocalOf<Backdrop?> { null }

/** the backdrop to refract, or null when the style is Default or no backdrop is provided */
@Composable
fun activeGlassBackdrop(): Backdrop? = if (isLiquidGlass()) LocalGlassBackdrop.current else null

/**
 * Real liquid glass: the backdrop behind the pane is blurred, color-boosted and bent at the edges by a lens
 * shader (API 33+, older devices get blur only), with a specular rim from the library.
 */
@Composable
fun Modifier.liquidGlass(backdrop: Backdrop, shape: Shape, tint: Color): Modifier {
    //the lens shader throws for any shape that is not corner based (RectangleShape, GenericShape ...)
    val glassShape: Shape = if (shape === RectangleShape) RoundedCornerShape(0.dp) else shape
    val lensOk = glassShape is CornerBasedShape
    //read through state so the clip/outline follows an animated shape (the library caches it otherwise)
    val shapeState = rememberUpdatedState(glassShape)
    return drawBackdrop(
        backdrop = backdrop,
        shape = { shapeState.value },
        highlight = { Highlight(width = 1.5f.dp, alpha = 0.9f) },
        effects = {
            vibrancy()
            blur(4f.dp.toPx())
            if (lensOk) lens(24f.dp.toPx(), minOf(size.minDimension / 2f, 48f.dp.toPx()), depthEffect = true)
        },
        shadow = null,
        onDrawSurface = { drawRect(tint) }
    )
}

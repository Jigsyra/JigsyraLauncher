package com.movtery.zalithlauncher.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.movtery.zalithlauncher.ui.theme.glassTint
import com.movtery.zalithlauncher.setting.enums.isLauncherInDarkTheme
import com.movtery.zalithlauncher.ui.theme.isLiquidGlass
import androidx.compose.material3.Surface as M3Surface

private val GlassBorderDark = BorderStroke(
    1.5.dp,
    Brush.linearGradient(listOf(Color.White.copy(alpha = 0.75f), Color.White.copy(alpha = 0.06f), Color.White.copy(alpha = 0.06f), Color.White.copy(alpha = 0.55f)))
)
private val GlassBorderLight = BorderStroke(
    1.5.dp,
    Brush.linearGradient(listOf(Color.White.copy(alpha = 0.95f), Color.Black.copy(alpha = 0.05f), Color.Black.copy(alpha = 0.05f), Color.Black.copy(alpha = 0.3f)))
)

/** thin rim: white on dark themes, dark on light themes so the edge stays visible (built once, scroll-safe) */
@Composable
internal fun liquidGlassBorder() = if (isLauncherInDarkTheme()) GlassBorderDark else GlassBorderLight

/** fallback when no backdrop exists: a light sheen on the upper part; the brush is cached per size, not rebuilt each frame */
internal fun Modifier.liquidGlassSheen(): Modifier = drawWithCache {
    val h = size.height * 0.5f
    val brush = Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.08f), Color.Transparent), endY = h)
    val area = Size(size.width, h)
    onDrawBehind { drawRect(brush, size = area) }
}

/**
 * Drop-in for material3 Surface. A surface whose color is the glass tint (cardColor / itemColor in the
 * Liquid Glass style) also gets the rim and the sheen; every other surface is unchanged.
 */
@Composable
fun Surface(
    modifier: Modifier = Modifier,
    shape: Shape = RectangleShape,
    color: Color = androidx.compose.material3.MaterialTheme.colorScheme.surface,
    contentColor: Color = androidx.compose.material3.contentColorFor(color),
    tonalElevation: Dp = 0.dp,
    shadowElevation: Dp = 0.dp,
    border: BorderStroke? = null,
    content: @Composable () -> Unit
) {
    val glass = isLiquidGlass() && color == glassTint()
    M3Surface(
        modifier = modifier, shape = shape, color = color, contentColor = contentColor,
        tonalElevation = tonalElevation, shadowElevation = shadowElevation,
        border = if (glass) liquidGlassBorder() else border,
        content = if (glass) {
            { Box(Modifier.liquidGlassSheen(), propagateMinConstraints = true) { content() } }
        } else content
    )
}

@Composable
fun Surface(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape = RectangleShape,
    color: Color = androidx.compose.material3.MaterialTheme.colorScheme.surface,
    contentColor: Color = androidx.compose.material3.contentColorFor(color),
    tonalElevation: Dp = 0.dp,
    shadowElevation: Dp = 0.dp,
    border: BorderStroke? = null,
    interactionSource: MutableInteractionSource? = null,
    content: @Composable () -> Unit
) {
    val glass = isLiquidGlass() && color == glassTint()
    M3Surface(
        onClick = onClick, modifier = modifier, enabled = enabled, shape = shape, color = color, contentColor = contentColor,
        tonalElevation = tonalElevation, shadowElevation = shadowElevation,
        border = if (glass) liquidGlassBorder() else border,
        interactionSource = interactionSource,
        content = if (glass) {
            { Box(Modifier.liquidGlassSheen(), propagateMinConstraints = true) { content() } }
        } else content
    )
}

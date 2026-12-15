package com.movtery.zalithlauncher.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.movtery.zalithlauncher.ui.theme.glassTint
import com.movtery.zalithlauncher.ui.theme.isLiquidGlass
import androidx.compose.material3.Surface as M3Surface

/** thin specular rim: bright on the top-left, soft in the middle, bright again at the bottom-right */
internal fun liquidGlassBorder() = BorderStroke(
    1.dp,
    Brush.linearGradient(listOf(Color.White.copy(alpha = 0.85f), Color.White.copy(alpha = 0.18f), Color.White.copy(alpha = 0.6f)))
)

/** light caught on the upper part plus a faint dark floor, so the pane reads as thick glass */
internal fun Modifier.liquidGlassSheen(): Modifier = drawBehind {
    drawRect(
        Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.20f), Color.Transparent), endY = size.height * 0.5f),
        size = Size(size.width, size.height * 0.5f)
    )
    drawRect(
        Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.10f)), startY = size.height * 0.6f, endY = size.height),
        topLeft = androidx.compose.ui.geometry.Offset(0f, size.height * 0.6f),
        size = Size(size.width, size.height * 0.4f)
    )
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

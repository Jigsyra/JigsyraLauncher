/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */

package com.movtery.zalithlauncher.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Card
import androidx.compose.material3.CardColors
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CardElevation
import androidx.compose.material3.HorizontalDivider
import com.movtery.zalithlauncher.ui.components.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import com.movtery.zalithlauncher.setting.enums.UiStyle
import androidx.compose.ui.Modifier
import androidx.compose.ui.UiComposable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import com.movtery.zalithlauncher.setting.LauncherSettings
import com.movtery.zalithlauncher.ui.screens.content.elements.backgroundGlass
import com.movtery.zalithlauncher.ui.theme.cardColor
import com.movtery.zalithlauncher.ui.theme.cardTitleColor
import com.movtery.zalithlauncher.ui.theme.onCardColor

@Composable
private fun flatCardElevation() = CardDefaults.cardElevation(
    defaultElevation = 0.dp,
    pressedElevation = 0.dp,
    focusedElevation = 0.dp,
    hoveredElevation = 0.dp,
    draggedElevation = 0.dp,
    disabledElevation = 0.dp
)

/** glass: clear tint over the blurred backdrop, text color kept */
@Composable
private fun liquidGlassColors(base: CardColors): CardColors {
    val tint = com.movtery.zalithlauncher.ui.theme.glassTint()
    return base.copy(containerColor = tint, disabledContainerColor = tint)
}

/**
 * 背景卡片组件，
 * 使用方式与原本的[Card]无异，但[BackgroundCard]配置了更舒适的背景颜色
 */
@Composable
fun BackgroundCard(
    modifier: Modifier = Modifier,
    influencedByBackground: Boolean = true,
    /** refract the launcher background (costly): only for a few large panels, never for items in lists */
    realGlass: Boolean = false,
    shape: Shape = CardDefaults.shape,
    colors: CardColors = CardDefaults.cardColors(
        containerColor = cardColor(influencedByBackground),
        contentColor = onCardColor()
    ),
    elevation: CardElevation = flatCardElevation(),
    blur: Int = LauncherSettings.backgroundBlur.state,
    border: BorderStroke? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val glass = LauncherSettings.launcherUiStyle.state == UiStyle.LIQUID_GLASS
    val backdrop = activeGlassBackdrop()
    val real = glass && backdrop != null && realGlass
    val c = if (glass) liquidGlassColors(colors) else colors
    Card(
        modifier = if (real) modifier.liquidGlass(backdrop!!, shape, c.containerColor) else modifier,
        shape = shape,
        colors = if (real) c.copy(containerColor = Color.Transparent, disabledContainerColor = Color.Transparent) else c,
        elevation = elevation,
        border = if (real) border else if (glass) liquidGlassBorder() else border,
    ) {
        Column(
            modifier = (if (real) Modifier else Modifier.backgroundGlass(blur, c.containerColor, influencedByBackground))
                .then(if (glass && !real) Modifier.liquidGlassSheen() else Modifier),
            content = content
        )
    }
}

/**
 * 背景卡片组件，
 * 使用方式与原本的[Card]无异，但[BackgroundCard]配置了更舒适的背景颜色
 */
@Composable
fun BackgroundCard(
    modifier: Modifier = Modifier,
    influencedByBackground: Boolean = true,
    /** refract the launcher background (costly): only for a few large panels, never for items in lists */
    realGlass: Boolean = false,
    shape: Shape = CardDefaults.shape,
    colors: CardColors = CardDefaults.cardColors(
        containerColor = cardColor(influencedByBackground),
        contentColor = onCardColor(),
        disabledContainerColor = cardColor(influencedByBackground)
    ),
    elevation: CardElevation = flatCardElevation(),
    blur: Int = LauncherSettings.backgroundBlur.state,
    border: BorderStroke? = null,
    onClick: () -> Unit,
    enabled: Boolean = true,
    content: @Composable @UiComposable ColumnScope.() -> Unit
) {
    val glass = LauncherSettings.launcherUiStyle.state == UiStyle.LIQUID_GLASS
    val backdrop = activeGlassBackdrop()
    val real = glass && backdrop != null && realGlass
    val c = if (glass) liquidGlassColors(colors) else colors
    Card(
        modifier = (if (real) modifier.liquidGlass(backdrop!!, shape, c.containerColor) else modifier).pressScale(enabled, 0.96f),
        shape = shape,
        colors = if (real) c.copy(containerColor = Color.Transparent, disabledContainerColor = Color.Transparent) else c,
        elevation = elevation,
        border = if (real) border else if (glass) liquidGlassBorder() else border,
        onClick = onClick,
        enabled = enabled,
    ) {
        Column(
            modifier = (if (real) Modifier else Modifier.backgroundGlass(blur, c.containerColor, influencedByBackground))
                .then(if (glass && !real) Modifier.liquidGlassSheen() else Modifier),
            content = content
        )
    }
}

/**
 * 适合在背景卡片组件顶部使用的标题栏Layout
 * @param alpha 组件背景颜色不透明度
 */
@Composable
fun CardTitleLayout(
    modifier: Modifier = Modifier,
    influencedByBackground: Boolean = true,
    alpha: Float = 0.5f,
    color: Color = influencedByBackgroundColor(
        color = cardTitleColor(alpha),
        enabled = influencedByBackground
    ),
    contentColor: Color = onCardColor(),
    blur: Int = LauncherSettings.backgroundBlur.state,
    content: @Composable @UiComposable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier.fillMaxWidth()
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = color,
            contentColor = contentColor,
        ) {
            Column(
                modifier = Modifier.backgroundGlass(blur, color, influencedByBackground),
                content = content
            )
        }
        HorizontalDivider(modifier = Modifier.fillMaxWidth())
    }
}
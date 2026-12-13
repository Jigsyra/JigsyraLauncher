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

import androidx.compose.ui.unit.dp
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import com.movtery.zalithlauncher.ui.theme.cardColor
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.Alignment
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape

@Composable
fun Modifier.infiniteShimmer(
    initialValue: Float = 0.3f,
    targetValue: Float = 0.6f
): Modifier {
    val infiniteTransition = rememberInfiniteTransition()

    //循环动画
    val animatedAlpha by infiniteTransition.animateFloat(
        initialValue = initialValue,
        targetValue = targetValue,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        )
    )

    return this.then(
        Modifier.alpha(animatedAlpha)
    )
}

/**
 * 带扫光效果的加载占位块
 */
@Composable
fun ShimmerBox(
    modifier: Modifier = Modifier,
    color: Color = Color.Gray,
    shape: Shape = RectangleShape
) {
    val progress by rememberInfiniteTransition().animateFloat(
        initialValue = -0.5f,
        targetValue = 1.5f,
        animationSpec = infiniteRepeatable(tween(durationMillis = 1200, easing = LinearEasing))
    )
    Box(
        modifier = modifier.drawBehind {
            val base = color.copy(alpha = 0.25f)
            val brush = Brush.linearGradient(
                colors = listOf(base, color.copy(alpha = 0.6f), base),
                start = Offset(size.width * (progress - 0.5f), 0f),
                end = Offset(size.width * (progress + 0.5f), size.height)
            )
            drawOutline(shape.createOutline(size, layoutDirection, this), brush)
        }
    )
}

/**
 * 列表加载时的骨架屏，尺寸与搜索结果卡片（ResultProjectLayout）保持一致
 */
@Composable
fun SkeletonList(modifier: Modifier = Modifier, showIcon: Boolean = true) {
    val line = RoundedCornerShape(7.dp)
    Column(
        modifier = modifier
            .fillMaxSize()
            .clipToBounds()
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .semantics { progressBarRangeInfo = ProgressBarRangeInfo.Indeterminate },
    ) {
        repeat(8) {
            Box(
                modifier = Modifier
                    .padding(vertical = 6.dp)
                    .fillMaxWidth()
                    .background(cardColor(), MaterialTheme.shapes.large)
                    .padding(all = 8.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    if (showIcon) ShimmerBox(Modifier.size(72.dp), shape = RoundedCornerShape(10.dp))
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        //标题 + 认证勾 + 平台标签
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ShimmerBox(Modifier.weight(5f).height(18.dp), shape = line)
                            ShimmerBox(Modifier.size(20.dp), shape = CircleShape)
                            Spacer(Modifier.weight(3f))
                            ShimmerBox(Modifier.width(88.dp).height(20.dp), shape = CircleShape)
                        }
                        //作者、下载量
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ShimmerBox(Modifier.size(14.dp), shape = CircleShape)
                            ShimmerBox(Modifier.width(72.dp).height(12.dp), shape = line)
                            Spacer(Modifier.width(6.dp))
                            ShimmerBox(Modifier.size(14.dp), shape = CircleShape)
                            ShimmerBox(Modifier.width(40.dp).height(12.dp), shape = line)
                        }
                        //简介
                        ShimmerBox(Modifier.fillMaxWidth(0.88f).height(14.dp), shape = line)
                        //标签
                        Row(
                            modifier = Modifier.fillMaxWidth(0.88f),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(0.8f, 1f, 0.9f, 1.3f).forEach {
                                ShimmerBox(Modifier.weight(it).height(14.dp), shape = line)
                            }
                        }
                    }
                }
                ShimmerBox(Modifier.align(Alignment.BottomEnd).size(32.dp), shape = CircleShape)
            }
        }
    }
}

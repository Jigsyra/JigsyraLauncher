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

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import com.movtery.zalithlauncher.ui.theme.glassTint
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SwitchColors
import androidx.compose.material3.SwitchDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.movtery.zalithlauncher.R

/**
 * Block switch (Minecraft style): two halves, a raised thumb covers one of them.
 * Off: thumb left, dark "O" right. On: primary "I" left, thumb right. Colors follow the theme.
 * [colors] is kept for API compatibility and unused.
 */
@Composable
fun DefaultSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    @Suppress("UNUSED_PARAMETER") colors: SwitchColors = SwitchDefaults.colors(),
    interactionSource: MutableInteractionSource? = null
) {
    val source = interactionSource ?: remember { MutableInteractionSource() }
    val scheme = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(2.dp)
    val backdrop = activeGlassBackdrop()

    val back by animateColorAsState(if (checked) scheme.primary else scheme.surfaceContainerHighest, label = "back")
    val mark by animateColorAsState(if (checked) scheme.onPrimary else scheme.onSurfaceVariant, label = "mark")
    val thumbX by animateDpAsState(if (checked) 24.dp else 0.dp, label = "thumbX")

    Box(
        modifier = modifier
            .size(width = 52.dp, height = 28.dp)
            .alpha(if (enabled) 1f else 0.4f)
            .clip(shape)
            .then(if (backdrop != null) Modifier.liquidGlass(backdrop, shape, if (checked) scheme.primary.copy(alpha = 0.55f) else glassTint())
                  else Modifier.background(back).border(2.dp, scheme.outline, shape))
            .padding(2.dp)
            .toggleable(
                value = checked,
                enabled = enabled,
                role = Role.Switch,
                interactionSource = source,
                indication = null,
                onValueChange = {
                    ClickSound.toggle()
                    onCheckedChange(it)
                }
            )
    ) {
        //the mark sits on the half the thumb does not cover
        Box(
            modifier = Modifier.align(if (checked) Alignment.CenterStart else Alignment.CenterEnd).size(24.dp),
            contentAlignment = Alignment.Center
        ) {
            if (checked) Box(Modifier.size(width = 3.dp, height = 12.dp).background(mark))
            else Box(Modifier.size(10.dp).border(2.dp, mark, CircleShape))
        }
        Box(
            modifier = Modifier
                .offset(x = thumbX)
                .size(width = 24.dp, height = 24.dp)
                .background(scheme.onSurface, shape)
                .border(1.dp, scheme.outline, shape)
        )
    }
}

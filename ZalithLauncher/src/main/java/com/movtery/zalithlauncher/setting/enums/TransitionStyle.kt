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

package com.movtery.zalithlauncher.setting.enums

import androidx.annotation.StringRes
import com.movtery.zalithlauncher.R

/** Screen transition styles */
enum class TransitionStyle(@StringRes val textRes: Int) {
    /** Slide from the side + slight scale (original) */
    DEFAULT(R.string.settings_launcher_transition_default),
    SLIDE_UP(R.string.settings_launcher_transition_slide_up),
    ZOOM(R.string.settings_launcher_transition_zoom),
    DEPTH(R.string.settings_launcher_transition_depth),
    POP(R.string.settings_launcher_transition_pop)
}

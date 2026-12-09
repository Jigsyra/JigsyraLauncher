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

package com.movtery.zalithlauncher.game.playtime

import com.tencent.mmkv.MMKV

/**
 * 总游玩时长（秒）。游戏运行在独立进程，所以必须用多进程模式的 MMKV。
 * shortcut: 只记录总时长，不分版本，需要时再按版本拆分。
 */
object PlaytimeStore {
    private const val KEY_TOTAL = "totalSeconds"
    private const val KEY_SESSIONS = "sessions"

    private val mmkv: MMKV by lazy { MMKV.mmkvWithID("playtime", MMKV.MULTI_PROCESS_MODE) }

    fun totalSeconds(): Long = mmkv.decodeLong(KEY_TOTAL, 0L)

    fun sessions(): Int = mmkv.decodeInt(KEY_SESSIONS, 0)

    fun addSeconds(seconds: Long) {
        mmkv.encode(KEY_TOTAL, totalSeconds() + seconds)
    }

    fun startSession() {
        mmkv.encode(KEY_SESSIONS, sessions() + 1)
    }
}

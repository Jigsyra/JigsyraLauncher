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

package com.movtery.zalithlauncher.ui.screens.content.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.movtery.zalithlauncher.BuildConfig
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.game.playtime.PlaytimeStore
import com.movtery.zalithlauncher.ui.components.BackgroundCard
import com.tencent.mmkv.MMKV
import kotlinx.coroutines.delay

/** 主页便签的存储，只在启动器进程里读写 */
private object NotepadStore {
    private val mmkv: MMKV by lazy { MMKV.mmkvWithID("home_notepad") }
    fun get(): String = mmkv.decodeString("text", "") ?: ""
    fun set(text: String) {
        mmkv.encode("text", text)
    }
}

/**
 * 更新日志。
 * shortcut: 写死在代码里，发版时手动加一条；条目多了再改成读 assets。
 */
private val changelog = listOf(
    "Plus" to listOf(
        "Updated to upstream ZalithLauncher2 2.9.3",
        "In-game download content for mods, resource packs, saves and shaders, without icons",
        "In-game installed list: toggle, delete, and reload resource packs with F3+T",
        "Update check for mods, resource packs, shaders, saves and datapacks",
        "Notepad, playtime and changelog cards on the home screen",
    ),
)

@Composable
private fun HomeInfoCard(content: @Composable () -> Unit) {
    BackgroundCard(
        modifier = Modifier.widthIn(max = 360.dp).fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            content = { content() }
        )
    }
}

@Composable
fun NotepadCard() = HomeInfoCard {
    var text by remember { mutableStateOf(NotepadStore.get()) }
    Text(
        text = stringResource(R.string.home_notepad_title),
        style = MaterialTheme.typography.titleMedium
    )
    OutlinedTextField(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        value = text,
        onValueChange = {
            text = it
            NotepadStore.set(it)
        },
        placeholder = { Text(stringResource(R.string.home_notepad_hint)) },
        minLines = 3,
        maxLines = 8
    )
}

@Composable
fun PlaytimeCard() = HomeInfoCard {
    //游戏在另一个进程里累加，这里定时重读
    val total by produceState(PlaytimeStore.totalSeconds()) {
        while (true) {
            value = PlaytimeStore.totalSeconds()
            delay(3_000)
        }
    }
    Text(
        text = stringResource(R.string.home_playtime_title),
        style = MaterialTheme.typography.titleMedium
    )
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = stringResource(R.string.home_playtime_value, (total / 3600).toInt(), (total / 60 % 60).toInt()),
            style = MaterialTheme.typography.headlineSmall
        )
    }
    Text(
        modifier = Modifier.alpha(0.7f),
        text = stringResource(R.string.home_playtime_sessions, PlaytimeStore.sessions()),
        style = MaterialTheme.typography.bodySmall
    )
}

@Composable
fun ChangelogCard() = HomeInfoCard {
    var expanded by remember { mutableStateOf(false) }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { expanded = !expanded },
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = stringResource(R.string.home_changelog_title),
            style = MaterialTheme.typography.titleMedium
        )
        Text(
            modifier = Modifier.alpha(0.7f),
            text = BuildConfig.VERSION_NAME,
            style = MaterialTheme.typography.labelMedium
        )
    }
    AnimatedVisibility(visible = expanded) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            changelog.forEach { (title, items) ->
                Text(text = title, style = MaterialTheme.typography.titleSmall)
                items.forEach { Text(text = "\u2022 $it", style = MaterialTheme.typography.bodySmall) }
            }
        }
    }
    if (!expanded) {
        Text(
            modifier = Modifier.alpha(0.7f),
            text = changelog.first().second.first(),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            style = MaterialTheme.typography.bodySmall
        )
    }
}

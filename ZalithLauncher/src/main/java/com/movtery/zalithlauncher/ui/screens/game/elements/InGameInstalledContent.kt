package com.movtery.zalithlauncher.ui.screens.game.elements

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.game.version.installed.Version
import com.movtery.zalithlauncher.game.version.mod.AllModReader
import com.movtery.zalithlauncher.game.version.mod.LocalMod
import com.movtery.zalithlauncher.game.version.mod.isDisabled
import com.movtery.zalithlauncher.game.version.resource_pack.parseResourcePack
import com.movtery.zalithlauncher.ui.AndroidStringText
import com.movtery.zalithlauncher.ui.androidText
import com.movtery.zalithlauncher.ui.screens.content.versions.elements.ByteArrayIcon
import com.movtery.zalithlauncher.ui.theme.cardColor
import com.movtery.zalithlauncher.utils.file.formatFileSize
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.text.DateFormat
import java.util.Date

enum class InstalledKind { MOD, RESOURCE_PACK, SHADER }

/** 一行已安装内容的展示数据 */
private class InstalledItem(
    val key: String,
    val icon: ByteArray?,
    val title: String,
    val subtitle: String,
    val description: String?,
    /** 非 null 表示可开关（仅模组） */
    val mod: LocalMod? = null,
)

/**
 * 游戏内已安装的 模组 / 资源包 / 光影包：图标 + 名称 + 版本/大小/作者/日期等详情。
 * shortcut: 资源包与光影只展示详情，不提供启用开关；模组开关重启后生效。
 */
@Composable
fun InstalledContent(
    version: Version,
    kind: InstalledKind,
    onToast: (AndroidStringText, Int) -> Unit
) {
    val scope = rememberCoroutineScope()
    var items by remember(kind) { mutableStateOf<List<InstalledItem>?>(null) }

    LaunchedEffect(kind) {
        items = withContext(Dispatchers.IO) { loadInstalled(version, kind) }
    }

    val defaultIcon = when (kind) {
        InstalledKind.MOD -> R.drawable.ic_extension_outlined
        InstalledKind.RESOURCE_PACK -> R.drawable.ic_unknown_pack
        InstalledKind.SHADER -> R.drawable.ic_lightbulb
    }

    Column(Modifier.fillMaxSize().padding(horizontal = 4.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        val list = items
        Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
            when {
                list == null -> CircularProgressIndicator()
                list.isEmpty() -> Text(stringResource(R.string.in_game_content_empty))
                else -> LazyColumn(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(list, key = { it.key }) { item ->
                        Surface(shape = RoundedCornerShape(20.dp), color = cardColor()) {
                            Row(
                                Modifier.fillMaxWidth().padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                ByteArrayIcon(
                                    modifier = Modifier.size(56.dp).clip(RoundedCornerShape(12.dp)),
                                    icon = item.icon,
                                    defaultIcon = defaultIcon
                                )
                                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(item.title, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(item.subtitle, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    item.description?.takeIf { it.isNotBlank() }?.let {
                                        Text(it, style = MaterialTheme.typography.bodySmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                    }
                                }
                                item.mod?.let { mod ->
                                    Switch(checked = !mod.file.isDisabled(), onCheckedChange = { on ->
                                        scope.launch(Dispatchers.IO) {
                                            if (on) mod.enable() else mod.disable()
                                            onToast(androidText(R.string.in_game_content_restart_needed), 0)
                                        }
                                    })
                                }
                            }
                        }
                    }
                }
            }
        }
        if (kind == InstalledKind.MOD) {
            Text(stringResource(R.string.in_game_content_restart_note), style = MaterialTheme.typography.bodySmall)
        }
    }
}

private suspend fun loadInstalled(version: Version, kind: InstalledKind): List<InstalledItem> {
    val gameDir = version.getGameDir()
    return when (kind) {
        InstalledKind.MOD -> AllModReader(File(gameDir, "mods")).readAllLocals().map { m ->
            InstalledItem(
                key = m.file.name,
                icon = m.icon,
                title = m.name.ifBlank { m.file.name },
                subtitle = listOfNotNull(
                    m.version,
                    m.loader.displayName,
                    formatFileSize(m.fileSize),
                    m.authors.takeIf { it.isNotEmpty() }?.joinToString(", ")
                ).joinToString(" · "),
                description = m.description,
                mod = m
            )
        }.sortedBy { it.title.lowercase() }

        InstalledKind.RESOURCE_PACK -> File(gameDir, "resourcepacks").listFiles().orEmpty().mapNotNull { f ->
            parseResourcePack(f)?.let { p ->
                InstalledItem(
                    key = f.name,
                    icon = p.icon,
                    title = p.displayName,
                    subtitle = listOfNotNull(
                        p.packFormat?.let { "pack_format $it" },
                        p.fileSize?.let { formatFileSize(it) },
                        if (p.isValid) null else "invalid"
                    ).joinToString(" · "),
                    description = p.description
                )
            }
        }.sortedBy { it.title.lowercase() }

        InstalledKind.SHADER -> File(gameDir, "shaderpacks").listFiles().orEmpty().map { f ->
            val size = if (f.isFile) formatFileSize(f.length()) else null
            InstalledItem(
                key = f.name,
                icon = null,
                title = if (f.isFile) f.nameWithoutExtension else f.name,
                subtitle = listOfNotNull(size, DateFormat.getDateInstance().format(Date(f.lastModified()))).joinToString(" · "),
                description = f.name.takeIf { f.isFile }
            )
        }.sortedBy { it.title.lowercase() }
    }
}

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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.TextButton
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.game.version.installed.Version
import com.movtery.zalithlauncher.game.version.mod.AllModReader
import com.movtery.zalithlauncher.game.version.mod.DISABLED_MOD_SUFFIX
import com.movtery.zalithlauncher.game.version.resource_pack.parseResourcePack
import com.movtery.zalithlauncher.ui.AndroidStringText
import com.movtery.zalithlauncher.ui.androidText
import com.movtery.zalithlauncher.ui.screens.content.versions.elements.ByteArrayIcon
import com.movtery.zalithlauncher.ui.theme.cardColor
import com.movtery.zalithlauncher.utils.file.formatFileSize
import com.movtery.zalithlauncher.isGameProcess
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.movtery.inputmap.keycodes.LwjglGlfwKeycode
import kotlinx.coroutines.delay
import org.lwjgl.glfw.CallbackBridge
import androidx.compose.material3.OutlinedButton
import java.io.File
import org.json.JSONArray
import java.text.DateFormat
import java.util.Date

/** 向游戏发送 F3+T，重载资源包（原版快捷键） */
suspend fun reloadResourcePacks() {
    CallbackBridge.sendKeyPress(LwjglGlfwKeycode.GLFW_KEY_F3.toInt(), 0, true)
    delay(40)
    CallbackBridge.sendKeyPress(LwjglGlfwKeycode.GLFW_KEY_T.toInt(), 0, true)
    delay(40)
    CallbackBridge.sendKeyPress(LwjglGlfwKeycode.GLFW_KEY_T.toInt(), 0, false)
    CallbackBridge.sendKeyPress(LwjglGlfwKeycode.GLFW_KEY_F3.toInt(), 0, false)
}

enum class InstalledKind { MOD, RESOURCE_PACK, SHADER }

/** 一行已安装内容的展示数据 */
private class InstalledItem(
    val key: String,
    val icon: ByteArray?,
    val title: String,
    val subtitle: String,
    val description: String?,
    /** 当前对应的文件（禁用时以 .disabled 结尾） */
    val file: File,
    /** 是否已启用：资源包以 options.txt 的 resourcePacks 为准，其余以文件名是否带 .disabled 为准 */
    val enabled: Boolean,
)

private const val DISABLED = DISABLED_MOD_SUFFIX

/**
 * 游戏内已安装的 模组 / 资源包 / 光影包：图标 + 名称 + 版本/大小/作者/日期等详情。
 * 开关通过给文件加/去掉 .disabled 后缀实现（与模组一致）：资源包需在游戏内重载（F3+T），其余需重启游戏。
 */
@Composable
fun InstalledContent(
    version: Version,
    kind: InstalledKind,
    onToast: (AndroidStringText, Int) -> Unit
) {
    val scope = rememberCoroutineScope()
    var items by remember(kind) { mutableStateOf<List<InstalledItem>?>(null) }
    var refresh by remember { mutableIntStateOf(0) }
    var toDelete by remember { mutableStateOf<InstalledItem?>(null) }

    LaunchedEffect(kind, refresh) {
        //a bad file must not crash the screen (an uncaught error here would close the game)
        items = try {
            withContext(Dispatchers.IO) { loadInstalled(version, kind) }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            emptyList()
        }
    }

    toDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { toDelete = null },
            title = { Text(stringResource(R.string.generic_delete)) },
            text = { Text(target.title) },
            confirmButton = {
                TextButton(onClick = {
                    toDelete = null
                    scope.launch(Dispatchers.IO) {
                        target.file.deleteRecursively()
                        refresh++
                        if (kind == InstalledKind.RESOURCE_PACK) reloadResourcePacks()
                    }
                }) { Text(stringResource(R.string.generic_delete)) }
            },
            dismissButton = { TextButton(onClick = { toDelete = null }) { Text(stringResource(R.string.generic_cancel)) } }
        )
    }

    val defaultIcon = when (kind) {
        InstalledKind.MOD -> R.drawable.ic_extension_outlined
        InstalledKind.RESOURCE_PACK -> R.drawable.ic_unknown_pack
        InstalledKind.SHADER -> R.drawable.ic_lightbulb
    }

    Column(Modifier.fillMaxSize().padding(horizontal = 4.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        val list = items
        if (kind == InstalledKind.RESOURCE_PACK) {
            OutlinedButton(onClick = {
                scope.launch {
                    reloadResourcePacks()
                    onToast(androidText(R.string.in_game_content_reloaded), 0)
                }
            }) { Text(stringResource(R.string.in_game_content_reload)) }
        }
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
                                Switch(checked = item.enabled, enabled = kind != InstalledKind.RESOURCE_PACK, onCheckedChange = { on ->
                                    scope.launch(Dispatchers.IO) {
                                        val f = item.file
                                        val target = File(f.parentFile, if (on) f.name.removeSuffix(DISABLED) else f.name + DISABLED)
                                        if (f.renameTo(target)) {
                                            refresh++
                                            onToast(androidText(R.string.in_game_content_restart_needed), 0)
                                        }
                                    }
                                })
                                IconButton(onClick = { toDelete = item }) {
                                    Icon(painterResource(R.drawable.ic_delete_outlined), stringResource(R.string.generic_delete))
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
        if (kind == InstalledKind.RESOURCE_PACK) {
            Text(stringResource(R.string.in_game_content_pack_note), style = MaterialTheme.typography.bodySmall)
        }
    }
}

private suspend fun loadInstalled(version: Version, kind: InstalledKind): List<InstalledItem> {
    val gameDir = version.getGameDir()
    return when (kind) {
        InstalledKind.MOD -> AllModReader(File(gameDir, "mods")).readAllLocals().map { m ->
            InstalledItem(
                key = m.file.name,
                //shortcut: no mod icons inside the game, hundreds of icon byte arrays share RAM with the JVM; peak while reading remains
                icon = if (isGameProcess()) null else m.icon,
                title = m.name.ifBlank { m.file.name },
                subtitle = listOfNotNull(
                    m.version,
                    m.loader.displayName,
                    formatFileSize(m.fileSize),
                    m.authors.takeIf { it.isNotEmpty() }?.joinToString(", ")
                ).joinToString(" · "),
                description = m.description,
                file = m.file,
                enabled = !m.file.name.endsWith(DISABLED)
            )
        }.sortedBy { it.title.lowercase() }

        InstalledKind.RESOURCE_PACK -> File(gameDir, "resourcepacks").listFiles().orEmpty().let { files ->
          val selected = selectedResourcePacks(gameDir)
          files.mapNotNull { f ->
            if (f.name.endsWith(DISABLED)) return@mapNotNull InstalledItem(
                key = f.name, icon = null, title = f.name.removeSuffix(DISABLED).substringBeforeLast('.'),
                subtitle = "disabled", description = null, file = f, enabled = false
            )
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
                    description = p.description,
                    file = f,
                    enabled = "file/${f.name}" in selected
                )
            }
          }.sortedWith(compareByDescending<InstalledItem> { it.enabled }.thenBy { it.title.lowercase() })
        }

        InstalledKind.SHADER -> File(gameDir, "shaderpacks").listFiles().orEmpty().map { f ->
            val size = if (f.isFile) formatFileSize(f.length()) else null
            InstalledItem(
                key = f.name,
                icon = null,
                title = f.name.removeSuffix(DISABLED).let { n -> if (f.isFile) n.substringBeforeLast('.') else n },
                subtitle = listOfNotNull(size, DateFormat.getDateInstance().format(Date(f.lastModified()))).joinToString(" · "),
                description = f.name.takeIf { f.isFile },
                file = f,
                enabled = !f.name.endsWith(DISABLED)
            )
        }.sortedBy { it.title.lowercase() }
    }
}

/** options.txt 里当前选中的资源包 id（如 "file/xxx.zip"）；游戏内「资源包」界面点完成后才会写入 */
private fun selectedResourcePacks(gameDir: File): Set<String> = runCatching {
    val line = File(gameDir, "options.txt").readLines().firstOrNull { it.startsWith("resourcePacks:") }
        ?: return@runCatching emptySet<String>()
    val arr = JSONArray(line.removePrefix("resourcePacks:"))
    (0 until arr.length()).map { arr.getString(it) }.toSet()
}.getOrDefault(emptySet())

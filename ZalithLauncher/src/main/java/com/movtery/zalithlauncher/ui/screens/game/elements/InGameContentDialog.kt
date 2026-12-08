package com.movtery.zalithlauncher.ui.screens.game.elements

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.ImeAction
import com.movtery.zalithlauncher.ui.screens.content.download.addon.elements.ResultProjectLayout
import com.movtery.zalithlauncher.ui.screens.content.elements.SideBarColumn
import com.movtery.zalithlauncher.ui.screens.content.elements.SideBarRow
import com.movtery.zalithlauncher.ui.screens.content.elements.SideBarSection
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.game.download.addon.downloadSingleForVersions
import com.movtery.zalithlauncher.game.download.addon.platform.Platform
import com.movtery.zalithlauncher.game.download.addon.platform.PlatformClasses
import com.movtery.zalithlauncher.game.download.addon.platform.PlatformSearchData
import com.movtery.zalithlauncher.game.download.addon.platform.PlatformSearchFilter
import com.movtery.zalithlauncher.game.download.addon.platform.getVersions
import com.movtery.zalithlauncher.game.download.addon.platform.searchAddons
import com.movtery.zalithlauncher.game.version.installed.Version
import com.movtery.zalithlauncher.game.version.mod.DISABLED_MOD_SUFFIX
import com.movtery.zalithlauncher.game.version.mod.isDisabled
import com.movtery.zalithlauncher.game.version.saves.unpackSaveZip
import com.movtery.zalithlauncher.ui.AndroidStringText
import com.movtery.zalithlauncher.ui.androidText
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

private class ContentTab(val classes: PlatformClasses, val icon: Int, val label: Int)

private val tabs = listOf(
    ContentTab(PlatformClasses.MOD, R.drawable.ic_extension_outlined, R.string.download_category_mod),
    ContentTab(PlatformClasses.RESOURCE_PACK, R.drawable.ic_format_paint_outlined, R.string.download_category_resource_pack),
    ContentTab(PlatformClasses.SAVES, R.drawable.ic_public, R.string.download_category_saves),
    ContentTab(PlatformClasses.SHADERS, R.drawable.ic_lightbulb, R.string.download_category_shaders),
)

/**
 * 游戏内下载 模组/资源包/存档/光影，并可开关已安装的模组。
 * shortcut: 只下载最新的兼容版本、不处理依赖；模组开关与新模组都要重启游戏才生效（JVM 无法热加载）。
 */
@Composable
fun InGameContentDialog(
    version: Version,
    onDismiss: () -> Unit,
    onToast: (AndroidStringText, Int) -> Unit
) {
    val scope = rememberCoroutineScope()
    var tab by remember { mutableIntStateOf(0) }
    var query by remember { mutableStateOf("") }
    var searching by remember { mutableStateOf(false) }
    val results = remember { mutableStateListOf<PlatformSearchData>() }
    var modsRefresh by remember { mutableIntStateOf(0) }
    val classes = tabs[tab].classes
    //搜索 Modrinth 为主；存档仅 CurseForge 有
    val platform = if (classes == PlatformClasses.SAVES) Platform.CURSEFORGE else Platform.MODRINTH
    val mcVersion = version.getVersionInfo()?.minecraftVersion
    val loader = version.getVersionInfo()?.primaryLoader?.loader?.displayName

    fun search() {
        searching = true
        scope.launch {
            searchAddons(
                searchPlatform = platform,
                searchFilter = PlatformSearchFilter(searchName = query, gameVersion = mcVersion ?: ""),
                platformClasses = classes,
                onSuccess = { r ->
                    results.clear()
                    results.addAll(r.getAddonPage(classes).data.map { it.first })
                },
                onError = { onToast(androidText(R.string.in_game_content_failed), 1) }
            )
            searching = false
        }
    }

    LaunchedEffect(tab) { results.clear(); search() }

    fun download(item: PlatformSearchData) {
        scope.launch {
            val picked = runCatching {
                getVersions(item.platformId(), item.platform())
                    .sortedByDescending { it.platformDatePublished() }
                    // CurseForge 版本必须先 initFile，否则读取字段会抛 lateinit 异常
                    .filter { v -> v.initFile(item.platformId()) }
                    .filter { v -> mcVersion == null || v.platformGameVersion().contains(mcVersion) }
                    .filter { v ->
                        classes != PlatformClasses.MOD || loader == null ||
                            v.platformLoaders().any { it.getDisplayName().equals(loader, true) }
                    }
                    .firstOrNull()
            }.getOrNull()
            if (picked == null) {
                onToast(androidText(R.string.in_game_content_no_version), 1)
                return@launch
            }
            onToast(androidText(R.string.in_game_content_downloading, picked.platformFileName()), 0)
            downloadSingleForVersions(
                version = picked,
                versions = listOf(version),
                folder = classes.versionFolder.folderName,
                onFileCopied = { file, folder ->
                    if (classes == PlatformClasses.SAVES) unpackSaveZip(file, folder)
                    onToast(androidText(R.string.in_game_content_done, picked.platformFileName()), 0)
                    modsRefresh++
                },
                submitError = { onToast(androidText(R.string.in_game_content_failed), 1) }
            )
        }
    }

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(
            modifier = Modifier.fillMaxWidth(0.9f).fillMaxHeight(0.9f),
            shape = MaterialTheme.shapes.extraLarge,
            tonalElevation = 6.dp
        ) {
            Row(Modifier.padding(12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                SideBarColumn(Modifier.width(168.dp)) {
                    SideBarSection(R.string.sidebar_group_content) {
                        tabs.forEachIndexed { i, t ->
                            SideBarRow(
                                selected = i == tab,
                                onClick = { tab = i },
                                icon = { Icon(painterResource(t.icon), null) },
                                label = stringResource(t.label)
                            )
                        }
                    }
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surfaceContainerLow) {
                        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                            BasicTextField(
                                modifier = Modifier.weight(1f).padding(vertical = 14.dp),
                                value = query,
                                onValueChange = { query = it },
                                singleLine = true,
                                textStyle = MaterialTheme.typography.bodyLarge.copy(color = MaterialTheme.colorScheme.onSurface),
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                                keyboardActions = KeyboardActions(onSearch = { search() }),
                                decorationBox = { inner ->
                                    if (query.isEmpty()) Text(stringResource(R.string.in_game_content_search), color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    inner()
                                }
                            )
                            IconButton(enabled = !searching, onClick = { search() }) {
                                Icon(painterResource(R.drawable.ic_search), stringResource(R.string.in_game_content_search))
                            }
                        }
                    }
                    LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(results.toList(), key = { it.platformId() }) { item ->
                            ResultProjectLayout(
                                modifier = Modifier.fillMaxWidth(),
                                platform = item.platform(),
                                title = item.platformTitle(),
                                description = item.platformDescription(),
                                iconUrl = item.platformIconUrl(),
                                authors = item.platformAuthors(),
                                downloads = item.platformDownloadCount(),
                                modloaders = item.platformModLoaders(),
                                categories = item.platformCategories(classes)?.sortedBy { it.index() },
                                followsCount = item.platformFollows(),
                                onQuickDownload = { download(item) },
                                onClick = { download(item) }
                            )
                        }
                        if (classes == PlatformClasses.MOD) {
                            item { Text(stringResource(R.string.in_game_content_installed_mods), style = MaterialTheme.typography.titleSmall) }
                            items(installedMods(version, modsRefresh), key = { it.name }) { file ->
                                var disabled by remember(file) { mutableStateOf(file.isDisabled()) }
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        modifier = Modifier.weight(1f),
                                        text = file.name.removeSuffix(DISABLED_MOD_SUFFIX),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Switch(checked = !disabled, onCheckedChange = { on ->
                                        scope.launch {
                                            val target = if (on) File(file.parentFile, file.name.removeSuffix(DISABLED_MOD_SUFFIX))
                                            else File(file.parentFile, file.name + DISABLED_MOD_SUFFIX)
                                            val ok = withContext(Dispatchers.IO) { file.renameTo(target) }
                                            if (ok) {
                                                disabled = !on
                                                modsRefresh++
                                                onToast(androidText(R.string.in_game_content_restart_needed), 0)
                                            }
                                        }
                                    })
                                }
                            }
                        }
                    }
                    Text(stringResource(R.string.in_game_content_restart_note), style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}

private fun installedMods(version: Version, @Suppress("UNUSED_PARAMETER") refresh: Int): List<File> =
    File(version.getGameDir(), "mods").listFiles { f ->
        f.isFile && (f.name.endsWith(".jar", true) || f.name.endsWith(".jar$DISABLED_MOD_SUFFIX", true))
    }.orEmpty().sortedBy { it.name.lowercase() }

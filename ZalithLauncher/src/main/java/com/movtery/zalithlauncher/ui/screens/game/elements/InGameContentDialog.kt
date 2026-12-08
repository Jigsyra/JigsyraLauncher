package com.movtery.zalithlauncher.ui.screens.game.elements

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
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

private val tabs = listOf(
    PlatformClasses.MOD to R.string.in_game_content_mod,
    PlatformClasses.RESOURCE_PACK to R.string.in_game_content_resource_pack,
    PlatformClasses.SAVES to R.string.in_game_content_saves,
    PlatformClasses.SHADERS to R.string.in_game_content_shader,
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
    val classes = tabs[tab].first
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

    fun download(item: PlatformSearchData) {
        scope.launch {
            val picked = runCatching {
                getVersions(item.platformId(), item.platform())
                    .filter { v -> mcVersion == null || v.platformGameVersion().contains(mcVersion) }
                    .filter { v ->
                        classes != PlatformClasses.MOD || loader == null ||
                            v.platformLoaders().any { it.getDisplayName().equals(loader, true) }
                    }
                    .maxByOrNull { it.platformDatePublished() }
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
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                PrimaryScrollableTabRow(selectedTabIndex = tab, edgePadding = 0.dp) {
                    tabs.forEachIndexed { i, (_, label) ->
                        Tab(selected = i == tab, onClick = { tab = i; results.clear() }, text = { Text(stringResource(label)) })
                    }
                }
                OutlinedTextField(
                    modifier = Modifier.fillMaxWidth(),
                    value = query,
                    onValueChange = { query = it },
                    singleLine = true,
                    label = { Text(stringResource(R.string.in_game_content_search)) },
                    trailingIcon = {
                        Text(
                            modifier = Modifier.clickable(enabled = !searching) { search() }.padding(12.dp),
                            text = stringResource(R.string.in_game_content_search)
                        )
                    }
                )
                LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(results.toList(), key = { it.platformId() }) { item ->
                        Column(Modifier.fillMaxWidth().clickable { download(item) }.padding(8.dp)) {
                            Text(item.platformTitle(), style = MaterialTheme.typography.titleSmall)
                            Text(
                                item.platformDescription(),
                                style = MaterialTheme.typography.bodySmall,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    if (classes == PlatformClasses.MOD) {
                        item { Text(stringResource(R.string.in_game_content_installed_mods), style = MaterialTheme.typography.titleSmall) }
                        items(installedMods(version, modsRefresh), key = { it.name }) { file ->
                            var disabled by remember(file) { mutableStateOf(file.isDisabled()) }
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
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

private fun installedMods(version: Version, @Suppress("UNUSED_PARAMETER") refresh: Int): List<File> =
    File(version.getGameDir(), "mods").listFiles { f ->
        f.isFile && (f.name.endsWith(".jar", true) || f.name.endsWith(".jar$DISABLED_MOD_SUFFIX", true))
    }.orEmpty().sortedBy { it.name.lowercase() }

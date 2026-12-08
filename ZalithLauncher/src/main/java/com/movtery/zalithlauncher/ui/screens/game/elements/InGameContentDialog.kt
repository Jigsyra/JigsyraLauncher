package com.movtery.zalithlauncher.ui.screens.game.elements

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.game.download.addon.platform.PlatformClasses
import com.movtery.zalithlauncher.game.download.addon.platform.PlatformSearchData
import com.movtery.zalithlauncher.game.download.addon.quick.toQuickDownloadRequest
import com.movtery.zalithlauncher.game.version.installed.Version
import com.movtery.zalithlauncher.game.version.mod.DISABLED_MOD_SUFFIX
import com.movtery.zalithlauncher.game.version.mod.isDisabled
import com.movtery.zalithlauncher.ui.AndroidStringText
import com.movtery.zalithlauncher.ui.androidText
import com.movtery.zalithlauncher.ui.screens.NestedNavKey
import com.movtery.zalithlauncher.ui.screens.NormalNavKey
import com.movtery.zalithlauncher.ui.screens.content.download.addon.elements.QuickDownloadOperation
import com.movtery.zalithlauncher.ui.screens.content.download.addon.search.SearchModScreen
import com.movtery.zalithlauncher.ui.screens.content.download.addon.search.SearchResourcePackScreen
import com.movtery.zalithlauncher.ui.screens.content.download.addon.search.SearchSavesScreen
import com.movtery.zalithlauncher.ui.screens.content.download.addon.search.SearchShadersScreen
import com.movtery.zalithlauncher.ui.screens.content.elements.SideBarColumn
import com.movtery.zalithlauncher.ui.screens.content.elements.SideBarRow
import com.movtery.zalithlauncher.ui.screens.content.elements.SideBarSection
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

private class ContentTab(val classes: PlatformClasses?, val icon: Int, val label: Int)

private val tabs = listOf(
    ContentTab(PlatformClasses.MOD, R.drawable.ic_extension_outlined, R.string.download_category_mod),
    ContentTab(PlatformClasses.RESOURCE_PACK, R.drawable.ic_format_paint_outlined, R.string.download_category_resource_pack),
    ContentTab(PlatformClasses.SAVES, R.drawable.ic_public, R.string.download_category_saves),
    ContentTab(PlatformClasses.SHADERS, R.drawable.ic_lightbulb, R.string.download_category_shaders),
    ContentTab(null, R.drawable.ic_build_outlined, R.string.in_game_content_installed_mods),
)

/**
 * 游戏内下载 模组/资源包/存档/光影：直接复用启动器下载页的搜索屏幕（过滤器、分页、快捷下载），
 * 并可开关已安装的模组。
 * shortcut: 模组的开关与新模组都要重启游戏才生效（JVM 无法热加载）；下载目标由快捷下载对话框选择，不限于当前版本。
 */
@Composable
fun InGameContentDialog(
    version: Version,
    onDismiss: () -> Unit,
    onToast: (AndroidStringText, Int) -> Unit
) {
    var tab by remember { mutableIntStateOf(0) }
    var quickOperation by remember { mutableStateOf<QuickDownloadOperation>(QuickDownloadOperation.None) }
    QuickDownloadOperation(
        operation = quickOperation,
        changeOperation = { quickOperation = it },
        submitError = { onToast(androidText(R.string.in_game_content_failed), 1) }
    )

    //搜索屏幕通过「屏幕 Key == 当前 Key」判断可见性，这里让两者相同即可
    val downloadKey = remember { NestedNavKey.Download() }
    val onQuick: (PlatformClasses) -> (PlatformSearchData) -> Unit = { classes ->
        { data ->
            data.toQuickDownloadRequest(classes)?.let { quickOperation = QuickDownloadOperation.SelectVersion(it) }
        }
    }

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(
            modifier = Modifier.fillMaxWidth(0.96f).fillMaxHeight(0.92f),
            shape = MaterialTheme.shapes.extraLarge,
            tonalElevation = 6.dp
        ) {
            Row(Modifier.padding(start = 12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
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
                Box(Modifier.weight(1f).fillMaxSize()) {
                    when (tabs[tab].classes) {
                        PlatformClasses.MOD -> {
                            val key = remember { NestedNavKey.DownloadMod() }
                            SearchModScreen(
                                mainScreenKey = downloadKey,
                                downloadScreenKey = key,
                                downloadModScreenKey = key,
                                downloadModScreenCurrentKey = NormalNavKey.SearchMod,
                                onQuickDownload = onQuick(PlatformClasses.MOD)
                            )
                        }
                        PlatformClasses.RESOURCE_PACK -> {
                            val key = remember { NestedNavKey.DownloadResourcePack() }
                            SearchResourcePackScreen(
                                mainScreenKey = downloadKey,
                                downloadScreenKey = key,
                                downloadResourcePackScreenKey = key,
                                downloadResourcePackScreenCurrentKey = NormalNavKey.SearchResourcePack,
                                onQuickDownload = onQuick(PlatformClasses.RESOURCE_PACK)
                            )
                        }
                        PlatformClasses.SAVES -> {
                            val key = remember { NestedNavKey.DownloadSaves() }
                            SearchSavesScreen(
                                mainScreenKey = downloadKey,
                                downloadScreenKey = key,
                                downloadSavesScreenKey = key,
                                downloadSavesScreenCurrentKey = NormalNavKey.SearchSaves,
                                onQuickDownload = onQuick(PlatformClasses.SAVES)
                            )
                        }
                        PlatformClasses.SHADERS -> {
                            val key = remember { NestedNavKey.DownloadShaders() }
                            SearchShadersScreen(
                                mainScreenKey = downloadKey,
                                downloadScreenKey = key,
                                downloadShadersScreenKey = key,
                                downloadShadersScreenCurrentKey = NormalNavKey.SearchShaders,
                                onQuickDownload = onQuick(PlatformClasses.SHADERS)
                            )
                        }
                        else -> InstalledMods(version, onToast)
                    }
                }
            }
        }
    }
}

@Composable
private fun InstalledMods(version: Version, onToast: (AndroidStringText, Int) -> Unit) {
    val scope = rememberCoroutineScope()
    var refresh by remember { mutableIntStateOf(0) }
    val mods = remember(refresh) {
        File(version.getGameDir(), "mods").listFiles { f ->
            f.isFile && (f.name.endsWith(".jar", true) || f.name.endsWith(".jar$DISABLED_MOD_SUFFIX", true))
        }.orEmpty().sortedBy { it.name.lowercase() }
    }
    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            items(mods, key = { it.name }) { file ->
                val disabled = file.isDisabled()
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
                            if (withContext(Dispatchers.IO) { file.renameTo(target) }) {
                                refresh++
                                onToast(androidText(R.string.in_game_content_restart_needed), 0)
                            }
                        }
                    })
                }
            }
        }
        Text(stringResource(R.string.in_game_content_restart_note), style = MaterialTheme.typography.bodySmall)
    }
}

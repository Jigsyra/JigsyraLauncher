package com.movtery.zalithlauncher.ui.screens.game.elements

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.platform.LocalContext
import com.movtery.zalithlauncher.coroutine.Task
import com.movtery.zalithlauncher.ui.toAndroidString
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.RectangleShape
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.movtery.zalithlauncher.coroutine.TaskSystem
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import com.movtery.zalithlauncher.ui.components.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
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
import com.movtery.zalithlauncher.viewmodel.EventViewModel
import com.movtery.zalithlauncher.viewmodel.ErrorViewModel
import com.movtery.zalithlauncher.ui.screens.content.download.DownloadShadersScreen
import com.movtery.zalithlauncher.ui.screens.content.download.DownloadSavesScreen
import com.movtery.zalithlauncher.ui.screens.content.download.DownloadResourcePackScreen
import com.movtery.zalithlauncher.ui.screens.content.download.DownloadModScreen
import com.movtery.zalithlauncher.ui.screens.TitledNavKey
import com.movtery.zalithlauncher.game.version.installed.VersionsManager
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.WindowInsets
import androidx.activity.compose.BackHandler
import com.movtery.zalithlauncher.ui.theme.backgroundColor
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
import com.movtery.zalithlauncher.ui.screens.content.download.addon.elements.LocalHideResultDescription
import com.movtery.zalithlauncher.ui.screens.content.download.addon.elements.QuickDownloadOperation
import com.movtery.zalithlauncher.ui.screens.content.download.NewsScreen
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

private class ContentTab(val classes: PlatformClasses?, val installed: InstalledKind?, val icon: Int, val label: Int)

/** 下载分组 */
private val downloadTabs = listOf(
    ContentTab(PlatformClasses.MOD, null, R.drawable.ic_extension_outlined, R.string.download_category_mod),
    ContentTab(PlatformClasses.RESOURCE_PACK, null, R.drawable.ic_format_paint_outlined, R.string.download_category_resource_pack),
    ContentTab(PlatformClasses.SAVES, null, R.drawable.ic_public, R.string.download_category_saves),
    ContentTab(PlatformClasses.SHADERS, null, R.drawable.ic_lightbulb, R.string.download_category_shaders),
    //no classes and no installed kind: the news and changelog page
    ContentTab(null, null, R.drawable.ic_article_outlined, R.string.download_category_news),
)

/** 已安装分组 */
private val installedTabs = listOf(
    ContentTab(null, InstalledKind.MOD, R.drawable.ic_extension_outlined, R.string.in_game_content_installed_mods),
    ContentTab(null, InstalledKind.RESOURCE_PACK, R.drawable.ic_format_paint_outlined, R.string.in_game_content_installed_resource_packs),
    ContentTab(null, InstalledKind.SHADER, R.drawable.ic_lightbulb, R.string.in_game_content_installed_shaders),
)

private val tabs = downloadTabs + installedTabs

/**
 * 游戏内下载 模组/资源包/存档/光影：直接复用启动器下载页的搜索屏幕（过滤器、分页、快捷下载），
 * 并可开关已安装的模组。
 * shortcut: 模组的开关与新模组都要重启游戏才生效（JVM 无法热加载）；下载目标由快捷下载对话框选择，不限于当前版本。
 */
@Composable
fun InGameContentDialog(
    version: Version,
    eventViewModel: EventViewModel,
    onDismiss: () -> Unit,
    onToast: (AndroidStringText, Int) -> Unit
) {
    var tab by remember { mutableIntStateOf(0) }
    val uriHandler = androidx.compose.ui.platform.LocalUriHandler.current
    val submitError: (ErrorViewModel.ThrowableMessage) -> Unit = { onToast(androidText(R.string.in_game_content_failed), 1) }

    //复用启动器的 Download*Screen（详情页、已安装标记、快捷下载），屏幕通过「屏幕 Key == 当前 Key」判断可见性
    val downloadKey = remember { NestedNavKey.Download() }
    val modKey = remember { NestedNavKey.DownloadMod() }
    val packKey = remember { NestedNavKey.DownloadResourcePack() }
    val savesKey = remember { NestedNavKey.DownloadSaves() }
    val shadersKey = remember { NestedNavKey.DownloadShaders() }
    var modCurrent by remember { mutableStateOf<TitledNavKey?>(null) }
    var packCurrent by remember { mutableStateOf<TitledNavKey?>(null) }
    var savesCurrent by remember { mutableStateOf<TitledNavKey?>(null) }
    var shadersCurrent by remember { mutableStateOf<TitledNavKey?>(null) }

    //已安装标记需要当前版本；游戏进程里 VersionsManager 默认没有加载
    LaunchedEffect(Unit) {
        if (VersionsManager.currentVersion.value == null) VersionsManager.refresh("InGameContentDialog")
    }

    //详情页里返回上一级，否则关闭对话框
    val detailStack = when (tabs[tab].classes) {
        PlatformClasses.MOD -> modKey.backStack
        PlatformClasses.RESOURCE_PACK -> packKey.backStack
        PlatformClasses.SAVES -> savesKey.backStack
        PlatformClasses.SHADERS -> shadersKey.backStack
        else -> null
    }
    val goBack = {
        if (detailStack != null && detailStack.size > 1) detailStack.removeLastOrNull() else onDismiss()
    }
    BackHandler(onBack = { goBack() })

    //正在进行的下载任务数（任务结束后会从列表移除）
    val running by TaskSystem.tasksFlow.collectAsStateWithLifecycle()

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            shape = RectangleShape,
            color = backgroundColor() //与启动器页面同底色，卡片才有层次
        ) {
            Box(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Vertical))) {
                Column(Modifier.fillMaxSize()) {
                    //标题栏
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(40.dp)
                            .padding(start = 8.dp, end = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(modifier = Modifier.size(36.dp), onClick = { goBack() }) {
                            Icon(
                                modifier = Modifier.size(20.dp),
                                painter = painterResource(R.drawable.ic_close),
                                contentDescription = stringResource(R.string.generic_close)
                            )
                        }
                        Text(
                            modifier = Modifier.padding(start = 4.dp),
                            text = tabs[tab].let { t ->
                                //"Download - Mod" / "Installed - Mod", same wording as the launcher pages
                                val category = when (t.installed) {
                                    InstalledKind.MOD -> R.string.download_category_mod
                                    InstalledKind.RESOURCE_PACK -> R.string.download_category_resource_pack
                                    InstalledKind.SHADER -> R.string.download_category_shaders
                                    null -> t.label
                                }
                                if (t.classes == null && t.installed == null) return@let stringResource(t.label)
                                stringResource(
                                    if (t.installed == null) R.string.in_game_content_title_download else R.string.in_game_content_title_installed,
                                    stringResource(category)
                                )
                            },
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                    //与启动器下载页一致：侧栏左侧 12dp，内容区紧贴侧栏，间距由各页面自身提供
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .padding(start = 12.dp)
                    ) {
                        SideBarColumn(Modifier.fillMaxHeight(), width = 168.dp, collapsible = true) {
                            listOf(
                                R.string.sidebar_group_content to downloadTabs,
                                R.string.in_game_content_group_installed to installedTabs
                            ).forEach { (title, group) ->
                                SideBarSection(title) {
                                    group.forEach { t ->
                                        val i = tabs.indexOf(t)
                                        SideBarRow(
                                            selected = i == tab,
                                            onClick = { tab = i },
                                            icon = { Icon(painterResource(t.icon), stringResource(t.label)) },
                                            label = stringResource(t.label)
                                        )
                                    }
                                }
                            }
                        }
                        Box(Modifier.weight(1f).fillMaxHeight()) {
                            run {
                                val installedKind = tabs[tab].installed
                                if (installedKind != null) {
                                    InstalledContent(version, installedKind, onToast)
                                } else {
                                    CompositionLocalProvider(LocalHideResultDescription provides true) {
                                    when (tabs[tab].classes) {
                                        PlatformClasses.MOD -> DownloadModScreen(
                                            key = modKey,
                                            mainScreenKey = downloadKey,
                                            downloadScreenKey = modKey,
                                            downloadModScreenKey = modCurrent,
                                            onCurrentKeyChange = { modCurrent = it },
                                            submitError = submitError,
                                            eventViewModel = eventViewModel
                                        )
                                        PlatformClasses.RESOURCE_PACK -> DownloadResourcePackScreen(
                                            key = packKey,
                                            mainScreenKey = downloadKey,
                                            downloadScreenKey = packKey,
                                            downloadResourcePackScreenKey = packCurrent,
                                            onCurrentKeyChange = { packCurrent = it },
                                            submitError = submitError,
                                            eventViewModel = eventViewModel
                                        )
                                        PlatformClasses.SAVES -> DownloadSavesScreen(
                                            key = savesKey,
                                            mainScreenKey = downloadKey,
                                            downloadScreenKey = savesKey,
                                            downloadSavesScreenKey = savesCurrent,
                                            onCurrentKeyChange = { savesCurrent = it },
                                            submitError = submitError,
                                            eventViewModel = eventViewModel
                                        )
                                        PlatformClasses.SHADERS -> DownloadShadersScreen(
                                            key = shadersKey,
                                            mainScreenKey = downloadKey,
                                            downloadScreenKey = shadersKey,
                                            downloadShadersScreenKey = shadersCurrent,
                                            onCurrentKeyChange = { shadersCurrent = it },
                                            submitError = submitError,
                                            eventViewModel = eventViewModel
                                        )
                                        else -> NewsScreen(openLink = { uriHandler.openUri(it) })
                                    }
                                    }
                                }
                            }
                        }
                    }
                }
                // shortcut: pill dimatikan sementara untuk bisect force close saat Install; nyalakan lagi bila bukan penyebab
                if (SHOW_DOWNLOAD_PILL) DownloadPill(
                    modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 16.dp),
                    tasks = running
                )
            }
        }
    }
}

private const val SHOW_DOWNLOAD_PILL = false

/** 下载进行中：底部悬浮胶囊，弹跳的下载图标 + 当前任务信息 + 进度条，进出带弹簧动画 */
@Composable
private fun DownloadPill(modifier: Modifier, tasks: List<Task>) {
    val context = LocalContext.current
    //结束后列表变空，保留最后一个任务，退出动画期间内容不会消失
    var shown by remember { mutableStateOf<Task?>(null) }
    tasks.firstOrNull()?.let { shown = it }
    AnimatedVisibility(
        modifier = modifier,
        visible = tasks.isNotEmpty(),
        enter = slideInVertically(spring(dampingRatio = Spring.DampingRatioMediumBouncy)) { it * 2 } + fadeIn(),
        exit = slideOutVertically { it * 2 } + fadeOut()
    ) {
        val task = shown ?: return@AnimatedVisibility
        val progress by task.progress.collectAsStateWithLifecycle()
        val message by task.message.collectAsStateWithLifecycle()
        val animatedProgress by animateFloatAsState(progress.coerceAtLeast(0f), label = "progress")
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            shadowElevation = 12.dp,
        ) {
            Column(Modifier.width(300.dp).padding(horizontal = 18.dp, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Icon(
                        modifier = Modifier.size(26.dp),
                        painter = painterResource(R.drawable.ic_download),
                        contentDescription = null
                    )
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.in_game_content_downloading_n, tasks.size),
                            style = MaterialTheme.typography.titleSmall
                        )
                        message?.let {
                            Text(
                                text = it.toAndroidString(context),
                                style = MaterialTheme.typography.bodySmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    if (progress >= 0f) {
                        Text("${(progress * 100).toInt()}%", style = MaterialTheme.typography.titleMedium)
                    }
                }
                if (progress >= 0f) {
                    LinearProgressIndicator(progress = { animatedProgress }, modifier = Modifier.fillMaxWidth())
                } else {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                }
            }
        }
    }
}

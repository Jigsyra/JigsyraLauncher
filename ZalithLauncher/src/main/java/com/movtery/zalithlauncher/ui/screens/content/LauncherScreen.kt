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

package com.movtery.zalithlauncher.ui.screens.content

import androidx.compose.ui.layout.layout
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import com.movtery.zalithlauncher.ui.components.PET_BLOCK_UNITS
import com.movtery.zalithlauncher.ui.components.PET_VIEW_SIN
import com.movtery.zalithlauncher.ui.components.petScreenScale
import com.movtery.zalithlauncher.ui.components.petScreenY
import com.movtery.zalithlauncher.ui.components.maskReveal
import com.movtery.zalithlauncher.ui.screens.content.elements.capeScale
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.foundation.Image
import android.graphics.BitmapFactory
import android.graphics.Bitmap
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import com.movtery.zalithlauncher.ui.components.PetPlayRequest
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.geometry.Offset
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import com.movtery.zalithlauncher.ui.components.DropdownMenu
import com.movtery.zalithlauncher.ui.components.DropdownMenuItem
import androidx.compose.material3.Icon
import com.movtery.zalithlauncher.ui.components.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import android.widget.Toast
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.BiasAbsoluteAlignment
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import com.movtery.zalithlauncher.game.account.isLocalAccount
import com.movtery.zalithlauncher.game.account.wardrobe.GallerySkin
import com.movtery.zalithlauncher.game.account.wardrobe.SkinGallery
import com.movtery.zalithlauncher.game.account.wardrobe.SkinModelType
import com.movtery.zalithlauncher.ui.screens.content.elements.SkinFrontPreview
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import kotlin.math.abs
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInParent
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.UriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.Dimension
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.movtery.cardgrid.state.rememberCardGridState
import com.movtery.guide.GuideSide
import com.movtery.guide.LocalGuideStep
import com.movtery.guide.guideNode
import com.movtery.petlib.PetAnimation
import com.movtery.petlib.PetTapReaction
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.game.account.AccountsManager
import com.movtery.zalithlauncher.game.account.getAccountTypeName
import com.movtery.zalithlauncher.game.account.wardrobe.toArmModel
import com.movtery.zalithlauncher.game.version.installed.Version
import com.movtery.zalithlauncher.game.version.installed.VersionsManager
import com.movtery.zalithlauncher.setting.LauncherSettings
import com.movtery.zalithlauncher.setting.enums.ActionMenuSide
import com.movtery.zalithlauncher.ui.base.BaseScreen
import com.movtery.zalithlauncher.ui.components.AnimatedDirection
import com.movtery.zalithlauncher.ui.components.BackgroundCard
import com.movtery.zalithlauncher.ui.components.CutoutBox
import com.movtery.zalithlauncher.ui.components.MarqueeText
import com.movtery.zalithlauncher.ui.components.PetModelView
import com.movtery.zalithlauncher.ui.components.ScalingIconButton
import com.movtery.zalithlauncher.ui.components.animated
import com.movtery.zalithlauncher.ui.components.rememberAnimatedContext
import com.movtery.zalithlauncher.ui.guide.GuideKeys
import com.movtery.zalithlauncher.ui.screens.NestedNavKey
import com.movtery.zalithlauncher.ui.screens.NormalNavKey
import com.movtery.zalithlauncher.ui.screens.TitledNavKey
import com.movtery.zalithlauncher.ui.screens.content.elements.CommonVersionInfoLayout
import com.movtery.zalithlauncher.ui.screens.content.elements.PlayerFace
import com.movtery.zalithlauncher.ui.screens.content.elements.VersionIconImage
import com.movtery.zalithlauncher.ui.screens.content.home.ActionMenuDragState
import com.movtery.zalithlauncher.ui.screens.content.home.HomeCardGrid
import com.movtery.zalithlauncher.ui.screens.content.home.LocalActionMenuDrag
import com.movtery.zalithlauncher.ui.screens.content.home.actionMenuDragAnchor
import com.movtery.zalithlauncher.ui.screens.content.home.actionMenuDragExclusion
import com.movtery.zalithlauncher.ui.screens.content.home.rememberActionMenuDragState
import com.movtery.zalithlauncher.ui.screens.content.home.server.LocalServerCardQuickPlay
import com.movtery.zalithlauncher.ui.screens.content.home.version.LocalHomeCardLauncher
import com.movtery.zalithlauncher.ui.screens.content.home.version.LocalHomeCardVersionSettings
import com.movtery.zalithlauncher.ui.screens.content.settings.layouts.CardPosition
import com.movtery.zalithlauncher.ui.screens.content.settings.layouts.rememberSettingsCardShape
import com.movtery.zalithlauncher.viewmodel.ScreenBackStackViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt

internal const val ContentWeight = 7f
internal const val ActionMenuWeight = 3f

/**
 * 操作菜单停泊槽位与屏幕边缘的间距
 */
private val ActionMenuOuterPadding = 12.dp

@Composable
fun LauncherScreen(
    backStackViewModel: ScreenBackStackViewModel,
    navigateToVersions: (Version) -> Unit,
    onLaunchGame: (Version?) -> Unit,
    onShareLog: (java.io.File) -> Unit,
    onQuickPlayServer: (Version?, String) -> Unit,
    onOpenLink: (String) -> Unit,
    startGuideOnce: (GuideKeys.Keys) -> Unit,
    onNavigateToStats: () -> Unit = {},
    onNavigateToPlayTimeStats: () -> Unit = {},
    onNavigateToLog: (String) -> Unit = {},
    openFileManager: () -> Unit,
    toMultiplayerScreen: () -> Unit,
    toDownloadScreen: () -> Unit,
    toSettingsScreen: () -> Unit,
    eventViewModel: com.movtery.zalithlauncher.viewmodel.EventViewModel,
    submitError: (com.movtery.zalithlauncher.viewmodel.ErrorViewModel.ThrowableMessage) -> Unit,
) {
    LaunchedEffect(Unit) {
        //发起新手引导
        startGuideOnce(GuideKeys.Main)
    }

    BaseScreen(
        screenKey = NormalNavKey.LauncherMain,
        currentKey = backStackViewModel.mainScreen.currentKey
    ) { isVisible ->
        val toAccountManageScreen: () -> Unit = {
            backStackViewModel.mainScreen.navigateTo(
                screenKey = NormalNavKey.AccountManager(FirstLoginMenu.NONE)
            )
        }
        val toVersionManageScreen: () -> Unit = {
            backStackViewModel.mainScreen.removeAndNavigateTo(
                remove = NestedNavKey.VersionSettings::class,
                screenKey = NormalNavKey.VersionsManager
            )
        }
        val toVersionSettingsScreen: () -> Unit = {
            VersionsManager.currentVersion.value?.let { version ->
                navigateToVersions(version)
            }
        }

        //player panel fixed on the right, no dragging; 2x2 swappable cards on the left
        val ctx = rememberAnimatedContext(isVisible = isVisible)
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = ActionMenuOuterPadding * 1.5f, vertical = ActionMenuOuterPadding * 0.75f),
            horizontalArrangement = Arrangement.spacedBy(ActionMenuOuterPadding)
        ) {
            //null = the four cards, otherwise the picked settings tab shows here
            var homeTab by remember { mutableStateOf<TitledNavKey?>(null) }
            val homeItem = remember {
                com.movtery.zalithlauncher.ui.screens.content.elements.CategoryItem(
                    NormalNavKey.LauncherMain,
                    { Icon(painterResource(R.drawable.ic_home_filled), stringResource(R.string.generic_main_menu)) },
                    R.string.generic_main_menu
                )
            }
            com.movtery.zalithlauncher.ui.screens.content.elements.CategorySideBar(
                items = remember { listOf(homeItem) + globalSettingItems + menuItems },
                isSelected = { (homeTab ?: NormalNavKey.LauncherMain) == it.key },
                onSelect = {
                    //the old header buttons live here now: they open their screen instead of a tab
                    when (it.key) {
                        HomeFilesKey -> openFileManager()
                        NormalNavKey.Multiplayer -> toMultiplayerScreen()
                        HomeDownloadKey -> toDownloadScreen()
                        HomeSettingsKey -> toSettingsScreen()
                        else -> homeTab = it.key.takeIf { k -> k != NormalNavKey.LauncherMain }
                    }
                },
                modifier = Modifier.fillMaxHeight()
            )
            val tab = homeTab
            if (tab == null) HomeCardGrid(
                modifier = Modifier
                    .guideNode(key = GuideKeys.Main.Step.CardTip, holeShape = RectangleShape)
                    .weight(ContentWeight)
                    .fillMaxHeight()
                    .animated(ctx),
                onNavigateToStats = onNavigateToStats,
                onNavigateToPlayTimeStats = onNavigateToPlayTimeStats,
                onNavigateToLog = onNavigateToLog
            ) else Box(Modifier.weight(1f).fillMaxHeight()) {
                SettingsPage(tab, backStackViewModel.settingsScreen, eventViewModel, submitError)
            }
            //a picked settings tab takes the whole width, the player panel is only for the card view
            if (tab == null) {
                ActionMenu(
                    modifier = Modifier
                        .weight(ActionMenuWeight)
                        .fillMaxHeight(),
                    isVisible = isVisible,
                    dockedSide = ActionMenuSide.CENTER,
                    onLaunchGame = onLaunchGame,
                    onShareLog = onShareLog,
                    swapDirection = AnimatedDirection.Right,
                    pickUpScale = { 1f },
                    toAccountManageScreen = toAccountManageScreen,
                    toVersionManageScreen = toVersionManageScreen,
                    toVersionSettingsScreen = toVersionSettingsScreen
                )
            }
        }
    }
}

//marker keys for the sidebar buttons that open a screen instead of a home tab
private data object HomeFilesKey : TitledNavKey
private data object HomeDownloadKey : TitledNavKey
private data object HomeSettingsKey : TitledNavKey

private val menuItems = listOf(
    com.movtery.zalithlauncher.ui.screens.content.elements.CategoryItem(
        HomeFilesKey,
        { com.movtery.zalithlauncher.ui.screens.content.elements.CategoryIcon(R.drawable.ic_folder_filled, R.string.fm_activity_name) },
        R.string.fm_activity_name, division = true
    ),
    com.movtery.zalithlauncher.ui.screens.content.elements.CategoryItem(
        NormalNavKey.Multiplayer,
        { com.movtery.zalithlauncher.ui.screens.content.elements.CategoryIcon(R.drawable.ic_group_filled, R.string.terracotta) },
        R.string.terracotta
    ),
    com.movtery.zalithlauncher.ui.screens.content.elements.CategoryItem(
        HomeDownloadKey,
        { com.movtery.zalithlauncher.ui.screens.content.elements.CategoryIcon(R.drawable.ic_download_2_filled, R.string.generic_download) },
        R.string.generic_download
    ),
    com.movtery.zalithlauncher.ui.screens.content.elements.CategoryItem(
        HomeSettingsKey,
        { com.movtery.zalithlauncher.ui.screens.content.elements.CategoryIcon(R.drawable.ic_settings_filled, R.string.generic_setting) },
        R.string.generic_setting
    ),
)

@Composable
private fun AccountInfoRow(modifier: Modifier = Modifier) {
    val account by AccountsManager.currentAccountFlow.collectAsStateWithLifecycle()
    val refreshWardrobe by AccountsManager.refreshWardrobe.collectAsStateWithLifecycle()
    val acc = account

    Row(
        modifier = modifier.padding(all = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (acc == null) {
            Icon(
                modifier = Modifier.padding(horizontal = 4.dp).size(38.dp),
                painter = painterResource(R.drawable.ic_add),
                contentDescription = null
            )
            Text(
                text = stringResource(R.string.account_add_new_account),
                style = MaterialTheme.typography.titleSmall
            )
            return@Row
        }

        PlayerFace(
            modifier = Modifier.padding(horizontal = 4.dp),
            account = acc,
            avatarSize = 38.dp,
            refreshKey = refreshWardrobe
        )

        val capeStamp = acc.getCapeFile().lastModified()
        val capeName by produceState<String?>(null, acc, refreshWardrobe, capeStamp) {
            value = withContext(Dispatchers.IO) { acc.readCapeName() }
        }
        val capeFront by produceState<ImageBitmap?>(null, acc, refreshWardrobe, capeStamp) {
            value = withContext(Dispatchers.IO) {
                runCatching {
                    val bytes = acc.getCapeFile().takeIf { it.exists() }?.readBytes() ?: return@runCatching null
                    val k = capeScale(bytes) ?: 1
                    Bitmap.createBitmap(BitmapFactory.decodeByteArray(bytes, 0, bytes.size), k, k, 10 * k, 16 * k).asImageBitmap()
                }.getOrNull()
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = getAccountTypeName(acc),
                maxLines = 1,
                style = MaterialTheme.typography.titleSmall
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                capeFront?.let {
                    Image(
                        modifier = Modifier.size(width = 10.dp, height = 16.dp),
                        bitmap = it,
                        filterQuality = FilterQuality.None,
                        contentDescription = null
                    )
                }
                Text(
                    text = if (capeFront != null) (capeName ?: stringResource(R.string.account_cape_equipped)) else stringResource(R.string.cape_name_none),
                    style = MaterialTheme.typography.labelSmall
                )
            }
        }
    }
}

@Composable
private fun VersionListMenu(
    show: Boolean,
    versions: List<Version>,
    menuAnchor: LayoutCoordinates?,
    version: Version?,
    onLaunchGame: (Version?) -> Unit,
    onDismissRequest: () -> Unit,
) {
    val menuAnchorBounds = menuAnchor?.boundsInParent()
    val menuAnchorX = menuAnchorBounds?.left ?: 0f
    val menuAnchorHeight = menuAnchorBounds?.height ?: 0f

    DropdownMenu(
        expanded = show && menuAnchor != null && versions.isNotEmpty(),
        onDismissRequest = onDismissRequest,
        modifier = Modifier.width(260.dp),
        offset = DpOffset(
            x = with(LocalDensity.current) { menuAnchorX.toDp() },
            y = with(LocalDensity.current) { (-menuAnchorHeight).toDp() } - 8.dp
        ),
        shape = MaterialTheme.shapes.extraLarge
    ) {
        versions.forEach { version0 ->
            DropdownMenuItem(
                text = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CommonVersionInfoLayout(
                            modifier = Modifier.weight(1f),
                            version = version0,
                            iconSize = 28.dp
                        )
                        IconButton(
                            onClick = {
                                onLaunchGame(version0)
                                onDismissRequest()
                            }
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_play_arrow_filled),
                                contentDescription = stringResource(R.string.main_launch_game),
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                },
                onClick = {
                    if (version == version0) return@DropdownMenuItem
                    VersionsManager.saveVersion(version0)
                    onDismissRequest()
                }
            )
        }
    }
}

@Composable
private fun Modifier.versionLayout(
    swapToVersionManage: () -> Unit,
    requestOpenVersionList: () -> Unit,
) = this
    .actionMenuDragExclusion()
    .combinedClickable(
        role = Role.Button,
        onClick = swapToVersionManage,
        onLongClick = requestOpenVersionList,
    )


@Composable
private fun VersionsContent(
    version: Version?,
    onLaunchGame: (Version?) -> Unit,
    toVersionManageScreen: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.height(IntrinsicSize.Max),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        var showList by remember { mutableStateOf(false) }
        var versionManagerRow by remember { mutableStateOf<LayoutCoordinates?>(null) }

        if (version == null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight()
                    .clickable(onClick = toVersionManageScreen)
                    .padding(all = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                MarqueeText(
                    modifier = Modifier.weight(1f),
                    text = stringResource(R.string.versions_manage_no_versions),
                    style = MaterialTheme.typography.labelMedium,
                )

                Icon(
                    painter = painterResource(R.drawable.ic_arrow_right_rounded),
                    contentDescription = stringResource(R.string.versions_manage_install_new)
                )
            }
        } else {
            val versions by VersionsManager.versions.collectAsStateWithLifecycle()

            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // 版本列表
                VersionListMenu(
                    show = showList,
                    versions = versions,
                    menuAnchor = versionManagerRow,
                    version = version,
                    onLaunchGame = onLaunchGame,
                    onDismissRequest = { showList = false },
                )

                // 版本名称/描述
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .versionLayout(
                            swapToVersionManage = toVersionManageScreen,
                            requestOpenVersionList = { showList = versions.isNotEmpty() }
                        )
                        .padding(horizontal = 8.dp, vertical = 12.dp)
                        .onGloballyPositioned { coordinates ->
                            versionManagerRow = coordinates
                        }
                ) {
                    MarqueeText(
                        text = version.getVersionName(),
                        modifier = Modifier.maskReveal(version.getVersionName()),
                        style = MaterialTheme.typography.labelMedium,
                    )
                    if (version.isValid()) {
                        MarqueeText(
                            text = version.getVersionSummary(),
                            style = MaterialTheme.typography.labelSmall,
                        )
                    }
                }
            }

            // 启动游戏按钮
            ScalingIconButton(
                modifier = Modifier.padding(end = 8.dp),
                onClick = {
                    onLaunchGame(null)
                }
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_play_arrow_filled),
                    contentDescription = stringResource(R.string.main_launch_game),
                )
            }
        }
    }
}

@Composable
private fun PetModelContent(
    dockedSide: ActionMenuSide,
    onAccountClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val account by AccountsManager.currentAccountFlow.collectAsStateWithLifecycle()
    val refreshWardrobe by AccountsManager.refreshWardrobe.collectAsStateWithLifecycle()

    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    // 偏航角符号与停泊侧相反，让模型面向屏幕内容一侧
    val (yaw, lightAzimuth) = remember(dockedSide, isRtl) {
        fun sum(base: Float): Float {
            return when (dockedSide) {
                ActionMenuSide.CENTER -> 0f
                ActionMenuSide.START -> base
                ActionMenuSide.END -> -base
            } * (if (isRtl) -1 else 1)
        }
        Math.toRadians(sum(35f).toDouble()).toFloat() to sum(20f)
    }

    val armModel = account?.skinModelType?.toArmModel()
    val skinStamp = account?.getSkinFile()?.lastModified()
    val capeStamp = account?.getCapeFile()?.lastModified()
    val skinBytes by produceState<ByteArray?>(null, account, refreshWardrobe, skinStamp) {
        value = withContext(Dispatchers.IO) {
            account?.getSkinFile()?.takeIf { it.exists() }
                ?.inputStream()?.use { it.readBytes() }
        }
    }
    val capeBytes by produceState<ByteArray?>(null, account, refreshWardrobe, capeStamp) {
        value = withContext(Dispatchers.IO) {
            account?.getCapeFile()?.takeIf { it.exists() }
                ?.inputStream()?.use { it.readBytes() }
        }
    }

    //skin gallery, offline accounts only: the others keep their skin on a server
    val context = LocalContext.current
    val galleryAccount = account?.takeIf { it.isLocalAccount() }
    val gallery by produceState(emptyList<GallerySkin>(), galleryAccount?.uniqueUUID, refreshWardrobe) {
        val acc = galleryAccount
        if (acc == null) {
            value = emptyList()
            return@produceState
        }
        suspend fun reload() {
            value = withContext(Dispatchers.IO) { SkinGallery.list() }
        }
        withContext(Dispatchers.IO) {
            //bundled with the app, so they are there without internet
            listOf(
                "steve" to SkinModelType.STEVE, "alex" to SkinModelType.ALEX,
                "sunny" to SkinModelType.STEVE, "ari" to SkinModelType.STEVE,
                "zuri" to SkinModelType.STEVE, "makena" to SkinModelType.STEVE,
                "kai" to SkinModelType.STEVE, "efe" to SkinModelType.STEVE
            ).forEach { (name, model) ->
                SkinGallery.add(context.assets.open("skin/$name.png").use { it.readBytes() }, model)
            }
            SkinGallery.backup(acc)
        }
        reload()
        var added = false
        SkinGallery.fetchTemplates { added = true }
        if (added) reload()
    }
    //an account without a skin file is drawn as Steve
    val selected = gallery.indexOfFirst {
        if (skinBytes == null) it.model == SkinModelType.STEVE else it.bytes.contentEquals(skinBytes) &&
                (account?.skinModelType == SkinModelType.NONE || it.model == account?.skinModelType)
    }.coerceAtLeast(0)
    val swipeable = gallery.size > 1
    fun neighbor(step: Int) = gallery[Math.floorMod(selected + step, gallery.size)]
    val scope = rememberCoroutineScope()
    var applying by remember { mutableStateOf(false) }
    val onSwipe by rememberUpdatedState { step: Int ->
        val acc = galleryAccount
        if (acc != null && swipeable && !applying) {
            applying = true
            val next = neighbor(step)
            scope.launch {
                try {
                    SkinGallery.apply(acc, next)
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Toast.makeText(context, e.message, Toast.LENGTH_SHORT).show()
                } finally {
                    applying = false
                }
            }
        }
    }

    var danceIndex by remember { mutableStateOf(0) }
    var playRequest by remember { mutableStateOf<PetPlayRequest?>(null) }

    val menuDrag = LocalActionMenuDrag.current as? ActionMenuDragState
    BoxWithConstraints(
        modifier = modifier.pointerInput(Unit) {
            var dragged = 0f
            detectHorizontalDragGestures(
                onDragStart = { dragged = 0f },
                onDragEnd = {
                    //swipe left brings the right-hand skin to the middle
                    if (menuDrag?.floating != true && abs(dragged) > 56.dp.toPx()) onSwipe(if (dragged < 0) 1 else -1)
                }
            ) { _, amount ->
                //do not consume: the card long-press drag on the parent must keep receiving these moves
                dragged += amount
            }
        }
    ) {
        val width = constraints.maxWidth
        val height = constraints.maxHeight
        val density = LocalDensity.current
        //same safe area as PetModelView's default
        val scale = petScreenScale(width, height, with(density) { 8.dp.toPx() })

        //vanilla entity shadow: a circle of 0.5 block radius flat on the ground under the feet
        Canvas(modifier = Modifier.fillMaxSize()) {
            val radius = 0.5f * PET_BLOCK_UNITS * scale
            val center = Offset(size.width / 2f, petScreenY(0f, height, scale))
            withTransform({ scale(1f, PET_VIEW_SIN, center) }) {
                drawCircle(
                    brush = Brush.radialGradient(
                        0f to Color.Black.copy(alpha = 0.5f),
                        0.7f to Color.Black.copy(alpha = 0.4f),
                        1f to Color.Transparent,
                        center = center,
                        radius = radius
                    ),
                    radius = radius,
                    center = center
                )
            }
        }
        if (swipeable) {
            //physical left/right, matching the swipe direction in RTL layouts too
            listOf(-1 to -0.75f, 1 to 0.75f).forEach { (step, bias) ->
                val skin = neighbor(step)
                SkinFrontPreview(
                    skin = skin.bytes,
                    model = skin.model,
                    modifier = Modifier
                        .align(BiasAbsoluteAlignment(bias, 0.2f))
                        .fillMaxHeight(0.5f)
                        .fillMaxWidth(0.18f)
                        .alpha(0.35f)
                )
            }
        }
        PetModelView(
            modifier = Modifier.fillMaxSize(),
            skin = skinBytes,
            cape = capeBytes,
            arm = armModel,
            yaw = yaw,
            lightAzimuth = lightAzimuth,
            animation = PetAnimation.Idle,
            tapReaction = PetTapReaction.Interact,
            //horizontal drag picks a skin when there is a gallery, otherwise it rotates the model
            dragYaw = !swipeable,
            playRequest = playRequest,
            //long-press starts the next dance (animations 5..9) right away
            onLongPress = { playRequest = PetPlayRequest(5 + danceIndex++ % 5) }
        )

        //vanilla name tag: 25% black square box, Minecraft font, 0.5 block above a 1.8 block player.
        //one font pixel is 0.025 block. Tap to switch account
        val fontPixel = 0.025f * PET_BLOCK_UNITS * scale
        val tagBottom = petScreenY(2.07f * PET_BLOCK_UNITS, height, scale)
        Text(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .layout { measurable, tagConstraints ->
                    val tag = measurable.measure(tagConstraints)
                    layout(tag.width, tag.height) {
                        tag.place(0, (tagBottom.roundToInt() - tag.height).coerceAtLeast(0))
                    }
                }
                .guideNode(
                    key = GuideKeys.Main.Step.Account,
                    holeShape = RectangleShape,
                    preferSide = GuideSide.Below
                )
                .background(Color.Black.copy(alpha = 0.25f))
                .clickable(onClick = onAccountClick)
                .padding(horizontal = with(density) { fontPixel.toDp() }),
            text = account?.username ?: stringResource(R.string.account_add_new_account),
            color = Color.White,
            maxLines = 1,
            style = with(density) {
                TextStyle(
                    fontFamily = FontFamily(Font(R.font.monocraft)),
                    fontSize = (8f * fontPixel).toSp(),
                    lineHeight = (9f * fontPixel).toSp()
                )
            }
        )
    }
}

@Composable
private fun ActionMenuContent(
    modifier: Modifier = Modifier,
    dockedSide: ActionMenuSide,
    onLaunchGame: (Version?) -> Unit,
    onShareLog: (java.io.File) -> Unit,
    toAccountManageScreen: () -> Unit,
    toVersionManageScreen: () -> Unit,
    toVersionSettingsScreen: () -> Unit,
) {
    ConstraintLayout(
        modifier = Modifier
            .actionMenuDragAnchor()
            .guideNode(
                key = GuideKeys.Main.Step.CardDrag,
                holeShape = MaterialTheme.shapes.extraLarge,
            )
            .then(modifier)
    ) {
        val (versionLayout, petModel) = createRefs()

        PetModelContent(
            modifier = Modifier
                .fillMaxWidth()
                .constrainAs(petModel) {
                    start.linkTo(parent.start)
                    end.linkTo(parent.end)
                    top.linkTo(parent.top)
                    bottom.linkTo(anchor = versionLayout.top)
                    height = Dimension.fillToConstraints
                },
            dockedSide = dockedSide,
            onAccountClick = toAccountManageScreen,
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .constrainAs(versionLayout) {
                    bottom.linkTo(anchor = parent.bottom)
                },
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            val startShape = rememberSettingsCardShape(CardPosition.BottomStart)
            val endShape = rememberSettingsCardShape(CardPosition.BottomEnd)
            val bottomShape = rememberSettingsCardShape(CardPosition.Bottom)

            //account box: head, account type and cape; the name itself is the tag above the model
            val isRefreshing by VersionsManager.isRefreshing.collectAsStateWithLifecycle()
            val version0 by VersionsManager.currentVersion.collectAsStateWithLifecycle()
            val version = version0

            Row(
                modifier = Modifier
                    .height(IntrinsicSize.Min)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                //latest log box, same size as the version icon box below
                val logFile = remember(version) { version?.getLatestLog() }
                val logExists = remember(logFile, isRefreshing) { logFile?.exists() == true }
                BackgroundCard(
                    modifier = Modifier.fillMaxHeight(),
                    shape = rememberSettingsCardShape(CardPosition.TopStart),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .clickable(enabled = logExists) { logFile?.let(onShareLog) }
                            .alpha(if (logExists) 1f else 0.4f)
                            .padding(start = 12.dp, end = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            modifier = Modifier.size(38.dp),
                            painter = painterResource(R.drawable.ic_text_snippet_filled),
                            contentDescription = stringResource(R.string.versions_overview_log)
                        )
                    }
                }
                BackgroundCard(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    shape = rememberSettingsCardShape(CardPosition.TopEnd),
                    onClick = toAccountManageScreen,
                ) {
                    AccountInfoRow(modifier = Modifier.fillMaxWidth())
                }
            }

            Row(
                modifier = Modifier
                    .height(IntrinsicSize.Min)
                    .fillMaxWidth()
                    .guideNode(
                        key = GuideKeys.Main.Step.VersionList,
                        holeShape = bottomShape,
                        preferSide = GuideSide.Above,
                    )
                    .alpha(
                        if (LocalGuideStep.current == GuideKeys.Main.Step.VersionList) 0f else 1f
                    ),
                horizontalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                if (isRefreshing) {
                    BackgroundCard(
                        modifier = Modifier.fillMaxWidth(),
                        shape = bottomShape,
                    ) {
                        LinearProgressIndicator(
                            modifier = Modifier
                                .padding(horizontal = 16.dp, vertical = 26.dp)
                                .fillMaxWidth()
                        )
                    }
                } else {
                    // 版本图标
                    version?.let {
                        BackgroundCard(
                            modifier = Modifier.fillMaxHeight(),
                            shape = startShape,
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .clickable(onClick = toVersionSettingsScreen)
                                    .padding(start = 12.dp, end = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CutoutBox(
                                    modifier = Modifier.size(38.dp),
                                    cutoutRadius = 20.dp,
                                    overlayAlignment = Alignment.BottomEnd,
                                    overlay = {
                                        Icon(
                                            modifier = Modifier.size(16.dp),
                                            painter = painterResource(R.drawable.ic_settings_filled),
                                            contentDescription = stringResource(R.string.versions_manage_settings)
                                        )
                                    }
                                ) {
                                    VersionIconImage(
                                        modifier = Modifier.fillMaxSize(),
                                        version = version,
                                    )
                                }
                            }
                        }
                    }

                    BackgroundCard(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        shape = if (version == null) {
                            bottomShape
                        } else {
                            endShape
                        },
                    ) {
                        VersionsContent(
                            modifier = Modifier.fillMaxWidth(),
                            version = version,
                            onLaunchGame = onLaunchGame,
                            toVersionManageScreen = toVersionManageScreen,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ActionMenu(
    isVisible: Boolean,
    dockedSide: ActionMenuSide,
    onLaunchGame: (Version?) -> Unit,
    onShareLog: (java.io.File) -> Unit,
    swapDirection: AnimatedDirection,
    pickUpScale: () -> Float,
    modifier: Modifier = Modifier,
    toAccountManageScreen: () -> Unit = {},
    toVersionManageScreen: () -> Unit = {},
    toVersionSettingsScreen: () -> Unit = {}
) {
    val ctx = rememberAnimatedContext(isVisible = isVisible)

    ActionMenuContent(
        modifier = modifier
            .graphicsLayer {
                val scale = pickUpScale()
                scaleX = scale
                scaleY = scale
            }
            .animated(ctx, from = swapDirection),
        dockedSide = dockedSide,
        onLaunchGame = onLaunchGame,
        onShareLog = onShareLog,
        toAccountManageScreen = toAccountManageScreen,
        toVersionManageScreen = toVersionManageScreen,
        toVersionSettingsScreen = toVersionSettingsScreen,
    )
}

package com.movtery.zalithlauncher.ui.control.mouse

import android.content.Context
import androidx.annotation.StringRes
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.setting.ControlSettings
import com.movtery.zalithlauncher.ui.components.LocalFileRevisions
import android.graphics.BitmapFactory
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import java.io.File

/**
 * 内置鼠标指针模板。图片来自 capitaine-cursors (LGPL-3.0)、phinger-cursors (CC BY-SA 4.0)、Bibata (GPL-3.0)
 * 热点百分比由原作者的 spec / hotspot 矩形换算而来
 */
enum class CursorTemplate(
    val dir: String,
    @get:StringRes val nameRes: Int,
    private val arrow: CursorHotspot,
    private val link: CursorHotspot,
    private val center: CursorHotspot
) {
    CAPITAINE_LIGHT("capitaine_light", R.string.settings_control_cursor_template_capitaine_light,
        CursorHotspot(17, 8), CursorHotspot(50, 25), CENTER_HOTSPOT),
    CAPITAINE_DARK("capitaine_dark", R.string.settings_control_cursor_template_capitaine_dark,
        CursorHotspot(17, 8), CursorHotspot(50, 25), CENTER_HOTSPOT),
    PHINGER_LIGHT("phinger_light", R.string.settings_control_cursor_template_phinger_light,
        LEFT_TOP_HOTSPOT, CursorHotspot(38, 12), CursorHotspot(47, 47)),
    PHINGER_DARK("phinger_dark", R.string.settings_control_cursor_template_phinger_dark,
        LEFT_TOP_HOTSPOT, CursorHotspot(41, 19), CursorHotspot(47, 47)),
    BIBATA_MODERN_CLASSIC("bibata_modern_classic", R.string.settings_control_cursor_template_bibata_modern_classic,
        CursorHotspot(21, 7), CursorHotspot(45, 7), CENTER_HOTSPOT),
    BIBATA_MODERN_ICE("bibata_modern_ice", R.string.settings_control_cursor_template_bibata_modern_ice,
        CursorHotspot(21, 7), CursorHotspot(45, 7), CENTER_HOTSPOT),
    BIBATA_MODERN_AMBER("bibata_modern_amber", R.string.settings_control_cursor_template_bibata_modern_amber,
        CursorHotspot(21, 7), CursorHotspot(45, 7), CENTER_HOTSPOT),
    BIBATA_ORIGINAL_CLASSIC("bibata_original_classic", R.string.settings_control_cursor_template_bibata_original_classic,
        CursorHotspot(21, 7), CursorHotspot(45, 7), CENTER_HOTSPOT);

    /** 预览图：模板的默认箭头 */
    fun preview(context: Context): ImageBitmap? = runCatching {
        context.assets.open("cursor_templates/$dir/arrow.png").use { BitmapFactory.decodeStream(it) }.asImageBitmap()
    }.getOrNull()

    /** 覆盖当前所有自定义指针图片与热点 */
    fun apply(context: Context) {
        arrowPointerFile.parentFile?.mkdirs()
        val items = listOf(
            Triple("arrow", arrowPointerFile, ControlSettings.arrowMouseHotspot to arrow),
            Triple("link", linkPointerFile, ControlSettings.linkMouseHotspot to link),
            Triple("ibeam", iBeamPointerFile, ControlSettings.iBeamMouseHotspot to center),
            Triple("crosshair", crossHairPointerFile, ControlSettings.crossHairMouseHotspot to center),
            Triple("resize_ns", resizeNSPointerFile, ControlSettings.resizeNSMouseHotspot to center),
            Triple("resize_ew", resizeEWPointerFile, ControlSettings.resizeEWMouseHotspot to center),
            Triple("resize_all", resizeAllPointerFile, ControlSettings.resizeAllMouseHotspot to center),
            Triple("not_allowed", notAllowedPointerFile, ControlSettings.notAllowedMouseHotspot to center)
        )
        items.forEach { (name, file: File, hs) ->
            context.assets.open("cursor_templates/$dir/$name.png").use { input ->
                file.outputStream().use { input.copyTo(it) }
            }
            hs.first.save(hs.second)
            LocalFileRevisions.notifyChanged(file)
        }
    }
}

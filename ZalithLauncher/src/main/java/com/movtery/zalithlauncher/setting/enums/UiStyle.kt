package com.movtery.zalithlauncher.setting.enums

import androidx.annotation.StringRes
import com.movtery.zalithlauncher.R

/** Look of cards and bars */
enum class UiStyle(@StringRes val textRes: Int) {
    DEFAULT(R.string.settings_launcher_ui_style_default),
    LIQUID_GLASS(R.string.settings_launcher_ui_style_glass)
}

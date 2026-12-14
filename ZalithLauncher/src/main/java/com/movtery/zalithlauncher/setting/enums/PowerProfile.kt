package com.movtery.zalithlauncher.setting.enums

import com.movtery.zalithlauncher.game.launch.MCOptions
import com.movtery.zalithlauncher.setting.GameUiSettings
import com.movtery.zalithlauncher.setting.RendererSettings

/** Power & thermal presets (ported from Cubiq Launcher) */
enum class PowerProfile(
    val displayName: String,
    val resolutionRatio: Int,
    val maxFps: Int,
    val sustainedPerformance: Boolean
) {
    BATTERY_SAVER("Battery Saver", 70, 30, true),
    BALANCED("Balanced", 85, 60, true),
    PERFORMANCE("Max Performance", 100, 120, false)
}

object PowerProfileManager {
    fun apply(profile: PowerProfile) {
        GameUiSettings.powerProfile.save(profile)
        RendererSettings.resolutionRatio.save(profile.resolutionRatio)
        RendererSettings.sustainedPerformance.save(profile.sustainedPerformance)
        //options.txt is only writable while a version is set up
        runCatching {
            MCOptions.set("maxFps", profile.maxFps.toString())
            MCOptions.save()
        }
    }
}

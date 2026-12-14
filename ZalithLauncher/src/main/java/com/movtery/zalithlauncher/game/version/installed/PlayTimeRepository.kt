package com.movtery.zalithlauncher.game.version.installed

import com.movtery.zalithlauncher.setting.launcherMMKV
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/** Per-version, per-day play time (ms). Written from the game process, so it uses the multi-process launcher MMKV. */
object PlayTimeRepository {
    private fun dateFormat() = SimpleDateFormat("yyyy-MM-dd", Locale.US)

    private fun totalKey(version: String) = "pt_total_$version"
    private fun dailyKey(date: String, version: String) = "pt_day_${date}_$version"

    fun getTotalPlayTime(version: String): Long = launcherMMKV().getLong(totalKey(version), 0L)

    fun getDailyPlayTime(date: String, version: String): Long = launcherMMKV().getLong(dailyKey(date, version), 0L)

    fun getDailyTotalPlayTime(date: String, versions: List<String>): Long =
        versions.sumOf { getDailyPlayTime(date, it) }

    fun today(): String = dateFormat().format(Date())

    /** Last [n] day strings, newest first */
    fun lastNDays(n: Int): List<String> {
        val fmt = dateFormat()
        val cal = Calendar.getInstance()
        return (0 until n).map {
            fmt.format(cal.time).also { cal.add(Calendar.DAY_OF_YEAR, -1) }
        }
    }

    fun getLastNDaysTotal(versions: List<String>, n: Int): Long =
        lastNDays(n).sumOf { getDailyTotalPlayTime(it, versions) }

    fun getMostPlayedVersion(versions: List<String>): Pair<String, Long>? =
        versions.map { it to getTotalPlayTime(it) }.filter { it.second > 0 }.maxByOrNull { it.second }

    fun addPlayTime(version: String, millis: Long) {
        if (millis <= 0) return
        val mmkv = launcherMMKV()
        mmkv.putLong(totalKey(version), getTotalPlayTime(version) + millis)
        val day = dailyKey(today(), version)
        mmkv.putLong(day, mmkv.getLong(day, 0L) + millis)
    }

    fun hours(millis: Long): Double = millis / 3_600_000.0
}

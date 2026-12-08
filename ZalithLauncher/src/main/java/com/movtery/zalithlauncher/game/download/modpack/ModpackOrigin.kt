package com.movtery.zalithlauncher.game.download.modpack

import com.movtery.zalithlauncher.game.download.addon.platform.Platform
import com.movtery.zalithlauncher.game.download.addon.platform.PlatformVersion
import com.movtery.zalithlauncher.game.download.addon.platform.getVersions
import java.io.File

private const val ORIGIN_FILE = "modpack_origin.txt"

/** shortcut: plain 3-line text (platform, projectId, publishedMillis); move to JSON if more fields are needed. */
fun writeModpackOrigin(versionDir: File, version: PlatformVersion) {
    File(versionDir, ORIGIN_FILE).writeText(
        listOf(
            version.platform().name,
            version.platformProjectId(),
            version.platformDatePublished().toEpochMilli().toString()
        ).joinToString("\n")
    )
}

/**
 * @return 最新版本名称；已是最新返回 null；没有来源记录抛出 IllegalStateException
 */
suspend fun checkModpackUpdate(versionDir: File): String? {
    val lines = File(versionDir, ORIGIN_FILE).takeIf { it.isFile }?.readLines()
        ?: throw IllegalStateException("no modpack origin")
    val platform = Platform.valueOf(lines[0])
    val published = lines[2].toLong()
    val latest = getVersions(lines[1], platform).maxByOrNull { it.platformDatePublished() }
    return latest?.takeIf { it.platformDatePublished().toEpochMilli() > published }?.platformDisplayName()
}

fun hasModpackOrigin(versionDir: File) = File(versionDir, ORIGIN_FILE).isFile

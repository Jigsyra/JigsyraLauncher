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

package com.movtery.zalithlauncher

import android.app.Application
import android.content.res.Configuration
import android.os.Build
import android.os.Looper
import android.os.Process
import android.util.Log
import coil3.ImageLoader
import coil3.PlatformContext
import coil3.SingletonImageLoader
import coil3.disk.DiskCache
import coil3.gif.GifDecoder
import coil3.memory.MemoryCache
import coil3.network.ktor3.KtorNetworkFetcherFactory
import coil3.request.CachePolicy
import coil3.request.addLastModifiedToFileCacheKey
import coil3.request.crossfade
import coil3.svg.SvgDecoder
import com.kyant.fishnet.Fishnet
import com.movtery.zalithlauncher.context.GlobalContext
import com.movtery.zalithlauncher.context.refreshContext
import com.movtery.zalithlauncher.coroutine.TaskSystem
import com.movtery.zalithlauncher.game.account.AccountsManager
import com.movtery.zalithlauncher.game.path.GamePathManager
import com.movtery.zalithlauncher.keepalive.TaskKeepAlive
import com.movtery.zalithlauncher.path.IMAGE_LOADER_CLIENT
import com.movtery.zalithlauncher.path.PathManager
import com.movtery.zalithlauncher.setting.loadAllSettings
import com.movtery.zalithlauncher.ui.activities.showFatalError
import com.movtery.zalithlauncher.ui.activities.showLauncherCrash
import com.movtery.zalithlauncher.utils.device.Architecture
import com.movtery.zalithlauncher.utils.logging.Logger
import com.movtery.zalithlauncher.utils.network.TLSSecurity
import com.movtery.zalithlauncher.utils.writeCrashFile
import com.tencent.mmkv.MMKV
import dagger.hilt.android.HiltAndroidApp
import okio.Path.Companion.toOkioPath
import kotlin.properties.Delegates

@HiltAndroidApp
class ZLApplication : Application(), SingletonImageLoader.Factory {
    companion object {
        @JvmStatic
        var DEVICE_ARCHITECTURE by Delegates.notNull<Int>()
    }

    override fun onCreate() {
        runCatching {
            GlobalContext = this@ZLApplication
            TLSSecurity.install()
            refreshContext(this)

            Fishnet.init(this, PathManager.DIR_NATIVE_LOGS.absolutePath)
            MMKV.initialize(this)
            loadAllSettings(this)
            Logger.initialize(this)
        }.onFailure {
            onLaunchFailed(it)
            return
        }

        //初始化任务保活控制器，需在任何任务开始前完成初始化
        TaskKeepAlive.initialize(this)

        if (!isGameProcess()) logLastGameExit()

        Thread.setDefaultUncaughtExceptionHandler { thread, th ->
            //game process: a failed background job (download, image, scan) must not kill the running game
            if (isGameProcess() && th !is SplashException && th !is OutOfMemoryError &&
                thread !== Looper.getMainLooper().thread
            ) {
                Logger.error("Startup", "Uncaught exception on ${thread.name}, game kept alive", th)
                return@setDefaultUncaughtExceptionHandler
            }
            //停止所有任务
            TaskSystem.stopAll()

            val throwable = if (th is SplashException) th.cause!!
            else th

            Logger.error("Startup", "An exception occurred", throwable)

            writeCrashFile(
                file = PathManager.getLauncherCrashFile(this),
                throwable = throwable
            ) { t ->
                Logger.error("AppCrash", "An exception occurred while saving the crash report", t)
            }

            showLauncherCrash(this@ZLApplication, throwable, th !is SplashException)
            Process.killProcess(Process.myPid())
        }

        super.onCreate()
        runCatching {
            initializeData()
            PathManager.DIR_FILES_PRIVATE = getDir("files", MODE_PRIVATE)
            DEVICE_ARCHITECTURE = Architecture.getDeviceArchitecture()
            //Force x86 lib directory for Asus x86 based zenfones
            if (Architecture.isx86Device() && Architecture.is32BitsDevice) {
                val originalJNIDirectory = applicationInfo.nativeLibraryDir
                applicationInfo.nativeLibraryDir = originalJNIDirectory.take(originalJNIDirectory.lastIndexOf("/")) + "/x86"
            }
        }.onFailure(::onLaunchFailed)
    }

    private fun onLaunchFailed(launchTh: Throwable) {
        val crashReport = PathManager.getLauncherCrashFile(this)
        writeCrashFile(
            file = crashReport,
            throwable = launchTh
        ) {
            Log.w("ZLApplication", "An exception occurred while saving the crash report", it)
        }
        showFatalError(this, launchTh)
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        refreshContext(this)
    }

    override fun newImageLoader(context: PlatformContext): ImageLoader {
        return ImageLoader.Builder(context)
            .memoryCachePolicy(CachePolicy.ENABLED)
            .memoryCache {
                MemoryCache.Builder()
                    // game process shares RAM with the JVM: keep the cache tiny there or Android kills it while scrolling
                    .maxSizePercent(context, if (isGameProcess()) 0.02 else 0.15)
                    .weakReferencesEnabled(true) //弱引用
                    .build()
            }
            .diskCachePolicy(CachePolicy.ENABLED)
            .diskCache {
                DiskCache.Builder()
                    .maxSizeBytes(512L * 1024 * 1024) // 512MB
                    .directory(PathManager.DIR_IMAGE_CACHE.toOkioPath())
                    .build()
            }
            .components {
                add(KtorNetworkFetcherFactory(IMAGE_LOADER_CLIENT))
                //:game 进程内存紧张：动图图标只解码第一帧，不逐帧缓存与重绘
                if (!isGameProcess()) add(GifDecoder.Factory())
                add(SvgDecoder.Factory())
            }
            .addLastModifiedToFileCacheKey(true)
            .crossfade(true)
            .build()
    }

    /** 记录系统上一次结束 :game 进程的原因（内存不足、原生崩溃等），用于排查强制关闭 */
    private fun logLastGameExit() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return
        runCatching {
            val am = getSystemService(android.app.ActivityManager::class.java)
            am.getHistoricalProcessExitReasons(packageName, 0, 5)
                .firstOrNull { it.processName.endsWith(":game") }
                ?.let {
                    Logger.info("GameExit", "reason=${it.reason} status=${it.status} rssKb=${it.rss} pssKb=${it.pss} desc=${it.description}")
                }
        }
    }

    private fun initializeData() {
        AccountsManager.initialize(this)
        GamePathManager.initialize(this)
    }
}

/** 当前是否运行在 :game 进程（与 JVM 共用内存与 GPU） */
fun isGameProcess(): Boolean =
    Build.VERSION.SDK_INT >= Build.VERSION_CODES.P && Application.getProcessName().endsWith(":game")

package com.metrolist.desktop.utils

import com.metrolist.desktop.state.app.AppState
import com.metrolist.desktop.state.playback.PlayerState
import com.metrolist.shared.ui.components.clearLiquidBackgroundArtCache
import com.metrolist.shared.ui.player.clearFullscreenArtworkBleedCache
import com.metrolist.shared.utils.OsUtil
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.launch
import org.jetbrains.skia.Graphics

object SkiaCacheCleaner {
    private val rasterResourceCacheLimitBytes = if (OsUtil.isWindows) 64 * 1024 * 1024 else 8 * 1024 * 1024
    private val fontCacheLimitBytes = if (OsUtil.isWindows) 16 * 1024 * 1024 else 2 * 1024 * 1024
    private var pendingPurgeCount = 0

    fun schedulePurge() {
        pendingPurgeCount = 2
        AppLogger.info("SkiaCacheCleaner", "lyrics closed, will purge after $pendingPurgeCount song changes")
    }

    fun purgeForHiddenWindow() {
        AppState.scope.launch(Dispatchers.Main) {
            clearLiquidBackgroundArtCache()
            clearFullscreenArtworkBleedCache()
        }
        val _ = runCatching { Graphics.purgeAllCaches() }
        DesktopImageLoader.trimMemory()
        NativeMemoryTrimmer.schedule()
    }

    fun initialize() {
        Graphics.resourceCacheTotalLimit =
            if (OsUtil.isWindows) {
                maxOf(Graphics.resourceCacheTotalLimit, rasterResourceCacheLimitBytes)
            } else {
                minOf(Graphics.resourceCacheTotalLimit, rasterResourceCacheLimitBytes)
            }
        Graphics.fontCacheLimit =
            if (OsUtil.isWindows) {
                maxOf(Graphics.fontCacheLimit, fontCacheLimitBytes)
            } else {
                minOf(Graphics.fontCacheLimit, fontCacheLimitBytes)
            }
        AppState.scope.launch {
            PlayerState.player.currentSong.drop(1).collect {
                if (pendingPurgeCount > 0) {
                    pendingPurgeCount--
                    if (pendingPurgeCount == 0) {
                        val beforeFont = Graphics.fontCacheUsed
                        val beforeResource = Graphics.resourceCacheTotalUsed
                        Graphics.purgeAllCaches()
                        NativeMemoryTrimmer.schedule()
                        val afterFont = Graphics.fontCacheUsed
                        val afterResource = Graphics.resourceCacheTotalUsed
                        AppLogger.info(
                            "SkiaCacheCleaner",
                            "purged caches " +
                                "(font: ${beforeFont / 1024}K->${afterFont / 1024}K, " +
                                "resource: ${beforeResource / 1024}K->${afterResource / 1024}K)",
                        )
                        return@collect
                    }
                }
                if (!OsUtil.isWindows) {
                    Graphics.purgeResourceCache()
                }
            }
        }
    }
}

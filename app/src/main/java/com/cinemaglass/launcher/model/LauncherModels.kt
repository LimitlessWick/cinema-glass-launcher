package com.cinemaglass.launcher.model

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.ImageBitmap

@Immutable
data class TvApp(
    val packageName: String,
    val label: String,
    val isLeanback: Boolean,
    val squareIcon: ImageBitmap?,
    val isFullBleedSquare: Boolean,
    val tvBanner: ImageBitmap?,
    val accentArgb: Int? = null
)

enum class DockStyle(val id: String, val label: String) {
    ICONS("icons", "Square Icons"),
    BANNERS("banners", "Wide Banners");

    companion object {
        fun fromId(id: String?): DockStyle =
            entries.firstOrNull { it.id == id } ?: ICONS
    }
}

@Immutable
data class UpdateInfo(
    val versionCode: Int,
    val versionName: String,
    val apkUrl: String,
    val notes: String
)

sealed interface UpdateState {
    data object Idle : UpdateState
    data object Checking : UpdateState
    data object UpToDate : UpdateState
    data class Available(val info: UpdateInfo) : UpdateState
    data class Downloading(val info: UpdateInfo, val progress: Float) : UpdateState
    data class NeedsPermission(val info: UpdateInfo) : UpdateState
    data class Error(val message: String) : UpdateState
}

@Immutable
data class WatchNextItem(
    val id: Long,
    val title: String,
    val subtitle: String,
    val providerPackage: String,
    val providerLabel: String,
    val posterUri: String?,
    val intentUri: String?,
    val playbackPositionMs: Long,
    val durationMs: Long,
    val videoQualityBadge: String
) {
    val progressFraction: Float
        get() = computeProgressFraction(playbackPositionMs, durationMs)

    val remainingLabel: String
        get() = formatRemainingTime(playbackPositionMs, durationMs)

    companion object {
        fun computeProgressFraction(positionMs: Long, durationMs: Long): Float {
            if (durationMs <= 0L || positionMs <= 0L) return 0f
            return (positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)
        }

        fun formatRemainingTime(positionMs: Long, durationMs: Long): String {
            if (durationMs <= 0L) return ""
            val clampedPos = positionMs.coerceIn(0L, durationMs)
            val remainingMin = ((durationMs - clampedPos) / 60_000L).toInt()
            return when {
                clampedPos == 0L -> "${(durationMs / 60_000L).coerceAtLeast(1)}m"
                remainingMin <= 0 -> "<1m left"
                remainingMin >= 60 -> {
                    val hrs = remainingMin / 60
                    val mins = remainingMin % 60
                    if (mins == 0) "${hrs}h left" else "${hrs}h ${mins}m left"
                }
                else -> "${remainingMin}m left"
            }
        }
    }
}

@Immutable
data class TvInputItem(
    val id: String,
    val label: String,
    val typeLabel: String
)

enum class LauncherTab(val label: String) {
    HOME("Home"),
    APPS("Apps"),
    LIVE("Live"),
    INPUTS("Inputs"),
    LIBRARY("Library")
}

sealed interface WatchNextState {
    data class Loaded(val items: List<WatchNextItem>) : WatchNextState
    data object Empty : WatchNextState
    data object PermissionRestricted : WatchNextState
}

enum class NetworkStatus {
    WIFI,
    ETHERNET,
    OFFLINE
}

enum class AppsFilter(val label: String) {
    ALL("All"),
    TV("TV Apps"),
    SIDELOADED("Sideloaded")
}

@Immutable
data class AudioState(
    val volume: Int = 0,
    val maxVolume: Int = 15,
    val isMuted: Boolean = false
) {
    val fraction: Float
        get() = computeFraction(volume, maxVolume, isMuted)

    val percent: Int
        get() = (fraction * 100f).toInt().coerceIn(0, 100)

    companion object {
        fun computeFraction(volume: Int, maxVolume: Int, isMuted: Boolean): Float =
            if (isMuted || maxVolume <= 0) 0f
            else (volume.toFloat() / maxVolume.toFloat()).coerceIn(0f, 1f)
    }
}

enum class WeatherCondition {
    CLEAR_DAY,
    CLEAR_NIGHT,
    PARTLY_CLOUDY,
    CLOUDY,
    RAIN,
    SNOW,
    STORM
}

@Immutable
data class WeatherInfo(
    val tempF: Int,
    val condition: WeatherCondition
)

enum class DayPhase {
    MORNING,
    DAY,
    DUSK,
    NIGHT;

    companion object {
        fun fromHour(hour: Int): DayPhase = when (hour.coerceIn(0, 23)) {
            in 5..10 -> MORNING
            in 11..16 -> DAY
            in 17..20 -> DUSK
            else -> NIGHT
        }
    }
}

@Immutable
data class LauncherPrefs(
    val pinnedPackages: List<String> = emptyList(),
    val hiddenPackages: Set<String> = emptySet(),
    val use24HourClock: Boolean = false,
    val homeOverrideEnabled: Boolean = true,
    val dockSeeded: Boolean = false,
    val dockStyle: String = "icons",
    val autoCheckUpdates: Boolean = true,
    val recentPackages: List<String> = emptyList(),
    val autoSwitchTabs: Boolean = true,
    val oledBackdrop: Boolean = false,
    val showWeather: Boolean = true,
    val uiSoundsEnabled: Boolean = false,
    val autoDayNightTint: Boolean = false,
    val idleScreensaverMinutes: Int = 0
)

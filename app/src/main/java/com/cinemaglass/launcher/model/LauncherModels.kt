package com.cinemaglass.launcher.model

import android.graphics.Bitmap
import androidx.annotation.DrawableRes
import com.cinemaglass.launcher.R

data class TvApp(
    val packageName: String,
    val label: String,
    val isLeanback: Boolean,
    val icon: Bitmap?,
    val accentColor: Int
)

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

data class TvInputItem(
    val id: String,
    val label: String,
    val typeLabel: String
)

data class BackdropTheme(
    val id: String,
    val name: String,
    val subtitle: String,
    @DrawableRes val drawableRes: Int
) {
    companion object {
        val ALL = listOf(
            BackdropTheme(
                id = "kyoto",
                name = "Kyoto Lantern",
                subtitle = "Warm timber eaves & slate twilight",
                drawableRes = R.drawable.bg_kyoto_lantern
            ),
            BackdropTheme(
                id = "arrakis",
                name = "Arrakis Dusk",
                subtitle = "Quiet desert ridges & amber horizon",
                drawableRes = R.drawable.bg_arrakis_dusk
            ),
            BackdropTheme(
                id = "nordic",
                name = "Nordic Fjord",
                subtitle = "Misty slate peaks & calm water",
                drawableRes = R.drawable.bg_nordic_fjord
            ),
            BackdropTheme(
                id = "obsidian",
                name = "Obsidian Studio",
                subtitle = "Charcoal plaster & tungsten wash",
                drawableRes = R.drawable.bg_obsidian_studio
            )
        )

        fun byId(id: String): BackdropTheme = ALL.firstOrNull { it.id == id } ?: ALL.first()
    }
}

enum class LauncherTab(val label: String) {
    HOME("Home"),
    APPS("Apps"),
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

data class LauncherPrefs(
    val pinnedPackages: List<String> = emptyList(),
    val hiddenPackages: Set<String> = emptySet(),
    val backdropThemeId: String = "kyoto",
    val adaptiveAppTint: Boolean = true,
    val use24HourClock: Boolean = false,
    val ambientTimeoutMinutes: Int = 5,
    val homeOverrideEnabled: Boolean = true,
    val showBrandWordmark: Boolean = true,
    val dockSeeded: Boolean = false
)

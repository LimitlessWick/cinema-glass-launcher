package com.cinemaglass.launcher.data

import android.content.Context
import android.content.Intent
import android.database.Cursor
import androidx.tvprovider.media.tv.TvContractCompat
import com.cinemaglass.launcher.model.WatchNextItem
import com.cinemaglass.launcher.model.WatchNextState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class WatchNextRepository(private val context: Context) {

    suspend fun loadWatchNext(appLabels: Map<String, String>): WatchNextState = withContext(Dispatchers.IO) {
        val projection = arrayOf(
            TvContractCompat.WatchNextPrograms._ID,
            TvContractCompat.WatchNextPrograms.COLUMN_TITLE,
            TvContractCompat.WatchNextPrograms.COLUMN_EPISODE_TITLE,
            TvContractCompat.WatchNextPrograms.COLUMN_SHORT_DESCRIPTION,
            TvContractCompat.WatchNextPrograms.COLUMN_SEASON_DISPLAY_NUMBER,
            TvContractCompat.WatchNextPrograms.COLUMN_EPISODE_DISPLAY_NUMBER,
            TvContractCompat.WatchNextPrograms.COLUMN_PACKAGE_NAME,
            TvContractCompat.WatchNextPrograms.COLUMN_POSTER_ART_URI,
            TvContractCompat.WatchNextPrograms.COLUMN_THUMBNAIL_URI,
            TvContractCompat.WatchNextPrograms.COLUMN_INTENT_URI,
            TvContractCompat.WatchNextPrograms.COLUMN_LAST_PLAYBACK_POSITION_MILLIS,
            TvContractCompat.WatchNextPrograms.COLUMN_DURATION_MILLIS,
            TvContractCompat.WatchNextPrograms.COLUMN_VIDEO_WIDTH,
            TvContractCompat.WatchNextPrograms.COLUMN_VIDEO_HEIGHT,
            TvContractCompat.WatchNextPrograms.COLUMN_LAST_ENGAGEMENT_TIME_UTC_MILLIS
        )

        val items = mutableListOf<WatchNextItem>()
        try {
            val cursor = context.contentResolver.query(
                TvContractCompat.WatchNextPrograms.CONTENT_URI,
                projection,
                null,
                null,
                "${TvContractCompat.WatchNextPrograms.COLUMN_LAST_ENGAGEMENT_TIME_UTC_MILLIS} DESC"
            ) ?: return@withContext WatchNextState.Empty

            cursor.use { c ->
                while (c.moveToNext() && items.size < 18) {
                    val title = c.safeString(TvContractCompat.WatchNextPrograms.COLUMN_TITLE) ?: continue
                    if (title.isBlank()) continue
                    val id = c.safeLong(TvContractCompat.WatchNextPrograms._ID)
                    val pkg = c.safeString(TvContractCompat.WatchNextPrograms.COLUMN_PACKAGE_NAME).orEmpty()
                    val epTitle = c.safeString(TvContractCompat.WatchNextPrograms.COLUMN_EPISODE_TITLE)
                    val season = c.safeString(TvContractCompat.WatchNextPrograms.COLUMN_SEASON_DISPLAY_NUMBER)
                    val episode = c.safeString(TvContractCompat.WatchNextPrograms.COLUMN_EPISODE_DISPLAY_NUMBER)
                    val desc = c.safeString(TvContractCompat.WatchNextPrograms.COLUMN_SHORT_DESCRIPTION)

                    val subtitle = buildSubtitle(season, episode, epTitle, desc)
                    val poster = c.safeString(TvContractCompat.WatchNextPrograms.COLUMN_POSTER_ART_URI)
                        ?: c.safeString(TvContractCompat.WatchNextPrograms.COLUMN_THUMBNAIL_URI)
                    val intentUri = c.safeString(TvContractCompat.WatchNextPrograms.COLUMN_INTENT_URI)
                    val pos = c.safeLong(TvContractCompat.WatchNextPrograms.COLUMN_LAST_PLAYBACK_POSITION_MILLIS)
                    val dur = c.safeLong(TvContractCompat.WatchNextPrograms.COLUMN_DURATION_MILLIS)
                    val width = c.safeInt(TvContractCompat.WatchNextPrograms.COLUMN_VIDEO_WIDTH)
                    val height = c.safeInt(TvContractCompat.WatchNextPrograms.COLUMN_VIDEO_HEIGHT)
                    val badge = when {
                        width >= 3800 || height >= 2100 -> "4K"
                        width >= 1900 || height >= 1000 -> "HD"
                        else -> ""
                    }

                    items.add(
                        WatchNextItem(
                            id = id,
                            title = title,
                            subtitle = subtitle,
                            providerPackage = pkg,
                            providerLabel = appLabels[pkg] ?: pkg.substringAfterLast('.').replaceFirstChar { it.uppercase() },
                            posterUri = poster,
                            intentUri = intentUri,
                            playbackPositionMs = pos,
                            durationMs = dur,
                            videoQualityBadge = badge
                        )
                    )
                }
            }
            if (items.isEmpty()) WatchNextState.Empty else WatchNextState.Loaded(items)
        } catch (_: SecurityException) {
            WatchNextState.PermissionRestricted
        } catch (_: Exception) {
            WatchNextState.Empty
        }
    }

    fun launchWatchNext(item: WatchNextItem): Boolean {
        if (!item.intentUri.isNullOrBlank()) {
            val parsed = runCatching {
                Intent.parseUri(item.intentUri, Intent.URI_INTENT_SCHEME).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
            }.getOrNull()
            if (parsed != null && runCatching { context.startActivity(parsed); true }.getOrDefault(false)) {
                return true
            }
        }
        if (item.providerPackage.isNotBlank()) {
            val fallback = context.packageManager.getLeanbackLaunchIntentForPackage(item.providerPackage)
                ?: context.packageManager.getLaunchIntentForPackage(item.providerPackage)
            if (fallback != null) {
                fallback.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                return runCatching { context.startActivity(fallback); true }.getOrDefault(false)
            }
        }
        return false
    }

    private fun buildSubtitle(season: String?, episode: String?, epTitle: String?, desc: String?): String {
        val se = buildString {
            if (!season.isNullOrBlank()) append("S$season")
            if (!episode.isNullOrBlank()) {
                if (isNotEmpty()) append(" · ")
                append("E$episode")
            }
        }
        return when {
            se.isNotBlank() && !epTitle.isNullOrBlank() -> "$se · $epTitle"
            se.isNotBlank() -> se
            !epTitle.isNullOrBlank() -> epTitle
            !desc.isNullOrBlank() -> desc.take(64)
            else -> ""
        }
    }

    private fun Cursor.safeString(column: String): String? {
        val idx = getColumnIndex(column)
        return if (idx >= 0 && !isNull(idx)) getString(idx) else null
    }

    private fun Cursor.safeLong(column: String): Long {
        val idx = getColumnIndex(column)
        return if (idx >= 0 && !isNull(idx)) getLong(idx) else 0L
    }

    private fun Cursor.safeInt(column: String): Int {
        val idx = getColumnIndex(column)
        return if (idx >= 0 && !isNull(idx)) getInt(idx) else 0
    }
}

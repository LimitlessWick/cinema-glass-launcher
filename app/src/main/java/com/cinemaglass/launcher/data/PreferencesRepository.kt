package com.cinemaglass.launcher.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.cinemaglass.launcher.model.LauncherPrefs
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.cinemaGlassDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "cinema_glass_prefs"
)

class PreferencesRepository(private val context: Context) {

    private val syncPrefs = context.getSharedPreferences(SYNC_PREFS_NAME, Context.MODE_PRIVATE)

    val prefsFlow: Flow<LauncherPrefs> = context.cinemaGlassDataStore.data.map { p ->
        val rawPinned = p[KEY_PINNED].orEmpty()
        val pinned = if (rawPinned.isBlank()) emptyList() else rawPinned.split(",").filter { it.isNotBlank() }
        LauncherPrefs(
            pinnedPackages = pinned,
            hiddenPackages = p[KEY_HIDDEN] ?: emptySet(),
            use24HourClock = p[KEY_24H_CLOCK] ?: false,
            homeOverrideEnabled = p[KEY_HOME_OVERRIDE] ?: true,
            dockSeeded = p[KEY_DOCK_SEEDED] ?: false,
            dockStyle = p[KEY_DOCK_STYLE] ?: "icons",
            autoCheckUpdates = p[KEY_AUTO_UPDATES] ?: true,
            recentPackages = decodeList(p[KEY_RECENT]),
            autoSwitchTabs = p[KEY_AUTO_SWITCH_TABS] ?: true,
            oledBackdrop = p[KEY_OLED_BACKDROP] ?: false,
            showWeather = p[KEY_SHOW_WEATHER] ?: true,
            uiSoundsEnabled = p[KEY_UI_SOUNDS] ?: false,
            autoDayNightTint = p[KEY_AUTO_DAY_NIGHT] ?: false,
            idleScreensaverMinutes = p[KEY_IDLE_SCREENSAVER_MIN] ?: 0,
            monochromeIdleCards = p[KEY_MONOCHROME_IDLE] ?: true,
            ambientGlowFollowsFocus = p[KEY_GLOW_FOLLOWS_FOCUS] ?: true
        )
    }

    suspend fun seedPinnedIfEmpty(packages: List<String>) {
        context.cinemaGlassDataStore.edit { p ->
            if (p[KEY_DOCK_SEEDED] != true) {
                p[KEY_PINNED] = packages.distinct().joinToString(",")
                p[KEY_DOCK_SEEDED] = true
            }
        }
    }

    suspend fun togglePinned(packageName: String) {
        context.cinemaGlassDataStore.edit { p ->
            val current = decodeList(p[KEY_PINNED])
            val updated = togglePinnedList(current, packageName)
            p[KEY_PINNED] = updated.joinToString(",")
            p[KEY_DOCK_SEEDED] = true
        }
    }

    suspend fun reorderPinned(packageName: String, direction: Int) {
        context.cinemaGlassDataStore.edit { p ->
            val current = decodeList(p[KEY_PINNED])
            val updated = reorderPinnedList(current, packageName, direction)
            p[KEY_PINNED] = updated.joinToString(",")
        }
    }

    suspend fun toggleHidden(packageName: String) {
        context.cinemaGlassDataStore.edit { p ->
            val hidden = p[KEY_HIDDEN] ?: emptySet()
            val pinned = decodeList(p[KEY_PINNED])
            val (newHidden, newPinned) = toggleHiddenState(hidden, pinned, packageName)
            p[KEY_HIDDEN] = newHidden
            p[KEY_PINNED] = newPinned.joinToString(",")
        }
    }

    suspend fun setUse24HourClock(enabled: Boolean) {
        context.cinemaGlassDataStore.edit { p ->
            p[KEY_24H_CLOCK] = enabled
        }
    }

    suspend fun setHomeOverrideEnabled(enabled: Boolean) {
        syncPrefs.edit().putBoolean(SYNC_KEY_HOME_OVERRIDE, enabled).apply()
        context.cinemaGlassDataStore.edit { p ->
            p[KEY_HOME_OVERRIDE] = enabled
        }
    }

    suspend fun setDockStyle(styleId: String) {
        context.cinemaGlassDataStore.edit { p ->
            p[KEY_DOCK_STYLE] = styleId
        }
    }

    suspend fun setAutoCheckUpdates(enabled: Boolean) {
        context.cinemaGlassDataStore.edit { p ->
            p[KEY_AUTO_UPDATES] = enabled
        }
    }

    suspend fun recordRecentApp(packageName: String) {
        context.cinemaGlassDataStore.edit { p ->
            val updated = recordRecentList(decodeList(p[KEY_RECENT]), packageName)
            p[KEY_RECENT] = updated.joinToString(",")
        }
    }

    suspend fun setAutoSwitchTabs(enabled: Boolean) {
        context.cinemaGlassDataStore.edit { p ->
            p[KEY_AUTO_SWITCH_TABS] = enabled
        }
    }

    suspend fun setOledBackdrop(enabled: Boolean) {
        syncPrefs.edit().putBoolean(SYNC_KEY_OLED_BACKDROP, enabled).apply()
        context.cinemaGlassDataStore.edit { p ->
            p[KEY_OLED_BACKDROP] = enabled
        }
    }

    suspend fun setShowWeather(enabled: Boolean) {
        context.cinemaGlassDataStore.edit { p ->
            p[KEY_SHOW_WEATHER] = enabled
        }
    }

    suspend fun setUiSoundsEnabled(enabled: Boolean) {
        context.cinemaGlassDataStore.edit { p ->
            p[KEY_UI_SOUNDS] = enabled
        }
    }

    suspend fun setAutoDayNightTint(enabled: Boolean) {
        context.cinemaGlassDataStore.edit { p ->
            p[KEY_AUTO_DAY_NIGHT] = enabled
        }
    }

    suspend fun setIdleScreensaverMinutes(minutes: Int) {
        context.cinemaGlassDataStore.edit { p ->
            p[KEY_IDLE_SCREENSAVER_MIN] = minutes
        }
    }

    suspend fun setMonochromeIdleCards(enabled: Boolean) {
        context.cinemaGlassDataStore.edit { p ->
            p[KEY_MONOCHROME_IDLE] = enabled
        }
    }

    suspend fun setAmbientGlowFollowsFocus(enabled: Boolean) {
        context.cinemaGlassDataStore.edit { p ->
            p[KEY_GLOW_FOLLOWS_FOCUS] = enabled
        }
    }

    fun cacheWeatherForDream(tempF: Int, label: String) {
        syncPrefs.edit()
            .putString(SYNC_KEY_WEATHER_TEXT, "$tempF° ${label.uppercase()}")
            .apply()
    }

    fun setBypassStockUntil(epochMs: Long) {
        syncPrefs.edit().putLong(SYNC_KEY_BYPASS_UNTIL, epochMs).apply()
    }

    private fun decodeList(raw: String?): List<String> =
        if (raw.isNullOrBlank()) emptyList() else raw.split(",").filter { it.isNotBlank() }

    companion object {
        const val SYNC_PREFS_NAME = "cinemaglass_sync_prefs"
        const val SYNC_KEY_HOME_OVERRIDE = "home_override_enabled"
        const val SYNC_KEY_BYPASS_UNTIL = "bypass_stock_until_ms"
        const val SYNC_KEY_OLED_BACKDROP = "oled_backdrop"
        const val SYNC_KEY_WEATHER_TEXT = "dream_weather_text"

        private val KEY_PINNED = stringPreferencesKey("pinned_packages")
        private val KEY_HIDDEN = stringSetPreferencesKey("hidden_packages")
        private val KEY_24H_CLOCK = booleanPreferencesKey("use_24h_clock")
        private val KEY_HOME_OVERRIDE = booleanPreferencesKey("home_override_enabled")
        private val KEY_DOCK_SEEDED = booleanPreferencesKey("dock_seeded")
        private val KEY_DOCK_STYLE = stringPreferencesKey("dock_style")
        private val KEY_AUTO_UPDATES = booleanPreferencesKey("auto_check_updates")
        private val KEY_RECENT = stringPreferencesKey("recent_packages")
        private val KEY_AUTO_SWITCH_TABS = booleanPreferencesKey("auto_switch_tabs")
        private val KEY_OLED_BACKDROP = booleanPreferencesKey("oled_backdrop")
        private val KEY_SHOW_WEATHER = booleanPreferencesKey("show_weather")
        private val KEY_UI_SOUNDS = booleanPreferencesKey("ui_sounds_enabled")
        private val KEY_AUTO_DAY_NIGHT = booleanPreferencesKey("auto_day_night_tint")
        private val KEY_IDLE_SCREENSAVER_MIN = intPreferencesKey("idle_screensaver_minutes")
        private val KEY_MONOCHROME_IDLE = booleanPreferencesKey("monochrome_idle_cards")
        private val KEY_GLOW_FOLLOWS_FOCUS = booleanPreferencesKey("ambient_glow_follows_focus")

        fun recordRecentList(current: List<String>, packageName: String, maxCount: Int = 4): List<String> {
            if (packageName.isBlank() || maxCount <= 0) return emptyList()
            return (listOf(packageName) + current.filterNot { it == packageName }).take(maxCount)
        }

        fun togglePinnedList(current: List<String>, packageName: String): List<String> {
            return if (packageName in current) {
                current.filterNot { it == packageName }
            } else {
                current + packageName
            }
        }

        fun reorderPinnedList(current: List<String>, packageName: String, direction: Int): List<String> {
            val idx = current.indexOf(packageName)
            if (idx == -1 || direction == 0) return current
            val target = (idx + direction).coerceIn(0, current.lastIndex)
            if (target == idx) return current
            val mutable = current.toMutableList()
            val item = mutable.removeAt(idx)
            mutable.add(target, item)
            return mutable
        }

        fun toggleHiddenState(
            currentHidden: Set<String>,
            currentPinned: List<String>,
            packageName: String
        ): Pair<Set<String>, List<String>> {
            return if (packageName in currentHidden) {
                (currentHidden - packageName) to currentPinned
            } else {
                (currentHidden + packageName) to currentPinned.filterNot { it == packageName }
            }
        }
    }
}

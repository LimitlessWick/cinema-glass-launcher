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
            backdropThemeId = p[KEY_BACKDROP_THEME] ?: "kyoto",
            chalkThemeId = p[KEY_CHALK_THEME] ?: "midnight",
            oledBlack = p[KEY_OLED_BLACK] ?: false,
            adaptiveAppTint = p[KEY_ADAPTIVE_TINT] ?: true,
            use24HourClock = p[KEY_24H_CLOCK] ?: false,
            ambientTimeoutMinutes = p[KEY_AMBIENT_MINUTES] ?: 5,
            homeOverrideEnabled = p[KEY_HOME_OVERRIDE] ?: true,
            showBrandWordmark = p[KEY_SHOW_WORDMARK] ?: true,
            dockSeeded = p[KEY_DOCK_SEEDED] ?: false,
            dockStyle = p[KEY_DOCK_STYLE] ?: "icons",
            autoCheckUpdates = p[KEY_AUTO_UPDATES] ?: true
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

    suspend fun setBackdropTheme(themeId: String) {
        syncPrefs.edit().putString(SYNC_KEY_THEME, themeId).apply()
        context.cinemaGlassDataStore.edit { p ->
            p[KEY_BACKDROP_THEME] = themeId
        }
    }

    suspend fun setChalkTheme(themeId: String) {
        syncPrefs.edit().putString(SYNC_KEY_CHALK_THEME, themeId).apply()
        context.cinemaGlassDataStore.edit { p ->
            p[KEY_CHALK_THEME] = themeId
        }
    }

    suspend fun setOledBlack(enabled: Boolean) {
        syncPrefs.edit().putBoolean(SYNC_KEY_OLED_BLACK, enabled).apply()
        context.cinemaGlassDataStore.edit { p ->
            p[KEY_OLED_BLACK] = enabled
        }
    }

    suspend fun setAdaptiveAppTint(enabled: Boolean) {
        context.cinemaGlassDataStore.edit { p ->
            p[KEY_ADAPTIVE_TINT] = enabled
        }
    }

    suspend fun setUse24HourClock(enabled: Boolean) {
        context.cinemaGlassDataStore.edit { p ->
            p[KEY_24H_CLOCK] = enabled
        }
    }

    suspend fun setAmbientTimeoutMinutes(minutes: Int) {
        context.cinemaGlassDataStore.edit { p ->
            p[KEY_AMBIENT_MINUTES] = minutes.coerceAtLeast(0)
        }
    }

    suspend fun setShowBrandWordmark(show: Boolean) {
        context.cinemaGlassDataStore.edit { p ->
            p[KEY_SHOW_WORDMARK] = show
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

    fun setBypassStockUntil(epochMs: Long) {
        syncPrefs.edit().putLong(SYNC_KEY_BYPASS_UNTIL, epochMs).apply()
    }

    private fun decodeList(raw: String?): List<String> =
        if (raw.isNullOrBlank()) emptyList() else raw.split(",").filter { it.isNotBlank() }

    companion object {
        const val SYNC_PREFS_NAME = "cinemaglass_sync_prefs"
        const val SYNC_KEY_HOME_OVERRIDE = "home_override_enabled"
        const val SYNC_KEY_BYPASS_UNTIL = "bypass_stock_until_ms"
        const val SYNC_KEY_THEME = "backdrop_theme_id"
        const val SYNC_KEY_CHALK_THEME = "chalk_theme_id"
        const val SYNC_KEY_OLED_BLACK = "oled_black"

        private val KEY_PINNED = stringPreferencesKey("pinned_packages")
        private val KEY_HIDDEN = stringSetPreferencesKey("hidden_packages")
        private val KEY_BACKDROP_THEME = stringPreferencesKey("backdrop_theme_id")
        private val KEY_CHALK_THEME = stringPreferencesKey("chalk_theme_id")
        private val KEY_OLED_BLACK = booleanPreferencesKey("oled_black")
        private val KEY_ADAPTIVE_TINT = booleanPreferencesKey("adaptive_app_tint")
        private val KEY_24H_CLOCK = booleanPreferencesKey("use_24h_clock")
        private val KEY_AMBIENT_MINUTES = intPreferencesKey("ambient_timeout_minutes")
        private val KEY_HOME_OVERRIDE = booleanPreferencesKey("home_override_enabled")
        private val KEY_SHOW_WORDMARK = booleanPreferencesKey("show_brand_wordmark")
        private val KEY_DOCK_SEEDED = booleanPreferencesKey("dock_seeded")
        private val KEY_DOCK_STYLE = stringPreferencesKey("dock_style")
        private val KEY_AUTO_UPDATES = booleanPreferencesKey("auto_check_updates")

        /**
         * Pure helper: toggles [packageName] in the ordered dock list.
         * Unpinned apps are appended to the end when pinned.
         */
        fun togglePinnedList(current: List<String>, packageName: String): List<String> {
            return if (packageName in current) {
                current.filterNot { it == packageName }
            } else {
                current + packageName
            }
        }

        /**
         * Pure helper: shifts [packageName] left (-1) or right (+1) within [current].
         */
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

        /**
         * Pure helper: toggles hidden status; hiding an app also removes it from the dock.
         */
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

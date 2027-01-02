package com.cinemaglass.launcher

import com.cinemaglass.launcher.data.AppRepository
import com.cinemaglass.launcher.data.PreferencesRepository
import com.cinemaglass.launcher.data.UpdateRepository
import com.cinemaglass.launcher.data.WeatherRepository
import com.cinemaglass.launcher.model.AudioState
import com.cinemaglass.launcher.model.DayPhase
import com.cinemaglass.launcher.model.DockStyle
import com.cinemaglass.launcher.model.LauncherTab
import com.cinemaglass.launcher.model.WatchNextItem
import com.cinemaglass.launcher.model.WeatherCondition
import com.cinemaglass.launcher.system.SystemController
import com.cinemaglass.launcher.ui.LauncherViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LauncherLogicTest {

    @Test
    fun togglePinned_addsAndRemovesAppInOrder() {
        val start = listOf("a", "b", "c")
        val afterAdd = PreferencesRepository.togglePinnedList(start, "d")
        assertEquals(listOf("a", "b", "c", "d"), afterAdd)

        val afterRemove = PreferencesRepository.togglePinnedList(afterAdd, "b")
        assertEquals(listOf("a", "c", "d"), afterRemove)
    }

    @Test
    fun reorderPinned_movesLeftAndRightWithinBounds() {
        val start = listOf("a", "b", "c")
        assertEquals(listOf("b", "a", "c"), PreferencesRepository.reorderPinnedList(start, "b", -1))
        assertEquals(listOf("a", "c", "b"), PreferencesRepository.reorderPinnedList(start, "b", +1))
        assertEquals(start, PreferencesRepository.reorderPinnedList(start, "a", -1))
        assertEquals(start, PreferencesRepository.reorderPinnedList(start, "c", +1))
        assertEquals(start, PreferencesRepository.reorderPinnedList(start, "z", +1))
    }

    @Test
    fun toggleHidden_hidingRemovesFromPinnedAndRestoringDoesNotRepin() {
        val hidden = setOf("x")
        val pinned = listOf("a", "b", "c")

        val (hiddenAfterHide, pinnedAfterHide) = PreferencesRepository.toggleHiddenState(hidden, pinned, "b")
        assertTrue("b" in hiddenAfterHide)
        assertTrue("x" in hiddenAfterHide)
        assertEquals(listOf("a", "c"), pinnedAfterHide)

        val (hiddenAfterRestore, pinnedAfterRestore) = PreferencesRepository.toggleHiddenState(hiddenAfterHide, pinnedAfterHide, "b")
        assertFalse("b" in hiddenAfterRestore)
        assertEquals(listOf("a", "c"), pinnedAfterRestore)
    }

    @Test
    fun recordRecentList_prependsDeduplicatesAndCapsAtFour() {
        val r1 = PreferencesRepository.recordRecentList(emptyList(), "a")
        assertEquals(listOf("a"), r1)
        val r2 = PreferencesRepository.recordRecentList(listOf("a", "b", "c", "d"), "e")
        assertEquals(listOf("e", "a", "b", "c"), r2)
        val r3 = PreferencesRepository.recordRecentList(r2, "b")
        assertEquals(listOf("b", "e", "a", "c"), r3)
        assertEquals(emptyList<String>(), PreferencesRepository.recordRecentList(r3, "   "))
    }

    @Test
    fun cacheKeyFor_includesTimestampAndSanitizesSpecialChars() {
        val k1 = AppRepository.cacheKeyFor("com.netflix.ninja", 1000L)
        val k2 = AppRepository.cacheKeyFor("com.netflix.ninja", 2000L)
        assertEquals("com.netflix.ninja_1000", k1)
        assertTrue(k1 != k2)
        assertEquals("com.weird_app_name_42", AppRepository.cacheKeyFor("com.weird/app:name", 42L))
    }

    @Test
    fun weatherRepository_parsesLocationsWeatherAndWmoCodes() {
        val loc = WeatherRepository.parseIpLocationJson("""{"success": true, "latitude": 37.77, "longitude": -122.42}""")
        assertNotNull(loc)
        assertEquals(37.77, loc!!.first, 0.001)
        assertEquals(-122.42, loc.second, 0.001)
        assertNull(WeatherRepository.parseIpLocationJson("""{"success": false}"""))
        assertNull(WeatherRepository.parseIpLocationJson("""{invalid"""))

        val w = WeatherRepository.parseOpenMeteoJson(
            """{"current": {"temperature_2m": 71.6, "weather_code": 0, "is_day": 0}}"""
        )
        assertNotNull(w)
        assertEquals(72, w!!.tempF)
        assertEquals(WeatherCondition.CLEAR_NIGHT, w.condition)
        assertNull(WeatherRepository.parseOpenMeteoJson("""{"current": {}}"""))

        assertEquals(WeatherCondition.CLEAR_DAY, WeatherRepository.mapWmoCode(0, true))
        assertEquals(WeatherCondition.PARTLY_CLOUDY, WeatherRepository.mapWmoCode(2, true))
        assertEquals(WeatherCondition.CLOUDY, WeatherRepository.mapWmoCode(45, true))
        assertEquals(WeatherCondition.RAIN, WeatherRepository.mapWmoCode(61, true))
        assertEquals(WeatherCondition.SNOW, WeatherRepository.mapWmoCode(73, false))
        assertEquals(WeatherCondition.STORM, WeatherRepository.mapWmoCode(95, false))
    }

    @Test
    fun audioState_computeFractionHandlesMuteZeroAndClamping() {
        assertEquals(0.5f, AudioState.computeFraction(5, 10, false), 0.001f)
        assertEquals(0f, AudioState.computeFraction(8, 10, true), 0.001f)
        assertEquals(0f, AudioState.computeFraction(5, 0, false), 0.001f)
        assertEquals(1f, AudioState.computeFraction(20, 15, false), 0.001f)
    }

    @Test
    fun sleepTimer_cyclesOff306090Off() {
        assertEquals(30, LauncherViewModel.nextSleepTimerMinutes(null))
        assertEquals(60, LauncherViewModel.nextSleepTimerMinutes(30))
        assertEquals(60, LauncherViewModel.nextSleepTimerMinutes(18))
        assertEquals(90, LauncherViewModel.nextSleepTimerMinutes(60))
        assertEquals(90, LauncherViewModel.nextSleepTimerMinutes(42))
        assertNull(LauncherViewModel.nextSleepTimerMinutes(90))
        assertNull(LauncherViewModel.nextSleepTimerMinutes(75))
    }

    @Test
    fun idleScreensaver_andDayPhaseAndWeatherLabels() {
        assertEquals(5, LauncherViewModel.nextIdleScreensaverMinutes(0))
        assertEquals(10, LauncherViewModel.nextIdleScreensaverMinutes(5))
        assertEquals(15, LauncherViewModel.nextIdleScreensaverMinutes(10))
        assertEquals(0, LauncherViewModel.nextIdleScreensaverMinutes(15))

        assertEquals(DayPhase.MORNING, DayPhase.fromHour(7))
        assertEquals(DayPhase.DAY, DayPhase.fromHour(14))
        assertEquals(DayPhase.DUSK, DayPhase.fromHour(18))
        assertEquals(DayPhase.NIGHT, DayPhase.fromHour(23))
        assertEquals(DayPhase.NIGHT, DayPhase.fromHour(2))

        assertEquals("Clear", LauncherViewModel.weatherConditionLabel(WeatherCondition.CLEAR_DAY))
        assertEquals("Clear", LauncherViewModel.weatherConditionLabel(WeatherCondition.CLEAR_NIGHT))
        assertEquals("Partly Cloudy", LauncherViewModel.weatherConditionLabel(WeatherCondition.PARTLY_CLOUDY))
        assertEquals("Rain", LauncherViewModel.weatherConditionLabel(WeatherCondition.RAIN))
        assertEquals("Storm", LauncherViewModel.weatherConditionLabel(WeatherCondition.STORM))
    }

    @Test
    fun watchNext_progressAndRemainingEdgeCases() {
        assertEquals(0f, WatchNextItem.computeProgressFraction(0L, 0L), 0.001f)
        assertEquals(0f, WatchNextItem.computeProgressFraction(1000L, 0L), 0.001f)
        assertEquals(0.5f, WatchNextItem.computeProgressFraction(30_000L, 60_000L), 0.001f)
        assertEquals(1f, WatchNextItem.computeProgressFraction(90_000L, 60_000L), 0.001f)

        assertEquals("", WatchNextItem.formatRemainingTime(0L, 0L))
        assertEquals("45m", WatchNextItem.formatRemainingTime(0L, 45 * 60_000L))
        assertEquals("34m left", WatchNextItem.formatRemainingTime(26 * 60_000L, 60 * 60_000L))
        assertEquals("1h 15m left", WatchNextItem.formatRemainingTime(15 * 60_000L, 90 * 60_000L))
        assertEquals("2h left", WatchNextItem.formatRemainingTime(0L + 1L, 120 * 60_000L + 1L))
        assertEquals("<1m left", WatchNextItem.formatRemainingTime(59_800L, 60_000L))
    }

    @Test
    fun dockStyle_fromIdFallsBackToIcons() {
        assertEquals(DockStyle.ICONS, DockStyle.fromId("icons"))
        assertEquals(DockStyle.BANNERS, DockStyle.fromId("banners"))
        assertEquals(DockStyle.ICONS, DockStyle.fromId("unknown"))
        assertEquals(DockStyle.ICONS, DockStyle.fromId(null))
    }

    @Test
    fun updateParser_acceptsOnlyNewerHttpsManifests() {
        val newerJson = """
            {"versionCode": 16, "versionName": "4.2.0", "apkUrl": "https://limitlesswick.github.io/cinema-glass-launcher/cg.apk", "notes": "Dusk Horizon 2x5 Wall"}
        """.trimIndent()
        val parsed = UpdateRepository.parseUpdateInfo(newerJson, currentVersionCode = 15L)
        assertNotNull(parsed)
        assertEquals(16, parsed?.versionCode)
        assertEquals("4.2.0", parsed?.versionName)

        // Equal or older returns null
        assertNull(UpdateRepository.parseUpdateInfo(newerJson, currentVersionCode = 16L))
        assertNull(UpdateRepository.parseUpdateInfo(newerJson, currentVersionCode = 17L))

        // HTTP URL rejected
        val httpJson = """
            {"versionCode": 9, "versionName": "9.0.0", "apkUrl": "http://example.com/cg.apk", "notes": ""}
        """.trimIndent()
        assertNull(UpdateRepository.parseUpdateInfo(httpJson, currentVersionCode = 1L))

        // Malformed JSON returns null
        assertNull(UpdateRepository.parseUpdateInfo("{not valid json", currentVersionCode = 1L))
    }

    @Test
    fun launcherTabs_andLiveTvClassifier() {
        assertEquals(
            listOf(LauncherTab.HOME, LauncherTab.APPS, LauncherTab.LIVE, LauncherTab.INPUTS, LauncherTab.LIBRARY),
            LauncherTab.entries
        )
        assertTrue(SystemController.isLiveTvApp("com.google.android.youtube.tvunplugged", "YouTube TV"))
        assertTrue(SystemController.isLiveTvApp("tv.pluto.android", "Pluto TV"))
        assertTrue(SystemController.isLiveTvApp("com.example.custom", "Plex Live"))
        assertFalse(SystemController.isLiveTvApp("com.android.settings", "Settings"))
        assertFalse(SystemController.isLiveTvApp("com.android.calculator2", "Calculator"))
    }

    @Test
    fun bannerAspectClassifier_handlesAllRatiosCleanly() {
        assertEquals(
            com.cinemaglass.launcher.ui.horizon.HorizonArtBinder.BannerFitMode.FULL_BLEED_16_9,
            com.cinemaglass.launcher.ui.horizon.HorizonArtBinder.classifyBannerAspect(320, 180)
        )
        assertEquals(
            com.cinemaglass.launcher.ui.horizon.HorizonArtBinder.BannerFitMode.FULL_BLEED_16_9,
            com.cinemaglass.launcher.ui.horizon.HorizonArtBinder.classifyBannerAspect(400, 225)
        )
        assertEquals(
            com.cinemaglass.launcher.ui.horizon.HorizonArtBinder.BannerFitMode.FIT_PADDED_WIDE,
            com.cinemaglass.launcher.ui.horizon.HorizonArtBinder.classifyBannerAspect(320, 160)
        )
        assertEquals(
            com.cinemaglass.launcher.ui.horizon.HorizonArtBinder.BannerFitMode.FIT_PADDED_WIDE,
            com.cinemaglass.launcher.ui.horizon.HorizonArtBinder.classifyBannerAspect(400, 120)
        )
        assertEquals(
            com.cinemaglass.launcher.ui.horizon.HorizonArtBinder.BannerFitMode.FIT_PADDED_WIDE,
            com.cinemaglass.launcher.ui.horizon.HorizonArtBinder.classifyBannerAspect(160, 120)
        )
        assertEquals(
            com.cinemaglass.launcher.ui.horizon.HorizonArtBinder.BannerFitMode.FALLBACK_TO_ICON,
            com.cinemaglass.launcher.ui.horizon.HorizonArtBinder.classifyBannerAspect(192, 192)
        )
        assertEquals(
            com.cinemaglass.launcher.ui.horizon.HorizonArtBinder.BannerFitMode.FALLBACK_TO_ICON,
            com.cinemaglass.launcher.ui.horizon.HorizonArtBinder.classifyBannerAspect(0, 0)
        )
    }
}

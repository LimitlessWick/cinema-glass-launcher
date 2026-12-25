package com.cinemaglass.launcher

import com.cinemaglass.launcher.data.PreferencesRepository
import com.cinemaglass.launcher.data.UpdateRepository
import com.cinemaglass.launcher.model.DockStyle
import com.cinemaglass.launcher.model.LauncherTab
import com.cinemaglass.launcher.model.WatchNextItem
import com.cinemaglass.launcher.system.SystemController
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
            {"versionCode": 5, "versionName": "3.0.0", "apkUrl": "https://limitlesswick.github.io/cinema-glass-launcher/cg.apk", "notes": "Liquid Glass"}
        """.trimIndent()
        val parsed = UpdateRepository.parseUpdateInfo(newerJson, currentVersionCode = 4L)
        assertNotNull(parsed)
        assertEquals(5, parsed?.versionCode)
        assertEquals("3.0.0", parsed?.versionName)

        // Equal or older returns null
        assertNull(UpdateRepository.parseUpdateInfo(newerJson, currentVersionCode = 5L))
        assertNull(UpdateRepository.parseUpdateInfo(newerJson, currentVersionCode = 6L))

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
}

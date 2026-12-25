package com.cinemaglass.launcher.service

import android.accessibilityservice.AccessibilityService
import android.content.Context
import android.content.Intent
import android.view.KeyEvent
import android.view.accessibility.AccessibilityEvent
import com.cinemaglass.launcher.MainActivity
import com.cinemaglass.launcher.data.PreferencesRepository

class HomeOverrideAccessibilityService : AccessibilityService() {

    private var lastLaunchMs = 0L

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null || event.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return
        val pkg = event.packageName?.toString() ?: return
        if (pkg !in STOCK_LAUNCHERS) return
        if (!shouldOverrideHome()) return
        bringCinemaGlassToFront()
    }

    override fun onKeyEvent(event: KeyEvent?): Boolean {
        if (event == null) return false
        if (event.keyCode == KeyEvent.KEYCODE_HOME && shouldOverrideHome()) {
            if (event.action == KeyEvent.ACTION_DOWN) {
                bringCinemaGlassToFront()
            }
            return true
        }
        return super.onKeyEvent(event)
    }

    override fun onInterrupt() = Unit

    private fun shouldOverrideHome(): Boolean {
        val prefs = getSharedPreferences(PreferencesRepository.SYNC_PREFS_NAME, Context.MODE_PRIVATE)
        val enabled = prefs.getBoolean(PreferencesRepository.SYNC_KEY_HOME_OVERRIDE, true)
        if (!enabled) return false
        val bypassUntil = prefs.getLong(PreferencesRepository.SYNC_KEY_BYPASS_UNTIL, 0L)
        return System.currentTimeMillis() > bypassUntil
    }

    private fun bringCinemaGlassToFront() {
        val now = System.currentTimeMillis()
        if (now - lastLaunchMs < DEBOUNCE_MS) return
        lastLaunchMs = now
        val intent = Intent(this, MainActivity::class.java).apply {
            addFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_SINGLE_TOP or
                    Intent.FLAG_ACTIVITY_CLEAR_TOP or
                    Intent.FLAG_ACTIVITY_NO_ANIMATION
            )
        }
        runCatching { startActivity(intent) }
    }

    companion object {
        private const val DEBOUNCE_MS = 450L
        private val STOCK_LAUNCHERS = setOf(
            "com.google.android.apps.tv.launcherx",
            "com.google.android.tvlauncher"
        )
    }
}

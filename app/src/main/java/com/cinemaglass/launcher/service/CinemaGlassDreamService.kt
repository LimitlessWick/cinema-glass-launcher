package com.cinemaglass.launcher.service

import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.content.Context
import android.service.dreams.DreamService
import android.view.View
import android.view.animation.AccelerateDecelerateInterpolator
import android.widget.ImageView
import android.widget.TextClock
import android.widget.TextView
import androidx.core.graphics.ColorUtils
import com.cinemaglass.launcher.R
import com.cinemaglass.launcher.data.PreferencesRepository
import com.cinemaglass.launcher.model.BackdropTheme
import com.cinemaglass.launcher.ui.theme.chalkThemeById
import com.cinemaglass.launcher.ui.theme.resolveChalkHex

class CinemaGlassDreamService : DreamService() {

    private var animatorSet: AnimatorSet? = null

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        isInteractive = false
        isFullscreen = true
        setContentView(R.layout.dream_ambient)

        val prefs = getSharedPreferences(PreferencesRepository.SYNC_PREFS_NAME, Context.MODE_PRIVATE)
        val themeId = prefs.getString(PreferencesRepository.SYNC_KEY_THEME, "kyoto") ?: "kyoto"
        val chalkThemeId = prefs.getString(PreferencesRepository.SYNC_KEY_CHALK_THEME, "midnight") ?: "midnight"
        val oled = prefs.getBoolean(PreferencesRepository.SYNC_KEY_OLED_BLACK, false)

        val backdropTheme = BackdropTheme.byId(themeId)
        val chalkHex = resolveChalkHex(chalkThemeById(chalkThemeId), oled)
        val bgColor = chalkHex.bgHex.toInt()
        val chalkColor = chalkHex.chalkHex.toInt()
        val yellowColor = chalkHex.yellowHex.toInt()

        findViewById<View>(R.id.dream_root)?.setBackgroundColor(bgColor)
        val backdrop = findViewById<ImageView>(R.id.dream_backdrop)
        backdrop?.setImageResource(backdropTheme.drawableRes)
        backdrop?.alpha = if (chalkHex.isLight) 0.25f else 0.78f

        findViewById<View>(R.id.dream_scrim)?.setBackgroundColor(
            ColorUtils.setAlphaComponent(bgColor, if (chalkHex.isLight) 205 else 178)
        )
        findViewById<TextClock>(R.id.dream_time)?.setTextColor(
            ColorUtils.setAlphaComponent(chalkColor, 240)
        )
        findViewById<View>(R.id.dream_underline)?.setBackgroundColor(yellowColor)
        findViewById<TextClock>(R.id.dream_date)?.setTextColor(
            ColorUtils.setAlphaComponent(chalkColor, 198)
        )
        findViewById<TextView>(R.id.dream_label)?.setTextColor(
            ColorUtils.setAlphaComponent(chalkColor, 148)
        )

        val clockBox = findViewById<View>(R.id.dream_clock_container)
        if (backdrop != null && clockBox != null) {
            val scaleX = ObjectAnimator.ofFloat(backdrop, View.SCALE_X, 1.04f, 1.13f).apply {
                duration = 28_000L
                repeatMode = ValueAnimator.REVERSE
                repeatCount = ValueAnimator.INFINITE
            }
            val scaleY = ObjectAnimator.ofFloat(backdrop, View.SCALE_Y, 1.04f, 1.13f).apply {
                duration = 28_000L
                repeatMode = ValueAnimator.REVERSE
                repeatCount = ValueAnimator.INFINITE
            }
            val driftX = ObjectAnimator.ofFloat(clockBox, View.TRANSLATION_X, 0f, 36f).apply {
                duration = 42_000L
                repeatMode = ValueAnimator.REVERSE
                repeatCount = ValueAnimator.INFINITE
            }
            val driftY = ObjectAnimator.ofFloat(clockBox, View.TRANSLATION_Y, 0f, -20f).apply {
                duration = 38_000L
                repeatMode = ValueAnimator.REVERSE
                repeatCount = ValueAnimator.INFINITE
            }
            animatorSet = AnimatorSet().apply {
                interpolator = AccelerateDecelerateInterpolator()
                playTogether(scaleX, scaleY, driftX, driftY)
                start()
            }
        }
    }

    override fun onDetachedFromWindow() {
        animatorSet?.cancel()
        animatorSet = null
        super.onDetachedFromWindow()
    }
}

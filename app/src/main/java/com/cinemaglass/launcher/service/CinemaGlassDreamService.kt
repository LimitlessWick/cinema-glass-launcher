package com.cinemaglass.launcher.service

import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.content.Context
import android.service.dreams.DreamService
import android.view.View
import android.view.animation.AccelerateDecelerateInterpolator
import android.widget.ImageView
import com.cinemaglass.launcher.R
import com.cinemaglass.launcher.data.PreferencesRepository
import com.cinemaglass.launcher.model.BackdropTheme

class CinemaGlassDreamService : DreamService() {

    private var animatorSet: AnimatorSet? = null

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        isInteractive = false
        isFullscreen = true
        setContentView(R.layout.dream_ambient)

        val prefs = getSharedPreferences(PreferencesRepository.SYNC_PREFS_NAME, Context.MODE_PRIVATE)
        val themeId = prefs.getString(PreferencesRepository.SYNC_KEY_THEME, "kyoto") ?: "kyoto"
        val theme = BackdropTheme.byId(themeId)

        val backdrop = findViewById<ImageView>(R.id.dream_backdrop)
        val clockBox = findViewById<View>(R.id.dream_clock_container)
        backdrop?.setImageResource(theme.drawableRes)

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

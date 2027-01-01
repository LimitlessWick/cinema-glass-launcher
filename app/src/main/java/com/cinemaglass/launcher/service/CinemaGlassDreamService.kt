package com.cinemaglass.launcher.service

import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.service.dreams.DreamService
import android.view.View
import android.view.animation.AccelerateDecelerateInterpolator
import android.widget.TextView
import com.cinemaglass.launcher.R
import com.cinemaglass.launcher.data.PreferencesRepository

class CinemaGlassDreamService : DreamService() {

    private var animatorSet: AnimatorSet? = null

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        isInteractive = false
        isFullscreen = true
        setContentView(R.layout.dream_ambient)

        val prefs = getSharedPreferences(PreferencesRepository.SYNC_PREFS_NAME, Context.MODE_PRIVATE)
        val weatherText = prefs.getString(PreferencesRepository.SYNC_KEY_WEATHER_TEXT, null)

        val glowView = findViewById<View>(R.id.dream_horizon_glow)
        glowView?.background = GradientDrawable().apply {
            gradientType = GradientDrawable.RADIAL_GRADIENT
            setGradientCenter(0.5f, 1.05f)
            gradientRadius = 720f
            colors = intArrayOf(0x36C69C63, 0x12B48952, Color.TRANSPARENT)
        }

        val weatherView = findViewById<TextView>(R.id.dream_weather)
        if (!weatherText.isNullOrBlank() && weatherView != null) {
            weatherView.text = "·  $weatherText"
            weatherView.visibility = View.VISIBLE
        }

        val clockBox = findViewById<View>(R.id.dream_clock_container)
        if (clockBox != null) {
            val driftX = ObjectAnimator.ofFloat(clockBox, View.TRANSLATION_X, -22f, 22f).apply {
                duration = 46_000L
                repeatMode = ValueAnimator.REVERSE
                repeatCount = ValueAnimator.INFINITE
            }
            val driftY = ObjectAnimator.ofFloat(clockBox, View.TRANSLATION_Y, -14f, 14f).apply {
                duration = 40_000L
                repeatMode = ValueAnimator.REVERSE
                repeatCount = ValueAnimator.INFINITE
            }
            animatorSet = AnimatorSet().apply {
                interpolator = AccelerateDecelerateInterpolator()
                playTogether(driftX, driftY)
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

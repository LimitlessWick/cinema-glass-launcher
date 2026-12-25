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
import android.widget.ImageView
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
        val oledBlack = prefs.getBoolean(PreferencesRepository.SYNC_KEY_OLED_BACKDROP, false)
        val weatherText = prefs.getString(PreferencesRepository.SYNC_KEY_WEATHER_TEXT, null)

        val backdrop = findViewById<ImageView>(R.id.dream_backdrop)
        val scrim = findViewById<View>(R.id.dream_scrim)
        if (oledBlack) {
            backdrop?.visibility = View.GONE
            scrim?.visibility = View.GONE
        } else {
            backdrop?.visibility = View.VISIBLE
            scrim?.visibility = View.VISIBLE
        }

        val weatherView = findViewById<TextView>(R.id.dream_weather)
        if (!weatherText.isNullOrBlank() && weatherView != null) {
            weatherView.text = weatherText
            weatherView.background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = 999f
                setColor(Color.parseColor("#4D151B26"))
                setStroke(1, Color.parseColor("#38FFFFFF"))
            }
            weatherView.visibility = View.VISIBLE
        }

        val clockBox = findViewById<View>(R.id.dream_clock_container)
        if (clockBox != null) {
            val driftX = ObjectAnimator.ofFloat(clockBox, View.TRANSLATION_X, 0f, 44f).apply {
                duration = 42_000L
                repeatMode = ValueAnimator.REVERSE
                repeatCount = ValueAnimator.INFINITE
            }
            val driftY = ObjectAnimator.ofFloat(clockBox, View.TRANSLATION_Y, 0f, -26f).apply {
                duration = 38_000L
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

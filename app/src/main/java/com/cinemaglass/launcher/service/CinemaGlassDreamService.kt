package com.cinemaglass.launcher.service

import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.service.dreams.DreamService
import android.view.View
import android.view.animation.AccelerateDecelerateInterpolator
import com.cinemaglass.launcher.R

class CinemaGlassDreamService : DreamService() {

    private var animatorSet: AnimatorSet? = null

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        isInteractive = false
        isFullscreen = true
        setContentView(R.layout.dream_ambient)

        val clockBox = findViewById<View>(R.id.dream_clock_container)
        if (clockBox != null) {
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

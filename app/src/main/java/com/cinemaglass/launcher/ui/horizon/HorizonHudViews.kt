package com.cinemaglass.launcher.ui.horizon

import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.animation.AccelerateDecelerateInterpolator
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import com.cinemaglass.launcher.model.AudioState
import com.cinemaglass.launcher.model.WeatherInfo
import com.cinemaglass.launcher.ui.LauncherViewModel

/**
 * Floating translucent Now Playing glass pill matching the Horizon Noir HUD mockup.
 * Appears quietly in the upper-middle space only when background audio is playing.
 */
class HorizonNowPlayingPill(
    ctx: Context,
    onPrev: () -> Unit,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onMoveUp: () -> Boolean,
    onMoveDown: () -> Boolean
) : FrameLayout(ctx) {

    private val playPauseOrb: FrameLayout
    private var currentlyVisible = false

    init {
        layoutParams = LayoutParams(
            HorizonTheme.dp(ctx, 356f),
            HorizonTheme.dp(ctx, 56f),
            Gravity.CENTER_HORIZONTAL or Gravity.TOP
        )
        background = HorizonTheme.pillDrawable(ctx, 0xCC15171C.toInt(), HorizonTheme.GOLD_RIM_SUBTLE, 1f)
        visibility = View.GONE
        alpha = 0f

        val row = LinearLayout(ctx).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            layoutParams = LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            setPadding(
                HorizonTheme.dp(ctx, 12f), 0,
                HorizonTheme.dp(ctx, 14f), 0
            )
        }

        // Subtle dark-gold square audio emblem
        val emblem = FrameLayout(ctx).apply {
            val s = HorizonTheme.dp(ctx, 34f)
            layoutParams = LinearLayout.LayoutParams(s, s).apply {
                marginEnd = HorizonTheme.dp(ctx, 12f)
            }
            background = HorizonTheme.cardDrawable(ctx, HorizonTheme.GOLD_PILL_BG, HorizonTheme.GOLD_RIM_SUBTLE, 1f, 9f)
        }
        emblem.addView(
            ImageView(ctx).apply {
                val s = HorizonTheme.dp(ctx, 16f)
                layoutParams = LayoutParams(s, s, Gravity.CENTER)
                setImageDrawable(HorizonIconDrawable(HorizonIconKind.VOLUME, HorizonTheme.GOLD_ACCENT, 1.6f, ctx))
            }
        )

        val meta = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        }
        meta.addView(
            TextView(ctx).apply {
                text = "Now Playing"
                maxLines = 1
                ellipsize = android.text.TextUtils.TruncateAt.END
                setTextColor(HorizonTheme.TEXT_PRIMARY)
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f)
                typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
            }
        )
        meta.addView(
            TextView(ctx).apply {
                text = "Background Audio"
                maxLines = 1
                ellipsize = android.text.TextUtils.TruncateAt.END
                setTextColor(HorizonTheme.TEXT_SECONDARY)
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f)
                typeface = Typeface.create("sans-serif", Typeface.NORMAL)
            }
        )

        val (prevOrb, _) = HorizonUi.makeSmallMediaOrb(ctx, HorizonIconKind.PREV, "Previous", onMoveDown, onMoveUp, onPrev)
        val (ppOrb, _) = HorizonUi.makeSmallMediaOrb(ctx, HorizonIconKind.PAUSE, "Play or Pause", onMoveDown, onMoveUp, onPlayPause)
        val (nextOrb, _) = HorizonUi.makeSmallMediaOrb(ctx, HorizonIconKind.NEXT, "Next", onMoveDown, onMoveUp, onNext)
        playPauseOrb = ppOrb

        row.addView(emblem)
        row.addView(meta)
        row.addView(prevOrb)
        row.addView(ppOrb)
        row.addView(nextOrb)
        addView(row)

        // Subtle champagne-gold hairline progress accent along bottom edge
        val bottomAccent = View(ctx).apply {
            layoutParams = LayoutParams(
                HorizonTheme.dp(ctx, 112f),
                HorizonTheme.dp(ctx, 2f),
                Gravity.BOTTOM or Gravity.START
            ).apply {
                marginStart = HorizonTheme.dp(ctx, 42f)
            }
            background = HorizonTheme.pillDrawable(ctx, HorizonTheme.GOLD_ACCENT, Color.TRANSPARENT, 0f)
        }
        addView(bottomAccent)
    }

    fun setPlaying(playing: Boolean) {
        if (playing == currentlyVisible) return
        currentlyVisible = playing
        if (playing) {
            visibility = View.VISIBLE
            translationY = -HorizonTheme.dpF(context, 8f)
            animate()
                .alpha(1f)
                .translationY(0f)
                .setDuration(220L)
                .setInterpolator(HorizonTheme.LUXURY_EASE)
                .start()
        } else {
            animate()
                .alpha(0f)
                .translationY(-HorizonTheme.dpF(context, 8f))
                .setDuration(160L)
                .withEndAction { visibility = View.GONE }
                .start()
        }
    }

    fun focusPrimaryControl(): Boolean {
        if (visibility != View.VISIBLE) return false
        return playPauseOrb.requestFocus()
    }
}

/**
 * Ultra-slim right-edge vertical Volume HUD pill filled smoothly in champagne gold.
 * Appears on volume changes and auto-fades out calmly.
 */
class HorizonVolumeHud(ctx: Context) : LinearLayout(ctx) {

    private val iconDrawable = HorizonIconDrawable(HorizonIconKind.VOLUME, HorizonTheme.TEXT_SECONDARY, 1.6f, ctx)
    private val mutedDrawable = HorizonIconDrawable(HorizonIconKind.VOLUME_MUTE, HorizonTheme.STATUS_RED, 1.6f, ctx)
    private val iconView: ImageView
    private val valueText: TextView
    private val track: FrameLayout
    private val fill: View

    init {
        orientation = VERTICAL
        gravity = Gravity.CENTER_HORIZONTAL
        layoutParams = FrameLayout.LayoutParams(
            HorizonTheme.dp(ctx, 38f),
            HorizonTheme.dp(ctx, 198f),
            Gravity.END or Gravity.CENTER_VERTICAL
        ).apply {
            marginEnd = HorizonTheme.dp(ctx, 26f)
        }
        setPadding(
            0, HorizonTheme.dp(ctx, 12f),
            0, HorizonTheme.dp(ctx, 14f)
        )
        background = HorizonTheme.pillDrawable(ctx, 0xE014161B.toInt(), 0x2BFFFFFF, 1f)
        visibility = View.GONE
        alpha = 0f

        iconView = ImageView(ctx).apply {
            val s = HorizonTheme.dp(ctx, 16f)
            layoutParams = LayoutParams(s, s)
            setImageDrawable(iconDrawable)
        }

        valueText = TextView(ctx).apply {
            layoutParams = LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = HorizonTheme.dp(ctx, 4f)
                bottomMargin = HorizonTheme.dp(ctx, 10f)
            }
            setTextColor(HorizonTheme.TEXT_SECONDARY)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f)
            fontFeatureSettings = "tnum"
            typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
            text = "0"
        }

        track = FrameLayout(ctx).apply {
            layoutParams = LayoutParams(HorizonTheme.dp(ctx, 5f), 0, 1f)
            background = HorizonTheme.pillDrawable(ctx, 0x26FFFFFF, Color.TRANSPARENT, 0f)
        }

        fill = View(ctx).apply {
            layoutParams = FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                0,
                Gravity.BOTTOM
            )
            background = HorizonTheme.pillDrawable(ctx, HorizonTheme.GOLD_ACCENT, Color.TRANSPARENT, 0f)
        }
        track.addView(fill)

        addView(iconView)
        addView(valueText)
        addView(track)
    }

    fun showAudio(audio: AudioState) {
        iconView.setImageDrawable(if (audio.isMuted) mutedDrawable else iconDrawable)
        valueText.text = if (audio.isMuted) "—" else "${audio.volume}"
        valueText.setTextColor(if (audio.isMuted) HorizonTheme.STATUS_RED else HorizonTheme.GOLD_ACCENT)

        if (visibility != View.VISIBLE) {
            visibility = View.VISIBLE
            translationX = HorizonTheme.dpF(context, 18f)
        }
        animate()
            .alpha(1f)
            .translationX(0f)
            .setDuration(150L)
            .setInterpolator(HorizonTheme.LUXURY_EASE)
            .start()

        track.post {
            val h = (track.height * audio.fraction).toInt().coerceIn(0, track.height)
            val lp = fill.layoutParams
            if (lp.height != h) {
                lp.height = h
                fill.layoutParams = lp
            }
        }
    }

    fun hideSmoothly() {
        if (visibility != View.VISIBLE) return
        animate()
            .alpha(0f)
            .translationX(HorizonTheme.dpF(context, 14f))
            .setDuration(220L)
            .withEndAction { visibility = View.GONE }
            .start()
    }
}

/**
 * Brandless OLED Ambient Screensaver overlay matching the Horizon Noir screensaver mockup:
 * Pure #000000 canvas + warm bronze bottom crescent glow + ultra-thin centered clock & date/weather.
 */
class HorizonScreensaverOverlay(
    ctx: Context,
    onDismiss: () -> Unit
) : FrameLayout(ctx) {

    private val clockBox: LinearLayout
    private val clockView: TextView
    private val sublineView: TextView
    private var driftAnimator: AnimatorSet? = null

    init {
        layoutParams = LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT
        )
        setBackgroundColor(Color.BLACK)
        visibility = View.GONE
        alpha = 0f
        isClickable = true
        setOnClickListener { onDismiss() }

        val crescentGlow = View(ctx).apply {
            layoutParams = LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                HorizonTheme.dp(ctx, 220f),
                Gravity.BOTTOM
            )
            background = GradientDrawable().apply {
                gradientType = GradientDrawable.RADIAL_GRADIENT
                setGradientCenter(0.5f, 1.06f)
                gradientRadius = HorizonTheme.dpF(ctx, 420f)
                colors = intArrayOf(0x36C69C63, 0x12B48952, Color.TRANSPARENT)
            }
        }
        addView(crescentGlow)

        clockBox = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            layoutParams = LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.CENTER
            ).apply {
                bottomMargin = HorizonTheme.dp(ctx, 24f)
            }
        }

        clockView = TextView(ctx).apply {
            setTextColor(HorizonTheme.TEXT_PRIMARY)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 102f)
            letterSpacing = -0.02f
            fontFeatureSettings = "tnum"
            includeFontPadding = false
            typeface = Typeface.create("sans-serif-thin", Typeface.NORMAL)
        }

        sublineView = TextView(ctx).apply {
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = HorizonTheme.dp(ctx, 12f)
            }
            setTextColor(HorizonTheme.TEXT_SECONDARY)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f)
            letterSpacing = 0.16f
            typeface = Typeface.create("sans-serif", Typeface.NORMAL)
        }

        clockBox.addView(clockView)
        clockBox.addView(sublineView)
        addView(clockBox)
    }

    fun updateTimeAndWeather(clockText: String, dateText: String, weather: WeatherInfo?, showWeather: Boolean) {
        clockView.text = clockText
        sublineView.text = if (showWeather && weather != null) {
            val cond = LauncherViewModel.weatherConditionLabel(weather.condition).uppercase()
            "$dateText  ·  ${weather.tempF}° $cond"
        } else {
            dateText
        }
    }

    fun setActive(active: Boolean) {
        if (active && visibility != View.VISIBLE) {
            visibility = View.VISIBLE
            alpha = 0f
            animate().alpha(1f).setDuration(420L).start()
            startBurnInDrift()
        } else if (!active && visibility == View.VISIBLE) {
            stopBurnInDrift()
            animate()
                .alpha(0f)
                .setDuration(180L)
                .withEndAction { visibility = View.GONE }
                .start()
        }
    }

    private fun startBurnInDrift() {
        stopBurnInDrift()
        val dx = HorizonTheme.dpF(context, 18f)
        val dy = HorizonTheme.dpF(context, 12f)
        val ax = ObjectAnimator.ofFloat(clockBox, View.TRANSLATION_X, -dx, dx).apply {
            duration = 46_000L
            repeatMode = ValueAnimator.REVERSE
            repeatCount = ValueAnimator.INFINITE
        }
        val ay = ObjectAnimator.ofFloat(clockBox, View.TRANSLATION_Y, -dy, dy).apply {
            duration = 40_000L
            repeatMode = ValueAnimator.REVERSE
            repeatCount = ValueAnimator.INFINITE
        }
        driftAnimator = AnimatorSet().apply {
            interpolator = AccelerateDecelerateInterpolator()
            playTogether(ax, ay)
            start()
        }
    }

    private fun stopBurnInDrift() {
        driftAnimator?.cancel()
        driftAnimator = null
    }
}

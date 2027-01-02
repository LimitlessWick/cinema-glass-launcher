package com.cinemaglass.launcher.ui.horizon

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.text.TextUtils
import android.util.TypedValue
import android.view.Gravity
import android.view.KeyEvent
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import com.cinemaglass.launcher.model.AudioState

/**
 * Bespoke Horizon Noir pure-View components:
 * - Whisper-quiet circular top-right utility orbs with vector Canvas icons
 * - Luxury modal/sheet action rows with optional leading icon, subtitle, and chevron
 * - Toggle rows with crisp right-aligned gold ON/OFF states
 * - Inline Left/Right volume slider row for Settings
 */
object HorizonUi {

    data class OrbButton(
        val root: FrameLayout,
        val badgeDot: View
    )

    fun makeTopOrb(
        ctx: Context,
        iconKind: HorizonIconKind,
        contentDesc: String,
        onMoveDown: () -> Boolean,
        onClick: () -> Unit
    ): OrbButton {
        val sizePx = HorizonTheme.dp(ctx, 38f)
        val iconDrawable = HorizonIconDrawable(iconKind, HorizonTheme.TEXT_SECONDARY, 1.6f, ctx)

        val root = FrameLayout(ctx).apply {
            layoutParams = LinearLayout.LayoutParams(sizePx, sizePx).apply {
                marginStart = HorizonTheme.dp(ctx, 10f)
            }
            contentDescription = contentDesc
            isFocusable = true
            isFocusableInTouchMode = false
            isClickable = true
            background = HorizonTheme.circleDrawable(
                ctx,
                HorizonTheme.ORB_IDLE_BG,
                HorizonTheme.ORB_IDLE_BORDER,
                1f
            )
        }

        val iconView = ImageView(ctx).apply {
            val iconPx = HorizonTheme.dp(ctx, 18f)
            layoutParams = FrameLayout.LayoutParams(iconPx, iconPx, Gravity.CENTER)
            setImageDrawable(iconDrawable)
        }

        val badgeDot = View(ctx).apply {
            val dotPx = HorizonTheme.dp(ctx, 7f)
            layoutParams = FrameLayout.LayoutParams(dotPx, dotPx, Gravity.TOP or Gravity.END).apply {
                topMargin = HorizonTheme.dp(ctx, 3f)
                marginEnd = HorizonTheme.dp(ctx, 3f)
            }
            background = HorizonTheme.solidCircle(HorizonTheme.GOLD_ACCENT)
            visibility = View.GONE
        }

        root.addView(iconView)
        root.addView(badgeDot)

        root.setOnFocusChangeListener { _, hasFocus ->
            root.background = if (hasFocus) {
                HorizonTheme.circleDrawable(ctx, HorizonTheme.GOLD_ACCENT)
            } else {
                HorizonTheme.circleDrawable(
                    ctx,
                    HorizonTheme.ORB_IDLE_BG,
                    HorizonTheme.ORB_IDLE_BORDER,
                    1f
                )
            }
            iconDrawable.setTintColor(if (hasFocus) HorizonTheme.TEXT_ON_GOLD else HorizonTheme.TEXT_SECONDARY)
            root.animate()
                .scaleX(if (hasFocus) 1.10f else 1f)
                .scaleY(if (hasFocus) 1.10f else 1f)
                .setDuration(HorizonTheme.FOCUS_DURATION_MS)
                .setInterpolator(HorizonTheme.LUXURY_EASE)
                .withLayer()
                .start()
        }

        root.setOnClickListener { onClick() }
        root.setOnKeyListener { _, keyCode, event ->
            if (event.action == KeyEvent.ACTION_DOWN && keyCode == KeyEvent.KEYCODE_DPAD_DOWN) {
                onMoveDown()
            } else false
        }

        return OrbButton(root, badgeDot)
    }

    fun makeSmallMediaOrb(
        ctx: Context,
        iconKind: HorizonIconKind,
        contentDesc: String,
        onMoveDown: () -> Boolean,
        onMoveUp: () -> Boolean,
        onClick: () -> Unit
    ): Pair<FrameLayout, HorizonIconDrawable> {
        val sizePx = HorizonTheme.dp(ctx, 32f)
        val iconDrawable = HorizonIconDrawable(iconKind, HorizonTheme.TEXT_PRIMARY, 1.7f, ctx)

        val root = FrameLayout(ctx).apply {
            layoutParams = LinearLayout.LayoutParams(sizePx, sizePx).apply {
                marginStart = HorizonTheme.dp(ctx, 6f)
            }
            contentDescription = contentDesc
            isFocusable = true
            isFocusableInTouchMode = false
            isClickable = true
            background = HorizonTheme.circleDrawable(ctx, 0x16FFFFFF)
        }

        val iconView = ImageView(ctx).apply {
            val iconPx = HorizonTheme.dp(ctx, 15f)
            layoutParams = FrameLayout.LayoutParams(iconPx, iconPx, Gravity.CENTER)
            setImageDrawable(iconDrawable)
        }
        root.addView(iconView)

        root.setOnFocusChangeListener { _, hasFocus ->
            root.background = if (hasFocus) {
                HorizonTheme.circleDrawable(ctx, HorizonTheme.GOLD_ACCENT)
            } else {
                HorizonTheme.circleDrawable(ctx, 0x16FFFFFF)
            }
            iconDrawable.setTintColor(if (hasFocus) HorizonTheme.TEXT_ON_GOLD else HorizonTheme.TEXT_PRIMARY)
            root.animate()
                .scaleX(if (hasFocus) 1.12f else 1f)
                .scaleY(if (hasFocus) 1.12f else 1f)
                .setDuration(110L)
                .setInterpolator(HorizonTheme.LUXURY_EASE)
                .withLayer()
                .start()
        }

        root.setOnClickListener { onClick() }
        root.setOnKeyListener { _, keyCode, event ->
            if (event.action != KeyEvent.ACTION_DOWN) return@setOnKeyListener false
            when (keyCode) {
                KeyEvent.KEYCODE_DPAD_DOWN -> onMoveDown()
                KeyEvent.KEYCODE_DPAD_UP -> onMoveUp()
                else -> false
            }
        }

        return root to iconDrawable
    }

    fun makeActionRow(
        ctx: Context,
        title: String,
        subtitle: String? = null,
        leadingIcon: HorizonIconKind? = null,
        showChevron: Boolean = false,
        primary: Boolean = false,
        onClick: () -> Unit
    ): LinearLayout {
        val row = LinearLayout(ctx).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                HorizonTheme.dp(ctx, 44f)
            ).apply {
                bottomMargin = HorizonTheme.dp(ctx, 7f)
            }
            setPadding(HorizonTheme.dp(ctx, 14f), 0, HorizonTheme.dp(ctx, 14f), 0)
            isFocusable = true
            isFocusableInTouchMode = false
            isClickable = true
        }

        val leadDrawable = leadingIcon?.let {
            HorizonIconDrawable(it, if (primary) HorizonTheme.GOLD_ACCENT else HorizonTheme.TEXT_SECONDARY, 1.6f, ctx)
        }
        if (leadDrawable != null) {
            row.addView(
                ImageView(ctx).apply {
                    val s = HorizonTheme.dp(ctx, 17f)
                    layoutParams = LinearLayout.LayoutParams(s, s).apply {
                        marginEnd = HorizonTheme.dp(ctx, 12f)
                    }
                    setImageDrawable(leadDrawable)
                }
            )
        }

        val titleView = TextView(ctx).apply {
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            text = title
            maxLines = 1
            ellipsize = TextUtils.TruncateAt.END
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f)
            typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
        }
        row.addView(titleView)

        val subtitleView = if (!subtitle.isNullOrBlank()) {
            TextView(ctx).apply {
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply {
                    marginStart = HorizonTheme.dp(ctx, 8f)
                }
                text = subtitle
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
                typeface = Typeface.create("sans-serif", Typeface.NORMAL)
            }.also { row.addView(it) }
        } else null

        val chevronDrawable = if (showChevron) {
            HorizonIconDrawable(HorizonIconKind.CHEVRON_RIGHT, HorizonTheme.TEXT_MUTED, 1.6f, ctx).also { d ->
                row.addView(
                    ImageView(ctx).apply {
                        val s = HorizonTheme.dp(ctx, 15f)
                        layoutParams = LinearLayout.LayoutParams(s, s).apply {
                            marginStart = HorizonTheme.dp(ctx, 6f)
                        }
                        setImageDrawable(d)
                    }
                )
            }
        } else null

        fun applyStyle(focused: Boolean, isPrimary: Boolean) {
            row.background = when {
                focused -> HorizonTheme.cardDrawable(ctx, HorizonTheme.GOLD_ACCENT, Color.TRANSPARENT, 0f, 11f)
                isPrimary -> HorizonTheme.cardDrawable(ctx, HorizonTheme.GOLD_PILL_BG, HorizonTheme.GOLD_RIM, 1f, 11f)
                else -> HorizonTheme.cardDrawable(ctx, 0xFF1A1C22.toInt(), HorizonTheme.CARD_IDLE_BORDER, 1f, 11f)
            }
            titleView.setTextColor(
                when {
                    focused -> HorizonTheme.TEXT_ON_GOLD
                    isPrimary -> HorizonTheme.GOLD_ACCENT
                    else -> HorizonTheme.TEXT_PRIMARY
                }
            )
            subtitleView?.setTextColor(
                when {
                    focused -> HorizonTheme.TEXT_ON_GOLD
                    else -> HorizonTheme.TEXT_SECONDARY
                }
            )
            leadDrawable?.setTintColor(
                when {
                    focused -> HorizonTheme.TEXT_ON_GOLD
                    isPrimary -> HorizonTheme.GOLD_ACCENT
                    else -> HorizonTheme.TEXT_SECONDARY
                }
            )
            chevronDrawable?.setTintColor(if (focused) HorizonTheme.TEXT_ON_GOLD else HorizonTheme.TEXT_MUTED)
        }

        row.tag = Triple(primary, titleView, ::applyStyle)
        applyStyle(false, primary)

        row.setOnFocusChangeListener { _, hasFocus ->
            val currentPrimary = (row.tag as? Triple<*, *, *>)?.first as? Boolean ?: primary
            applyStyle(hasFocus, currentPrimary)
        }
        row.setOnClickListener { onClick() }
        return row
    }

    @Suppress("UNCHECKED_CAST")
    fun updateActionRow(row: LinearLayout, newTitle: String, primary: Boolean) {
        val triple = row.tag as? Triple<Boolean, TextView, (Boolean, Boolean) -> Unit> ?: return
        triple.second.text = newTitle
        row.tag = Triple(primary, triple.second, triple.third)
        triple.third(row.hasFocus(), primary)
    }

    fun makeToggleRow(
        ctx: Context,
        title: String,
        initialChecked: Boolean,
        onToggle: (Boolean) -> Unit
    ): Pair<LinearLayout, (Boolean) -> Unit> {
        var checked = initialChecked

        val row = LinearLayout(ctx).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                HorizonTheme.dp(ctx, 42f)
            ).apply {
                bottomMargin = HorizonTheme.dp(ctx, 6f)
            }
            setPadding(HorizonTheme.dp(ctx, 14f), 0, HorizonTheme.dp(ctx, 14f), 0)
            isFocusable = true
            isFocusableInTouchMode = false
            isClickable = true
            background = HorizonTheme.cardDrawable(ctx, 0xFF1A1C22.toInt(), HorizonTheme.CARD_IDLE_BORDER, 1f, 11f)
        }

        val label = TextView(ctx).apply {
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
                marginEnd = HorizonTheme.dp(ctx, 10f)
            }
            text = title
            maxLines = 1
            ellipsize = TextUtils.TruncateAt.END
            setTextColor(HorizonTheme.TEXT_PRIMARY)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f)
            typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
        }

        val stateText = TextView(ctx).apply {
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
            letterSpacing = 0.06f
            typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
        }

        val updateVisual: (Boolean) -> Unit = { value ->
            checked = value
            stateText.text = if (value) "ON" else "OFF"
            stateText.setTextColor(
                when {
                    row.hasFocus() -> HorizonTheme.TEXT_ON_GOLD
                    value -> HorizonTheme.GOLD_ACCENT
                    else -> HorizonTheme.TEXT_MUTED
                }
            )
        }
        updateVisual(checked)

        row.setOnFocusChangeListener { _, hasFocus ->
            row.background = if (hasFocus) {
                HorizonTheme.cardDrawable(ctx, HorizonTheme.GOLD_ACCENT, Color.TRANSPARENT, 0f, 11f)
            } else {
                HorizonTheme.cardDrawable(ctx, 0xFF1A1C22.toInt(), HorizonTheme.CARD_IDLE_BORDER, 1f, 11f)
            }
            label.setTextColor(if (hasFocus) HorizonTheme.TEXT_ON_GOLD else HorizonTheme.TEXT_PRIMARY)
            updateVisual(checked)
        }

        row.setOnClickListener { onToggle(!checked) }
        row.addView(label)
        row.addView(stateText)
        return row to updateVisual
    }

    /**
     * Interactive Settings Volume row: press D-pad Left/Right to adjust volume, OK to Mute.
     */
    fun makeVolumeRow(
        ctx: Context,
        onAdjustVolume: (Int) -> Unit,
        onToggleMute: () -> Unit
    ): Pair<LinearLayout, (AudioState) -> Unit> {
        val iconDrawable = HorizonIconDrawable(HorizonIconKind.VOLUME, HorizonTheme.TEXT_SECONDARY, 1.6f, ctx)

        val row = LinearLayout(ctx).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                HorizonTheme.dp(ctx, 44f)
            ).apply {
                bottomMargin = HorizonTheme.dp(ctx, 7f)
            }
            setPadding(HorizonTheme.dp(ctx, 14f), 0, HorizonTheme.dp(ctx, 14f), 0)
            isFocusable = true
            isFocusableInTouchMode = false
            isClickable = true
            background = HorizonTheme.cardDrawable(ctx, 0xFF1A1C22.toInt(), HorizonTheme.CARD_IDLE_BORDER, 1f, 11f)
        }

        val iconView = ImageView(ctx).apply {
            val s = HorizonTheme.dp(ctx, 17f)
            layoutParams = LinearLayout.LayoutParams(s, s).apply {
                marginEnd = HorizonTheme.dp(ctx, 10f)
            }
            setImageDrawable(iconDrawable)
        }

        val track = FrameLayout(ctx).apply {
            layoutParams = LinearLayout.LayoutParams(0, HorizonTheme.dp(ctx, 6f), 1f).apply {
                marginEnd = HorizonTheme.dp(ctx, 12f)
            }
            background = HorizonTheme.pillDrawable(ctx, 0x26FFFFFF, Color.TRANSPARENT, 0f)
        }

        val fill = View(ctx).apply {
            layoutParams = FrameLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, Gravity.START)
            background = HorizonTheme.pillDrawable(ctx, HorizonTheme.GOLD_ACCENT, Color.TRANSPARENT, 0f)
        }
        track.addView(fill)

        val pctText = TextView(ctx).apply {
            setTextColor(HorizonTheme.TEXT_PRIMARY)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
            fontFeatureSettings = "tnum"
            typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
            text = "0%"
        }

        row.addView(iconView)
        row.addView(track)
        row.addView(pctText)

        var lastState = AudioState()
        val applyAudio: (AudioState) -> Unit = { audio ->
            lastState = audio
            pctText.text = if (audio.isMuted) "Muted" else "${audio.percent}%"
            val focused = row.hasFocus()
            iconDrawable.setTintColor(
                when {
                    focused -> HorizonTheme.TEXT_ON_GOLD
                    audio.isMuted -> HorizonTheme.STATUS_RED
                    else -> HorizonTheme.GOLD_ACCENT
                }
            )
            pctText.setTextColor(
                when {
                    focused -> HorizonTheme.TEXT_ON_GOLD
                    audio.isMuted -> HorizonTheme.STATUS_RED
                    else -> HorizonTheme.TEXT_PRIMARY
                }
            )
            fill.background = HorizonTheme.pillDrawable(
                ctx,
                if (focused) HorizonTheme.TEXT_ON_GOLD else HorizonTheme.GOLD_ACCENT,
                Color.TRANSPARENT,
                0f
            )
            track.post {
                val w = (track.width * audio.fraction).toInt().coerceIn(0, track.width)
                val lp = fill.layoutParams
                if (lp.width != w) {
                    lp.width = w
                    fill.layoutParams = lp
                }
            }
        }

        row.setOnFocusChangeListener { _, hasFocus ->
            row.background = if (hasFocus) {
                HorizonTheme.cardDrawable(ctx, HorizonTheme.GOLD_ACCENT, Color.TRANSPARENT, 0f, 11f)
            } else {
                HorizonTheme.cardDrawable(ctx, 0xFF1A1C22.toInt(), HorizonTheme.CARD_IDLE_BORDER, 1f, 11f)
            }
            applyAudio(lastState)
        }
        row.setOnClickListener { onToggleMute() }
        row.setOnKeyListener { _, keyCode, event ->
            if (event.action != KeyEvent.ACTION_DOWN) return@setOnKeyListener false
            when (keyCode) {
                KeyEvent.KEYCODE_DPAD_LEFT -> {
                    onAdjustVolume(-1)
                    true
                }
                KeyEvent.KEYCODE_DPAD_RIGHT -> {
                    onAdjustVolume(+1)
                    true
                }
                else -> false
            }
        }

        return row to applyAudio
    }

    fun makeSectionLabel(ctx: Context, title: String): TextView = TextView(ctx).apply {
        layoutParams = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply {
            topMargin = HorizonTheme.dp(ctx, 14f)
            bottomMargin = HorizonTheme.dp(ctx, 7f)
        }
        text = title.uppercase()
        setTextColor(HorizonTheme.TEXT_MUTED)
        setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.5f)
        letterSpacing = 0.16f
        typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
    }

    fun makeOverlayScrim(ctx: Context, onDismiss: () -> Unit): FrameLayout = FrameLayout(ctx).apply {
        layoutParams = FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT
        )
        setBackgroundColor(HorizonTheme.SCRIM)
        visibility = View.GONE
        isClickable = true
        setOnClickListener { onDismiss() }
    }
}

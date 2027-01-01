package com.cinemaglass.launcher.ui.horizon

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.text.TextUtils
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView

/**
 * Shared pure-View button/row builders for Cinema Horizon overlays
 * (Settings sheet, App Options modal, Inputs picker).
 */
object HorizonUi {

    fun makeActionButton(
        ctx: Context,
        label: String,
        primary: Boolean = false,
        onClick: () -> Unit
    ): TextView {
        val btn = TextView(ctx).apply {
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                HorizonTheme.dp(ctx, 44f)
            ).apply {
                bottomMargin = HorizonTheme.dp(ctx, 8f)
            }
            gravity = Gravity.CENTER_VERTICAL or Gravity.START
            setPadding(HorizonTheme.dp(ctx, 16f), 0, HorizonTheme.dp(ctx, 16f), 0)
            text = label
            maxLines = 1
            ellipsize = TextUtils.TruncateAt.END
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
            typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
            isFocusable = true
            isFocusableInTouchMode = false
            isClickable = true
        }
        styleActionButton(btn, primary, false)
        btn.setOnFocusChangeListener { _, hasFocus ->
            val currentPrimary = btn.tag as? Boolean ?: primary
            styleActionButton(btn, currentPrimary, hasFocus)
        }
        btn.setOnClickListener { onClick() }
        btn.tag = primary
        return btn
    }

    fun styleActionButton(btn: TextView, primary: Boolean, focused: Boolean) {
        val ctx = btn.context
        btn.tag = primary
        when {
            focused -> {
                btn.background = HorizonTheme.cardDrawable(
                    ctx,
                    HorizonTheme.GOLD_ACCENT,
                    Color.TRANSPARENT,
                    0f,
                    12f
                )
                btn.setTextColor(HorizonTheme.TEXT_ON_GOLD)
            }
            primary -> {
                btn.background = HorizonTheme.cardDrawable(
                    ctx,
                    HorizonTheme.GOLD_PILL_FOCUS,
                    HorizonTheme.GOLD_RIM,
                    1f,
                    12f
                )
                btn.setTextColor(HorizonTheme.GOLD_ACCENT)
            }
            else -> {
                btn.background = HorizonTheme.cardDrawable(
                    ctx,
                    0xFF1D1E24.toInt(),
                    HorizonTheme.CARD_BORDER,
                    1f,
                    12f
                )
                btn.setTextColor(HorizonTheme.TEXT_PRIMARY)
            }
        }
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
                HorizonTheme.dp(ctx, 44f)
            ).apply {
                bottomMargin = HorizonTheme.dp(ctx, 8f)
            }
            setPadding(HorizonTheme.dp(ctx, 16f), 0, HorizonTheme.dp(ctx, 16f), 0)
            isFocusable = true
            isFocusableInTouchMode = false
            isClickable = true
            background = HorizonTheme.cardDrawable(ctx, 0xFF1D1E24.toInt(), HorizonTheme.CARD_BORDER, 1f, 12f)
        }

        val label = TextView(ctx).apply {
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            text = title
            setTextColor(HorizonTheme.TEXT_PRIMARY)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
            typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
        }

        val stateText = TextView(ctx).apply {
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
            typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
        }

        val updateVisual: (Boolean) -> Unit = { value ->
            checked = value
            stateText.text = if (value) "ON" else "OFF"
            stateText.setTextColor(
                if (row.hasFocus()) HorizonTheme.TEXT_ON_GOLD
                else if (value) HorizonTheme.GOLD_ACCENT
                else HorizonTheme.TEXT_MUTED
            )
        }
        updateVisual(checked)

        row.setOnFocusChangeListener { _, hasFocus ->
            row.background = if (hasFocus) {
                HorizonTheme.cardDrawable(ctx, HorizonTheme.GOLD_ACCENT, Color.TRANSPARENT, 0f, 12f)
            } else {
                HorizonTheme.cardDrawable(ctx, 0xFF1D1E24.toInt(), HorizonTheme.CARD_BORDER, 1f, 12f)
            }
            label.setTextColor(if (hasFocus) HorizonTheme.TEXT_ON_GOLD else HorizonTheme.TEXT_PRIMARY)
            updateVisual(checked)
        }

        row.setOnClickListener {
            onToggle(!checked)
        }

        row.addView(label)
        row.addView(stateText)
        return row to updateVisual
    }

    fun makeSectionLabel(ctx: Context, title: String): TextView = TextView(ctx).apply {
        layoutParams = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply {
            topMargin = HorizonTheme.dp(ctx, 14f)
            bottomMargin = HorizonTheme.dp(ctx, 8f)
        }
        text = title.uppercase()
        setTextColor(HorizonTheme.TEXT_MUTED)
        setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f)
        letterSpacing = 0.14f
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

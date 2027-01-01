package com.cinemaglass.launcher.ui.horizon

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.Shader
import android.graphics.drawable.GradientDrawable
import android.util.TypedValue
import android.view.View
import android.view.animation.DecelerateInterpolator
import kotlin.math.roundToInt

/**
 * Cinema Horizon design tokens and fast zero-allocation Android View helpers.
 * Deep warm charcoal-obsidian canvas with muted champagne-gold accents.
 */
object HorizonTheme {
    // Palette
    const val BG_BASE = 0xFF0C0D10.toInt()
    const val BG_TOP = 0xFF15161B.toInt()
    const val BG_BOTTOM = 0xFF090A0D.toInt()
    const val GOLD_GLOW = 0x26D4AF6A.toInt()
    const val GOLD_GLOW_MID = 0x0BD4AF6A.toInt()

    const val GOLD_ACCENT = 0xFFD9C08C.toInt()
    const val GOLD_RIM = 0xCCF0D9A8.toInt()
    const val GOLD_DIVIDER = 0x45D4AF6A.toInt()
    const val GOLD_PILL_FOCUS = 0xFF2C271E.toInt()

    const val CARD_BG = 0xFF1A1B20.toInt()
    const val CARD_BG_FOCUSED = 0xFF242322.toInt()
    const val CARD_BORDER = 0x24FFFFFF.toInt()

    const val PILL_BG = 0xFF191A1F.toInt()
    const val PILL_BORDER = 0x26FFFFFF.toInt()
    const val SHEET_BG = 0xF5121317.toInt()
    const val SCRIM = 0xB8050608.toInt()

    const val TEXT_PRIMARY = 0xFFF2F1EE.toInt()
    const val TEXT_SECONDARY = 0xFF9C9DA6.toInt()
    const val TEXT_MUTED = 0xFF6B6C74.toInt()
    const val TEXT_ON_GOLD = 0xFF14120D.toInt()

    const val STATUS_GREEN = 0xFF56C271.toInt()
    const val STATUS_RED = 0xFFE35D5B.toInt()

    val FOCUS_INTERPOLATOR = DecelerateInterpolator(1.6f)
    const val FOCUS_DURATION_MS = 120L

    fun dp(ctx: Context, value: Float): Int =
        TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value, ctx.resources.displayMetrics)
            .roundToInt()

    fun dpF(ctx: Context, value: Float): Float =
        TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value, ctx.resources.displayMetrics)

    fun cardDrawable(
        ctx: Context,
        bgColor: Int = CARD_BG,
        borderColor: Int = CARD_BORDER,
        borderDp: Float = 1f,
        radiusDp: Float = 14f
    ): GradientDrawable = GradientDrawable().apply {
        shape = GradientDrawable.RECTANGLE
        cornerRadius = dpF(ctx, radiusDp)
        setColor(bgColor)
        setStroke(dp(ctx, borderDp), borderColor)
    }

    fun pillDrawable(
        ctx: Context,
        bgColor: Int = PILL_BG,
        borderColor: Int = PILL_BORDER,
        borderDp: Float = 1f
    ): GradientDrawable = GradientDrawable().apply {
        shape = GradientDrawable.RECTANGLE
        cornerRadius = dpF(ctx, 999f)
        setColor(bgColor)
        if (borderDp > 0f) {
            setStroke(dp(ctx, borderDp), borderColor)
        }
    }

    fun circleDrawable(color: Int): GradientDrawable = GradientDrawable().apply {
        shape = GradientDrawable.OVAL
        setColor(color)
    }

    /**
     * Soft warm champagne-gold top-edge sheen overlay shown only when a card is focused.
     */
    fun focusSheenDrawable(ctx: Context, radiusDp: Float = 14f): GradientDrawable =
        GradientDrawable(
            GradientDrawable.Orientation.TOP_BOTTOM,
            intArrayOf(0x28F0D9A8, 0x0AFFFFFF, Color.TRANSPARENT)
        ).apply {
            cornerRadius = dpF(ctx, radiusDp)
        }
}

/**
 * Zero-allocation ambient Cinema Horizon backdrop:
 * - Warm charcoal-obsidian vertical gradient
 * - Subtle champagne-gold radial glow in the upper right
 * Shaders are constructed only in onSizeChanged(), never per frame.
 */
class HorizonBackgroundView(context: Context) : View(context) {
    private val basePaint = Paint(Paint.DITHER_FLAG)
    private val glowPaint = Paint(Paint.DITHER_FLAG)

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        if (w <= 0 || h <= 0) return

        basePaint.shader = LinearGradient(
            0f, 0f, 0f, h.toFloat(),
            intArrayOf(HorizonTheme.BG_TOP, HorizonTheme.BG_BASE, HorizonTheme.BG_BOTTOM),
            floatArrayOf(0f, 0.55f, 1f),
            Shader.TileMode.CLAMP
        )

        glowPaint.shader = RadialGradient(
            w * 0.82f,
            h * 0.16f,
            w * 0.58f,
            intArrayOf(HorizonTheme.GOLD_GLOW, HorizonTheme.GOLD_GLOW_MID, Color.TRANSPARENT),
            floatArrayOf(0f, 0.45f, 1f),
            Shader.TileMode.CLAMP
        )
    }

    override fun onDraw(canvas: Canvas) {
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), basePaint)
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), glowPaint)
    }
}

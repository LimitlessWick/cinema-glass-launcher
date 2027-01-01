package com.cinemaglass.launcher.ui.horizon

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorFilter
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.PixelFormat
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.animation.PathInterpolator
import android.widget.FrameLayout
import kotlin.math.roundToInt

/**
 * Horizon Noir design tokens & zero-allocation native View helpers.
 * Deep obsidian charcoal with a living warm bronze/champagne-gold horizon glow.
 */
object HorizonTheme {
    // Obsidian & Bronze Palette
    const val BG_BASE = 0xFF0A0B0E.toInt()
    const val BG_TOP = 0xFF111217.toInt()
    const val BG_MID = 0xFF0B0C10.toInt()
    const val BG_BOTTOM = 0xFF07080A.toInt()
    const val BG_OLED = 0xFF000000.toInt()

    const val BRONZE_GLOW_CORE = 0x38C69C63.toInt()
    const val BRONZE_GLOW_MID = 0x16B48952.toInt()

    const val GOLD_ACCENT = 0xFFE2C78E.toInt()
    const val GOLD_RIM = 0xE6F2DCB0.toInt()
    const val GOLD_RIM_SUBTLE = 0x45E2C78E.toInt()
    const val GOLD_PILL_BG = 0xFF28231B.toInt()

    const val CARD_IDLE_BG = 0xFF1A1C21.toInt()
    const val CARD_FOCUS_BG = 0xFF141519.toInt()
    const val CARD_IDLE_BORDER = 0x22FFFFFF.toInt()

    const val ORB_IDLE_BG = 0x1CFFFFFF
    const val ORB_IDLE_BORDER = 0x26FFFFFF
    const val PILL_BG = 0xFF17191E.toInt()
    const val PILL_BORDER = 0x24FFFFFF.toInt()

    const val SHEET_BG = 0xF5101115.toInt()
    const val MODAL_BG = 0xF5131419.toInt()
    const val SCRIM = 0xC4040507.toInt()

    const val TEXT_PRIMARY = 0xFFF3F2EE.toInt()
    const val TEXT_SECONDARY = 0xFF9C9DA6.toInt()
    const val TEXT_MUTED = 0xFF666770.toInt()
    const val TEXT_ON_GOLD = 0xFF12100B.toInt()

    const val STATUS_GREEN = 0xFF4CD97B.toInt()
    const val STATUS_RED = 0xFFE65F5C.toInt()

    // Luxury Apple/tvOS-caliber deceleration curve
    val LUXURY_EASE = PathInterpolator(0.22f, 1.0f, 0.36f, 1.0f)
    const val FOCUS_DURATION_MS = 155L
    const val GLOW_DRIFT_DURATION_MS = 460L

    fun dp(ctx: Context, value: Float): Int =
        TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value, ctx.resources.displayMetrics)
            .roundToInt()

    fun dpF(ctx: Context, value: Float): Float =
        TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value, ctx.resources.displayMetrics)

    fun cardDrawable(
        ctx: Context,
        bgColor: Int = CARD_IDLE_BG,
        borderColor: Int = CARD_IDLE_BORDER,
        borderDp: Float = 1f,
        radiusDp: Float = 14f
    ): GradientDrawable = GradientDrawable().apply {
        shape = GradientDrawable.RECTANGLE
        cornerRadius = dpF(ctx, radiusDp)
        setColor(bgColor)
        if (borderDp > 0f) {
            setStroke(dp(ctx, borderDp), borderColor)
        }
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

    fun circleDrawable(
        ctx: Context,
        bgColor: Int,
        borderColor: Int = Color.TRANSPARENT,
        borderDp: Float = 0f
    ): GradientDrawable = GradientDrawable().apply {
        shape = GradientDrawable.OVAL
        setColor(bgColor)
        if (borderDp > 0f && borderColor != Color.TRANSPARENT) {
            setStroke(dp(ctx, borderDp), borderColor)
        }
    }

    fun solidCircle(color: Int): GradientDrawable = GradientDrawable().apply {
        shape = GradientDrawable.OVAL
        setColor(color)
    }

    /**
     * Left-bordered sheet background for the right-side Settings panel.
     */
    fun settingsSheetDrawable(ctx: Context): Drawable = object : Drawable() {
        private val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = SHEET_BG
            style = Paint.Style.FILL
        }
        private val rimPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = GOLD_RIM
            style = Paint.Style.FILL
        }
        private val rimWidth = dpF(ctx, 1.4f)

        override fun draw(canvas: Canvas) {
            val b = bounds
            canvas.drawRect(b, bgPaint)
            canvas.drawRect(
                b.left.toFloat(),
                b.top.toFloat(),
                b.left + rimWidth,
                b.bottom.toFloat(),
                rimPaint
            )
        }

        override fun setAlpha(alpha: Int) {
            bgPaint.alpha = alpha
        }

        override fun setColorFilter(colorFilter: ColorFilter?) {
            bgPaint.colorFilter = colorFilter
        }

        @Deprecated("Deprecated in Java")
        override fun getOpacity(): Int = PixelFormat.TRANSLUCENT
    }
}

/**
 * Focused card halo & rim drawable designed to sit inside a View padded with [bleedDp]
 * around the card body, so the warm champagne-gold outer glow renders with ZERO edge clipping.
 */
class HorizonFocusRimDrawable(
    ctx: Context,
    radiusDp: Float = 13f,
    bleedDp: Float = 4f
) : Drawable() {
    private val cardRadius = HorizonTheme.dpF(ctx, radiusDp)
    private val bleed = HorizonTheme.dpF(ctx, bleedDp)
    private val outerAuraPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = HorizonTheme.dpF(ctx, 4.0f)
        color = 0x22E2C78E
    }
    private val midAuraPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = HorizonTheme.dpF(ctx, 2.2f)
        color = 0x4CF0D9A8
    }
    private val rimPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = HorizonTheme.dpF(ctx, 1.35f)
        color = HorizonTheme.GOLD_RIM
    }
    private val sheenPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }
    private val cardRect = RectF()
    private val outerRect = RectF()
    private val midRect = RectF()

    override fun onBoundsChange(bounds: android.graphics.Rect) {
        super.onBoundsChange(bounds)
        val innerTop = bounds.top + bleed
        val innerH = (bounds.height() - bleed * 2f).coerceAtLeast(1f)
        sheenPaint.shader = LinearGradient(
            0f, innerTop,
            0f, innerTop + innerH * 0.44f,
            intArrayOf(0x20F5E1B8, Color.TRANSPARENT),
            floatArrayOf(0f, 1f),
            Shader.TileMode.CLAMP
        )
    }

    override fun draw(canvas: Canvas) {
        val b = bounds
        if (b.width() <= bleed * 2 || b.height() <= bleed * 2) return
        val l = b.left + bleed
        val t = b.top + bleed
        val r = b.right - bleed
        val bot = b.bottom - bleed

        cardRect.set(l, t, r, bot)
        midRect.set(l - bleed * 0.35f, t - bleed * 0.35f, r + bleed * 0.35f, bot + bleed * 0.35f)
        outerRect.set(l - bleed * 0.55f, t - bleed * 0.55f, r + bleed * 0.55f, bot + bleed * 0.55f)

        canvas.drawRoundRect(outerRect, cardRadius + bleed * 0.4f, cardRadius + bleed * 0.4f, outerAuraPaint)
        canvas.drawRoundRect(midRect, cardRadius + bleed * 0.25f, cardRadius + bleed * 0.25f, midAuraPaint)
        canvas.drawRoundRect(cardRect, cardRadius, cardRadius, sheenPaint)
        canvas.drawRoundRect(cardRect, cardRadius, cardRadius, rimPaint)
    }

    override fun setAlpha(alpha: Int) {
        outerAuraPaint.alpha = (0x22 * alpha) / 255
        midAuraPaint.alpha = (0x4C * alpha) / 255
        rimPaint.alpha = (0xE6 * alpha) / 255
        sheenPaint.alpha = alpha
    }

    override fun setColorFilter(colorFilter: ColorFilter?) = Unit

    @Deprecated("Deprecated in Java")
    override fun getOpacity(): Int = PixelFormat.TRANSLUCENT
}

/**
 * Living Horizon Noir canvas:
 * - Static pre-baked charcoal-obsidian gradient (or pure OLED black)
 * - GPU-transformed child layer holding a warm bronze horizon glow along the bottom edge
 *   that gently glides horizontally to follow your focused app card with zero redraws!
 */
class HorizonLivingCanvas(context: Context) : FrameLayout(context) {

    private var oledBlack: Boolean = false
    private var followFocus: Boolean = true

    private val baseLayer = object : View(context) {
        private val paint = Paint(Paint.DITHER_FLAG)

        override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
            super.onSizeChanged(w, h, oldw, oldh)
            if (w <= 0 || h <= 0) return
            paint.shader = LinearGradient(
                0f, 0f, 0f, h.toFloat(),
                intArrayOf(HorizonTheme.BG_TOP, HorizonTheme.BG_MID, HorizonTheme.BG_BOTTOM),
                floatArrayOf(0f, 0.55f, 1f),
                Shader.TileMode.CLAMP
            )
        }

        override fun onDraw(canvas: Canvas) {
            if (oledBlack) {
                canvas.drawColor(HorizonTheme.BG_OLED)
            } else {
                canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), paint)
            }
        }
    }

    private val bronzeGlowLayer = object : View(context) {
        private val glowPaint = Paint(Paint.DITHER_FLAG)

        override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
            super.onSizeChanged(w, h, oldw, oldh)
            if (w <= 0 || h <= 0) return
            glowPaint.shader = RadialGradient(
                w * 0.5f,
                h * 1.06f,
                w * 0.42f,
                intArrayOf(
                    HorizonTheme.BRONZE_GLOW_CORE,
                    HorizonTheme.BRONZE_GLOW_MID,
                    Color.TRANSPARENT
                ),
                floatArrayOf(0f, 0.42f, 1f),
                Shader.TileMode.CLAMP
            )
        }

        override fun onDraw(canvas: Canvas) {
            canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), glowPaint)
        }
    }

    init {
        clipChildren = false
        addView(
            baseLayer,
            LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
        )
        addView(
            bronzeGlowLayer,
            LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT, Gravity.BOTTOM)
        )
        bronzeGlowLayer.setLayerType(LAYER_TYPE_HARDWARE, null)
    }

    fun configure(oledBlack: Boolean, followFocus: Boolean) {
        val changed = this.oledBlack != oledBlack
        this.oledBlack = oledBlack
        this.followFocus = followFocus
        if (changed) {
            baseLayer.invalidate()
        }
        bronzeGlowLayer.animate()
            .alpha(if (oledBlack) 0.45f else 1f)
            .setDuration(240L)
            .start()
        if (!followFocus) {
            glideGlowToNormalizedX(0.5f)
        }
    }

    /**
     * Smoothly glides the bottom bronze horizon light toward normalized screen X in [0f, 1f].
     * Pure GPU translationX — zero redraws, zero allocations.
     */
    fun glideGlowToNormalizedX(normalizedX: Float) {
        if (width <= 0) return
        val targetNorm = if (followFocus) normalizedX.coerceIn(0.12f, 0.88f) else 0.5f
        val maxShift = width * 0.24f
        val targetTx = (targetNorm - 0.5f) * 2f * maxShift
        bronzeGlowLayer.animate()
            .translationX(targetTx)
            .setDuration(HorizonTheme.GLOW_DRIFT_DURATION_MS)
            .setInterpolator(HorizonTheme.LUXURY_EASE)
            .start()
    }
}

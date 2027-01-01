package com.cinemaglass.launcher.ui.horizon

import android.content.Context
import android.graphics.Bitmap
import android.graphics.ColorFilter
import android.graphics.Outline
import android.graphics.Rect
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.ViewOutlineProvider
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.cinemaglass.launcher.model.TvApp

/**
 * FrameLayout that locks its height to an exact aspect ratio (e.g., 16:9) of its measured width,
 * guaranteeing zero banner distortion or cropping across all TV screen densities.
 */
class AspectFrameLayout(
    context: Context,
    private val aspectRatio: Float = 16f / 9f
) : FrameLayout(context) {

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val width = MeasureSpec.getSize(widthMeasureSpec)
        if (width > 0 && MeasureSpec.getMode(widthMeasureSpec) != MeasureSpec.UNSPECIFIED) {
            val height = (width / aspectRatio).toInt().coerceAtLeast(1)
            super.onMeasure(
                MeasureSpec.makeMeasureSpec(width, MeasureSpec.EXACTLY),
                MeasureSpec.makeMeasureSpec(height, MeasureSpec.EXACTLY)
            )
        } else {
            super.onMeasure(widthMeasureSpec, heightMeasureSpec)
        }
    }
}

/**
 * Adds horizontal spacing ONLY between ribbon items (never trailing after the last card),
 * keeping centered horizontal ribbons pixel-aligned.
 */
class HorizontalGapDecoration(private val gapPx: Int) : RecyclerView.ItemDecoration() {
    override fun getItemOffsets(
        outRect: Rect,
        view: View,
        parent: RecyclerView,
        state: RecyclerView.State
    ) {
        val pos = parent.getChildAdapterPosition(view)
        val count = parent.adapter?.itemCount ?: 0
        outRect.left = 0
        outRect.right = if (pos >= 0 && pos < count - 1) gapPx else 0
    }
}

/**
 * Smart aspect-aware artwork binder for Horizon Noir 16:9 cards:
 * - True 16:9 banners (aspect 1.55..2.0): full-bleed CENTER_CROP clipped to card corners
 * - Odd-ratio wide banners (1.25..1.55 or > 2.0): FIT_CENTER with breathing padding (zero logo cutoff)
 * - Square icons (or mis-aspect square banners): centered squircle ImageView (rounded corners for
 *   full-bleed adaptive icons, unclipped FIT_CENTER for transparent logos)
 * - Fallback: crisp 2-letter monogram
 */
object HorizonArtBinder {

    data class Views(
        val bannerView: ImageView,
        val iconView: ImageView,
        val monogramView: TextView
    )

    fun createViews(
        ctx: Context,
        cardRadiusDp: Float,
        squareIconSizeDp: Float
    ): Views {
        val cardRadius = HorizonTheme.dpF(ctx, cardRadiusDp)
        val iconPx = HorizonTheme.dp(ctx, squareIconSizeDp)

        val bannerView = ImageView(ctx).apply {
            layoutParams = FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            scaleType = ImageView.ScaleType.CENTER_CROP
            clipToOutline = true
            outlineProvider = object : ViewOutlineProvider() {
                override fun getOutline(view: View, outline: Outline) {
                    outline.setRoundRect(0, 0, view.width, view.height, cardRadius)
                }
            }
            visibility = View.GONE
        }

        val iconView = ImageView(ctx).apply {
            layoutParams = FrameLayout.LayoutParams(iconPx, iconPx, Gravity.CENTER)
            scaleType = ImageView.ScaleType.FIT_CENTER
            visibility = View.GONE
        }

        val monogramView = TextView(ctx).apply {
            layoutParams = FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.CENTER
            )
            setTextColor(HorizonTheme.TEXT_PRIMARY)
            textSize = 18f
            visibility = View.GONE
        }

        return Views(bannerView, iconView, monogramView)
    }

    enum class BannerFitMode {
        FULL_BLEED_16_9,
        FIT_PADDED_WIDE,
        FALLBACK_TO_ICON
    }

    fun classifyBannerAspect(width: Int, height: Int): BannerFitMode {
        if (width <= 0 || height <= 0) return BannerFitMode.FALLBACK_TO_ICON
        val aspect = width.toFloat() / height.toFloat()
        return when {
            aspect in 1.55f..2.05f -> BannerFitMode.FULL_BLEED_16_9
            aspect >= 1.25f -> BannerFitMode.FIT_PADDED_WIDE
            else -> BannerFitMode.FALLBACK_TO_ICON
        }
    }

    fun bind(ctx: Context, views: Views, app: TvApp) {
        val banner = app.tvBanner
        val mode = if (banner != null) classifyBannerAspect(banner.width, banner.height) else BannerFitMode.FALLBACK_TO_ICON

        when {
            banner != null && mode == BannerFitMode.FULL_BLEED_16_9 -> {
                // Standard 16:9 TV banner — fills edge-to-edge cleanly
                views.bannerView.visibility = View.VISIBLE
                views.iconView.visibility = View.GONE
                views.monogramView.visibility = View.GONE
                views.bannerView.setPadding(0, 0, 0, 0)
                views.bannerView.scaleType = ImageView.ScaleType.CENTER_CROP
                views.bannerView.setImageBitmap(banner)
            }
            banner != null && mode == BannerFitMode.FIT_PADDED_WIDE -> {
                // Non-standard wide banner (e.g. 4:3 or ultra-wide) — preserve entire logo without slicing
                val pad = HorizonTheme.dp(ctx, 6f)
                views.bannerView.visibility = View.VISIBLE
                views.iconView.visibility = View.GONE
                views.monogramView.visibility = View.GONE
                views.bannerView.setPadding(pad, pad, pad, pad)
                views.bannerView.scaleType = ImageView.ScaleType.FIT_CENTER
                views.bannerView.setImageBitmap(banner)
            }
            app.squareIcon != null -> {
                bindSquareIcon(ctx, views, app.squareIcon, app.isFullBleedSquare)
            }
            banner != null -> {
                // App provided a square/portrait bitmap as its banner — treat it cleanly as a centered icon
                bindSquareIcon(ctx, views, banner, isFullBleed = false)
            }
            else -> {
                views.bannerView.visibility = View.GONE
                views.iconView.visibility = View.GONE
                views.monogramView.visibility = View.VISIBLE
                views.monogramView.text = app.label.take(2).uppercase()
            }
        }
    }

    private fun bindSquareIcon(ctx: Context, views: Views, bitmap: Bitmap, isFullBleed: Boolean) {
        views.bannerView.visibility = View.GONE
        views.monogramView.visibility = View.GONE
        views.iconView.visibility = View.VISIBLE
        if (isFullBleed) {
            val squircleRadius = HorizonTheme.dpF(ctx, 11f)
            views.iconView.scaleType = ImageView.ScaleType.CENTER_CROP
            views.iconView.clipToOutline = true
            views.iconView.outlineProvider = object : ViewOutlineProvider() {
                override fun getOutline(view: View, outline: Outline) {
                    outline.setRoundRect(0, 0, view.width, view.height, squircleRadius)
                }
            }
        } else {
            views.iconView.scaleType = ImageView.ScaleType.FIT_CENTER
            views.iconView.clipToOutline = false
            views.iconView.outlineProvider = ViewOutlineProvider.BACKGROUND
        }
        views.iconView.setImageBitmap(bitmap)
    }

    fun applyFilter(views: Views, filter: ColorFilter?) {
        views.bannerView.colorFilter = filter
        views.iconView.colorFilter = filter
    }

    fun applyAlpha(views: Views, alpha: Float) {
        views.bannerView.alpha = alpha
        views.iconView.alpha = alpha
        views.monogramView.alpha = alpha
    }

    fun animateAlpha(views: Views, alpha: Float, durationMs: Long) {
        views.bannerView.animate().alpha(alpha).setDuration(durationMs).start()
        views.iconView.animate().alpha(alpha).setDuration(durationMs).start()
        views.monogramView.animate().alpha(alpha).setDuration(durationMs).start()
    }

    fun cancelAnimations(views: Views) {
        views.bannerView.animate().cancel()
        views.iconView.animate().cancel()
        views.monogramView.animate().cancel()
    }
}

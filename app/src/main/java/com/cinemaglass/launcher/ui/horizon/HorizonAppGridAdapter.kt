package com.cinemaglass.launcher.ui.horizon

import android.animation.ValueAnimator
import android.graphics.Color
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Typeface
import android.text.TextUtils
import android.util.TypedValue
import android.view.Gravity
import android.view.KeyEvent
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.cinemaglass.launcher.model.TvApp

/**
 * 5-column (All Apps) & horizontal (Search) monochrome-to-color bloom adapter.
 * Uses AspectFrameLayout (exact 16:9) + HorizonArtBinder + 4dp unclipped halo bleed
 * so every banner and square icon scales identically with zero distortion across all TVs.
 */
class HorizonAppGridAdapter(
    private val isHorizontalRow: Boolean = false,
    private val onAppClick: (TvApp) -> Unit,
    private val onAppLongClick: (TvApp) -> Unit,
    private val onMoveUpFromFirstRow: (() -> Boolean)? = null
) : RecyclerView.Adapter<HorizonAppGridAdapter.Holder>() {

    private var apps: List<TvApp> = emptyList()
    private var pinnedSet: Set<String> = emptySet()
    private var monochromeIdle: Boolean = true

    init {
        setHasStableIds(true)
    }

    fun submit(
        newApps: List<TvApp>,
        pinnedPackages: Set<String>,
        monochromeIdleCards: Boolean
    ) {
        apps = newApps
        pinnedSet = pinnedPackages
        monochromeIdle = monochromeIdleCards
        notifyDataSetChanged()
    }

    override fun getItemCount(): Int = apps.size

    override fun getItemId(position: Int): Long = apps[position].packageName.hashCode().toLong()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        val ctx = parent.context
        val bleed = HorizonTheme.dp(ctx, HALO_BLEED_DP)

        val column = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            layoutParams = if (isHorizontalRow) {
                RecyclerView.LayoutParams(
                    HorizonTheme.dp(ctx, 144f) + bleed * 2,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                )
            } else {
                RecyclerView.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply {
                    val mx = HorizonTheme.dp(ctx, 5f)
                    val my = HorizonTheme.dp(ctx, 7f)
                    setMargins(mx, my, mx, my)
                }
            }
            clipChildren = false
            clipToPadding = false
        }

        // Outer focusable slot computes exact 16:9 inner cardBody height + 4dp bleed on all sides
        val cardSlot = AspectFrameLayout(ctx, 16f / 9f, bleed).apply {
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
            isFocusable = true
            isFocusableInTouchMode = false
            isClickable = true
            isLongClickable = true
            clipChildren = false
            clipToPadding = false
        }

        val cardBody = FrameLayout(ctx).apply {
            layoutParams = FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            ).apply {
                setMargins(bleed, bleed, bleed, bleed)
            }
            background = HorizonTheme.cardDrawable(
                ctx,
                HorizonTheme.CARD_IDLE_BG,
                HorizonTheme.CARD_IDLE_BORDER,
                1f,
                CARD_RADIUS_DP
            )
        }

        val artViews = HorizonArtBinder.createViews(
            ctx = ctx,
            cardRadiusDp = CARD_RADIUS_DP,
            squareIconSizeDp = 44f
        )
        cardBody.addView(artViews.bannerView)
        cardBody.addView(artViews.iconView)
        cardBody.addView(artViews.monogramView)

        val pinDot = View(ctx).apply {
            layoutParams = FrameLayout.LayoutParams(
                HorizonTheme.dp(ctx, 6f),
                HorizonTheme.dp(ctx, 6f),
                Gravity.TOP or Gravity.END
            ).apply {
                topMargin = HorizonTheme.dp(ctx, 7f)
                marginEnd = HorizonTheme.dp(ctx, 7f)
            }
            background = HorizonTheme.solidCircle(HorizonTheme.GOLD_ACCENT)
            visibility = View.GONE
        }
        cardBody.addView(pinDot)

        val focusHalo = View(ctx).apply {
            layoutParams = FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            background = HorizonFocusRimDrawable(ctx, CARD_RADIUS_DP, HALO_BLEED_DP)
            alpha = 0f
        }

        cardSlot.addView(cardBody)
        cardSlot.addView(focusHalo)

        val labelPadX = HorizonTheme.dp(ctx, 8f)
        val label = TextView(ctx).apply {
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = HorizonTheme.dp(ctx, 4f)
            }
            minHeight = HorizonTheme.dp(ctx, 19f)
            setPadding(labelPadX, 0, labelPadX, 0)
            gravity = Gravity.CENTER
            maxLines = 1
            ellipsize = TextUtils.TruncateAt.END
            setTextColor(HorizonTheme.TEXT_SECONDARY)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f)
            typeface = Typeface.create("sans-serif", Typeface.NORMAL)
        }

        column.addView(cardSlot)
        column.addView(label)

        return Holder(column, cardSlot, cardBody, artViews, focusHalo, pinDot, label)
    }

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val app = apps[position]
        val ctx = holder.cardSlot.context

        holder.cardSlot.contentDescription = app.label
        holder.label.text = app.label
        holder.pinDot.visibility = if (!isHorizontalRow && app.packageName in pinnedSet) View.VISIBLE else View.GONE

        HorizonArtBinder.bind(ctx, holder.artViews, app)

        holder.applyFocus(holder.cardSlot.hasFocus(), monochromeIdle, animate = false)
        holder.cardSlot.setOnFocusChangeListener { _, hasFocus ->
            holder.applyFocus(hasFocus, monochromeIdle, animate = true)
        }
        holder.cardSlot.setOnClickListener { onAppClick(app) }
        holder.cardSlot.setOnLongClickListener {
            onAppLongClick(app)
            true
        }
        holder.cardSlot.setOnKeyListener { _, keyCode, event ->
            if (event.action != KeyEvent.ACTION_DOWN) return@setOnKeyListener false
            when (keyCode) {
                KeyEvent.KEYCODE_MENU -> {
                    onAppLongClick(app)
                    true
                }
                KeyEvent.KEYCODE_DPAD_UP -> {
                    val pos = holder.bindingAdapterPosition
                    if ((isHorizontalRow || pos in 0..4) && onMoveUpFromFirstRow != null) {
                        onMoveUpFromFirstRow.invoke()
                    } else false
                }
                else -> false
            }
        }
    }

    override fun onViewRecycled(holder: Holder) {
        holder.cancelAllAnimations()
        super.onViewRecycled(holder)
    }

    class Holder(
        root: View,
        val cardSlot: FrameLayout,
        val cardBody: FrameLayout,
        val artViews: HorizonArtBinder.Views,
        val focusHalo: View,
        val pinDot: View,
        val label: TextView
    ) : RecyclerView.ViewHolder(root) {

        private val colorMatrix = ColorMatrix()
        private var bloomAnimator: ValueAnimator? = null
        private var currentSat: Float = 0.06f

        fun cancelAllAnimations() {
            bloomAnimator?.cancel()
            bloomAnimator = null
            cardSlot.animate().cancel()
            focusHalo.animate().cancel()
            HorizonArtBinder.cancelAnimations(artViews)
        }

        fun applyFocus(focused: Boolean, monochromeIdle: Boolean, animate: Boolean) {
            val ctx = cardSlot.context
            val targetScale = if (focused) 1.07f else 1f
            val targetSat = if (focused || !monochromeIdle) 1f else 0.06f
            val targetArtAlpha = if (focused) 1f else if (monochromeIdle) 0.58f else 0.85f

            cardBody.background = HorizonTheme.cardDrawable(
                ctx,
                if (focused) HorizonTheme.CARD_FOCUS_BG else HorizonTheme.CARD_IDLE_BG,
                if (focused) Color.TRANSPARENT else HorizonTheme.CARD_IDLE_BORDER,
                if (focused) 0f else 1f,
                CARD_RADIUS_DP
            )
            cardSlot.elevation = if (focused) HorizonTheme.dpF(ctx, 14f) else 0f
            label.setTextColor(if (focused) HorizonTheme.TEXT_PRIMARY else HorizonTheme.TEXT_SECONDARY)

            if (!animate) {
                cancelAllAnimations()
                cardSlot.scaleX = targetScale
                cardSlot.scaleY = targetScale
                focusHalo.alpha = if (focused) 1f else 0f
                HorizonArtBinder.applyAlpha(artViews, targetArtAlpha)
                setSaturation(targetSat)
                return
            }

            cardSlot.animate()
                .scaleX(targetScale)
                .scaleY(targetScale)
                .setDuration(HorizonTheme.FOCUS_DURATION_MS)
                .setInterpolator(HorizonTheme.LUXURY_EASE)
                .withLayer()
                .start()

            focusHalo.animate()
                .alpha(if (focused) 1f else 0f)
                .setDuration(HorizonTheme.FOCUS_DURATION_MS)
                .start()

            HorizonArtBinder.animateAlpha(artViews, targetArtAlpha, HorizonTheme.FOCUS_DURATION_MS)

            bloomAnimator?.cancel()
            if (currentSat != targetSat) {
                bloomAnimator = ValueAnimator.ofFloat(currentSat, targetSat).apply {
                    duration = HorizonTheme.FOCUS_DURATION_MS
                    interpolator = HorizonTheme.LUXURY_EASE
                    addUpdateListener { anim ->
                        setSaturation(anim.animatedValue as Float)
                    }
                    start()
                }
            }
        }

        private fun setSaturation(sat: Float) {
            currentSat = sat
            if (sat >= 0.99f) {
                HorizonArtBinder.applyFilter(artViews, null)
            } else {
                colorMatrix.setSaturation(sat)
                HorizonArtBinder.applyFilter(artViews, ColorMatrixColorFilter(colorMatrix))
            }
        }
    }

    companion object {
        const val CARD_RADIUS_DP = 12f
        const val HALO_BLEED_DP = 4f
    }
}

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
 * Horizon Noir pure-View monochrome-to-color bloom card ribbon.
 * - Exact 16:9 card body (128x72dp) wrapped in a 4dp halo bleed frame (136x80dp)
 *   so 6 cards fit cleanly centered on a 960x540dp Android TV with zero clipping.
 * - Smart aspect-aware HorizonArtBinder keeps banners full-bleed without slicing logos
 *   and frames square adaptive icons as sleek centered squircles.
 */
class HorizonRibbonAdapter(
    private val onAppClick: (TvApp) -> Unit,
    private val onAppLongClick: (TvApp) -> Unit,
    private val onAppFocused: (TvApp, View, Int) -> Unit,
    private val onMoveUp: () -> Boolean,
    private val onReorderStep: (TvApp, Int) -> Unit,
    private val onFinishReorder: () -> Unit
) : RecyclerView.Adapter<HorizonRibbonAdapter.CardHolder>() {

    private var apps: List<TvApp> = emptyList()
    private var monochromeIdle: Boolean = true
    private var reorderingPkg: String? = null

    init {
        setHasStableIds(true)
    }

    fun submit(
        newApps: List<TvApp>,
        monochromeIdleCards: Boolean,
        reorderingPackage: String?
    ) {
        apps = newApps
        monochromeIdle = monochromeIdleCards
        reorderingPkg = reorderingPackage
        notifyDataSetChanged()
    }

    fun positionOf(packageName: String): Int =
        apps.indexOfFirst { it.packageName == packageName }

    override fun getItemCount(): Int = apps.size

    override fun getItemId(position: Int): Long = apps[position].packageName.hashCode().toLong()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CardHolder {
        val ctx = parent.context
        val bleed = HorizonTheme.dp(ctx, HALO_BLEED_DP)
        val cardW = HorizonTheme.dp(ctx, CARD_W_DP)
        val cardH = HorizonTheme.dp(ctx, CARD_H_DP)
        val slotW = cardW + bleed * 2
        val slotH = cardH + bleed * 2

        val column = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            layoutParams = RecyclerView.LayoutParams(slotW, ViewGroup.LayoutParams.WRAP_CONTENT)
            clipChildren = false
            clipToPadding = false
            isFocusable = false
        }

        // Outer focusable container includes 4dp bleed on all sides for unclipped gold aura
        val cardSlot = FrameLayout(ctx).apply {
            layoutParams = LinearLayout.LayoutParams(slotW, slotH)
            isFocusable = true
            isFocusableInTouchMode = false
            isClickable = true
            isLongClickable = true
            clipChildren = false
            clipToPadding = false
        }

        val cardBody = FrameLayout(ctx).apply {
            layoutParams = FrameLayout.LayoutParams(cardW, cardH, Gravity.CENTER)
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

        // Quiet label visible ONLY on focus so idle ribbon remains serene
        val label = TextView(ctx).apply {
            layoutParams = LinearLayout.LayoutParams(
                cardW,
                HorizonTheme.dp(ctx, 20f)
            ).apply {
                topMargin = HorizonTheme.dp(ctx, 6f)
            }
            gravity = Gravity.CENTER
            maxLines = 1
            ellipsize = TextUtils.TruncateAt.END
            setTextColor(HorizonTheme.TEXT_PRIMARY)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
            typeface = Typeface.create("sans-serif", Typeface.NORMAL)
            alpha = 0f
        }

        column.addView(cardSlot)
        column.addView(label)

        return CardHolder(column, cardSlot, cardBody, artViews, focusHalo, label)
    }

    override fun onBindViewHolder(holder: CardHolder, position: Int) {
        val app = apps[position]
        val ctx = holder.cardSlot.context
        val isGrabbed = app.packageName == reorderingPkg

        holder.cardSlot.contentDescription = app.label
        holder.label.text = if (isGrabbed) "◀  ${app.label}  ▶" else app.label
        holder.label.setTextColor(if (isGrabbed) HorizonTheme.GOLD_ACCENT else HorizonTheme.TEXT_PRIMARY)

        HorizonArtBinder.bind(ctx, holder.artViews, app)

        holder.applyFocus(
            focused = holder.cardSlot.hasFocus(),
            grabbed = isGrabbed,
            monochromeIdle = monochromeIdle,
            animate = false
        )

        holder.cardSlot.setOnFocusChangeListener { v, hasFocus ->
            holder.applyFocus(
                focused = hasFocus,
                grabbed = app.packageName == reorderingPkg,
                monochromeIdle = monochromeIdle,
                animate = true
            )
            if (hasFocus) {
                val adapterPos = holder.bindingAdapterPosition.takeIf { it >= 0 } ?: position
                onAppFocused(app, v, adapterPos)
            }
        }

        holder.cardSlot.setOnClickListener {
            if (reorderingPkg != null) {
                onFinishReorder()
            } else {
                onAppClick(app)
            }
        }

        holder.cardSlot.setOnLongClickListener {
            if (reorderingPkg == null) {
                onAppLongClick(app)
            }
            true
        }

        holder.cardSlot.setOnKeyListener { _, keyCode, event ->
            if (event.action != KeyEvent.ACTION_DOWN) return@setOnKeyListener false
            if (reorderingPkg != null) {
                return@setOnKeyListener when (keyCode) {
                    KeyEvent.KEYCODE_DPAD_LEFT -> {
                        onReorderStep(app, -1)
                        true
                    }
                    KeyEvent.KEYCODE_DPAD_RIGHT -> {
                        onReorderStep(app, +1)
                        true
                    }
                    KeyEvent.KEYCODE_DPAD_UP,
                    KeyEvent.KEYCODE_DPAD_DOWN -> true
                    KeyEvent.KEYCODE_DPAD_CENTER,
                    KeyEvent.KEYCODE_ENTER,
                    KeyEvent.KEYCODE_BACK -> {
                        onFinishReorder()
                        true
                    }
                    else -> false
                }
            }
            when (keyCode) {
                KeyEvent.KEYCODE_MENU -> {
                    onAppLongClick(app)
                    true
                }
                KeyEvent.KEYCODE_DPAD_UP -> onMoveUp()
                else -> false
            }
        }
    }

    override fun onViewRecycled(holder: CardHolder) {
        holder.cancelAllAnimations()
        super.onViewRecycled(holder)
    }

    class CardHolder(
        root: View,
        val cardSlot: FrameLayout,
        val cardBody: FrameLayout,
        val artViews: HorizonArtBinder.Views,
        val focusHalo: View,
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
            label.animate().cancel()
            HorizonArtBinder.cancelAnimations(artViews)
        }

        fun applyFocus(
            focused: Boolean,
            grabbed: Boolean,
            monochromeIdle: Boolean,
            animate: Boolean
        ) {
            val ctx = cardSlot.context
            val active = focused || grabbed
            val targetScale = when {
                grabbed -> 1.11f
                focused -> 1.09f
                else -> 1f
            }
            val targetLiftY = when {
                grabbed -> -HorizonTheme.dpF(ctx, 7f)
                focused -> -HorizonTheme.dpF(ctx, 3.5f)
                else -> 0f
            }
            val targetSat = if (active || !monochromeIdle) 1f else 0.06f
            val targetArtAlpha = if (active) 1f else if (monochromeIdle) 0.58f else 0.85f
            val targetHaloAlpha = if (active) 1f else 0f
            val targetLabelAlpha = if (active) 1f else 0f

            cardBody.background = HorizonTheme.cardDrawable(
                ctx,
                if (active) HorizonTheme.CARD_FOCUS_BG else HorizonTheme.CARD_IDLE_BG,
                if (active) Color.TRANSPARENT else HorizonTheme.CARD_IDLE_BORDER,
                if (active) 0f else 1f,
                CARD_RADIUS_DP
            )
            cardSlot.elevation = if (active) HorizonTheme.dpF(ctx, 16f) else 0f

            if (!animate) {
                cancelAllAnimations()
                cardSlot.scaleX = targetScale
                cardSlot.scaleY = targetScale
                cardSlot.translationY = targetLiftY
                focusHalo.alpha = targetHaloAlpha
                label.alpha = targetLabelAlpha
                HorizonArtBinder.applyAlpha(artViews, targetArtAlpha)
                setSaturation(targetSat)
                return
            }

            cardSlot.animate()
                .scaleX(targetScale)
                .scaleY(targetScale)
                .translationY(targetLiftY)
                .setDuration(HorizonTheme.FOCUS_DURATION_MS)
                .setInterpolator(HorizonTheme.LUXURY_EASE)
                .withLayer()
                .start()

            focusHalo.animate()
                .alpha(targetHaloAlpha)
                .setDuration(HorizonTheme.FOCUS_DURATION_MS)
                .setInterpolator(HorizonTheme.LUXURY_EASE)
                .start()

            label.animate()
                .alpha(targetLabelAlpha)
                .setDuration(HorizonTheme.FOCUS_DURATION_MS)
                .setInterpolator(HorizonTheme.LUXURY_EASE)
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
        const val CARD_W_DP = 128f
        const val CARD_H_DP = 72f
        const val CARD_RADIUS_DP = 12f
        const val HALO_BLEED_DP = 4f
    }
}

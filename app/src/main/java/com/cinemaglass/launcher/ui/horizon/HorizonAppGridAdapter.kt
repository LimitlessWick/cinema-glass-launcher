package com.cinemaglass.launcher.ui.horizon

import android.graphics.Outline
import android.graphics.Typeface
import android.text.TextUtils
import android.util.TypedValue
import android.view.Gravity
import android.view.KeyEvent
import android.view.View
import android.view.ViewGroup
import android.view.ViewOutlineProvider
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.cinemaglass.launcher.model.TvApp

/**
 * Fast 5-column RecyclerView grid for the translucent All Apps overlay drawer.
 */
class HorizonAppGridAdapter(
    private val onAppClick: (TvApp) -> Unit,
    private val onAppLongClick: (TvApp) -> Unit
) : RecyclerView.Adapter<HorizonAppGridAdapter.Holder>() {

    private var apps: List<TvApp> = emptyList()
    private var pinnedSet: Set<String> = emptySet()

    init {
        setHasStableIds(true)
    }

    fun submit(newApps: List<TvApp>, pinnedPackages: Set<String>) {
        apps = newApps
        pinnedSet = pinnedPackages
        notifyDataSetChanged()
    }

    override fun getItemCount(): Int = apps.size

    override fun getItemId(position: Int): Long = apps[position].packageName.hashCode().toLong()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        val ctx = parent.context
        val radius = HorizonTheme.dpF(ctx, 12f)

        val column = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            layoutParams = RecyclerView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                val m = HorizonTheme.dp(ctx, 10f)
                setMargins(m, m, m, m)
            }
            clipChildren = false
            clipToPadding = false
        }

        val card = FrameLayout(ctx).apply {
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                HorizonTheme.dp(ctx, 92f)
            )
            isFocusable = true
            isFocusableInTouchMode = false
            isClickable = true
            isLongClickable = true
            background = HorizonTheme.cardDrawable(ctx, HorizonTheme.CARD_BG, HorizonTheme.CARD_BORDER, 1f, 12f)
        }

        val art = ImageView(ctx).apply {
            layoutParams = FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            scaleType = ImageView.ScaleType.FIT_CENTER
            clipToOutline = true
            outlineProvider = object : ViewOutlineProvider() {
                override fun getOutline(view: View, outline: Outline) {
                    outline.setRoundRect(0, 0, view.width, view.height, radius)
                }
            }
        }

        val monogram = TextView(ctx).apply {
            layoutParams = FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.CENTER
            )
            setTextColor(HorizonTheme.TEXT_PRIMARY)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 20f)
            typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
            visibility = View.GONE
        }

        val pinDot = View(ctx).apply {
            layoutParams = FrameLayout.LayoutParams(
                HorizonTheme.dp(ctx, 6f),
                HorizonTheme.dp(ctx, 6f),
                Gravity.TOP or Gravity.END
            ).apply {
                topMargin = HorizonTheme.dp(ctx, 8f)
                marginEnd = HorizonTheme.dp(ctx, 8f)
            }
            background = HorizonTheme.circleDrawable(HorizonTheme.GOLD_ACCENT)
            visibility = View.GONE
        }

        card.addView(art)
        card.addView(monogram)
        card.addView(pinDot)

        val label = TextView(ctx).apply {
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = HorizonTheme.dp(ctx, 8f)
            }
            gravity = Gravity.CENTER
            maxLines = 1
            ellipsize = TextUtils.TruncateAt.END
            setTextColor(HorizonTheme.TEXT_SECONDARY)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f)
            typeface = Typeface.create("sans-serif", Typeface.NORMAL)
        }

        column.addView(card)
        column.addView(label)

        return Holder(column, card, art, monogram, pinDot, label)
    }

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val app = apps[position]
        val ctx = holder.card.context

        holder.label.text = app.label
        holder.pinDot.visibility = if (app.packageName in pinnedSet) View.VISIBLE else View.GONE

        when {
            app.tvBanner != null -> {
                holder.art.visibility = View.VISIBLE
                holder.monogram.visibility = View.GONE
                holder.art.setPadding(0, 0, 0, 0)
                holder.art.scaleType = ImageView.ScaleType.CENTER_CROP
                holder.art.setImageBitmap(app.tvBanner)
            }
            app.squareIcon != null -> {
                holder.art.visibility = View.VISIBLE
                holder.monogram.visibility = View.GONE
                val pad = HorizonTheme.dp(ctx, 14f)
                holder.art.setPadding(pad, pad, pad, pad)
                holder.art.scaleType = ImageView.ScaleType.FIT_CENTER
                holder.art.setImageBitmap(app.squareIcon)
            }
            else -> {
                holder.art.visibility = View.GONE
                holder.monogram.visibility = View.VISIBLE
                holder.monogram.text = app.label.take(2).uppercase()
            }
        }

        val normalBg = HorizonTheme.cardDrawable(ctx, HorizonTheme.CARD_BG, HorizonTheme.CARD_BORDER, 1f, 12f)
        val focusedBg = HorizonTheme.cardDrawable(ctx, HorizonTheme.CARD_BG_FOCUSED, HorizonTheme.GOLD_RIM, 1.5f, 12f)

        val applyFocus: (Boolean) -> Unit = { focused ->
            holder.card.background = if (focused) focusedBg else normalBg
            holder.label.setTextColor(if (focused) HorizonTheme.TEXT_PRIMARY else HorizonTheme.TEXT_SECONDARY)
            holder.card.animate()
                .scaleX(if (focused) 1.07f else 1f)
                .scaleY(if (focused) 1.07f else 1f)
                .setDuration(HorizonTheme.FOCUS_DURATION_MS)
                .setInterpolator(HorizonTheme.FOCUS_INTERPOLATOR)
                .withLayer()
                .start()
        }

        applyFocus(holder.card.hasFocus())
        holder.card.setOnFocusChangeListener { _, hasFocus -> applyFocus(hasFocus) }
        holder.card.setOnClickListener { onAppClick(app) }
        holder.card.setOnLongClickListener {
            onAppLongClick(app)
            true
        }
        holder.card.setOnKeyListener { _, keyCode, event ->
            if (event.action == KeyEvent.ACTION_DOWN && keyCode == KeyEvent.KEYCODE_MENU) {
                onAppLongClick(app)
                true
            } else {
                false
            }
        }
    }

    class Holder(
        root: View,
        val card: FrameLayout,
        val art: ImageView,
        val monogram: TextView,
        val pinDot: View,
        val label: TextView
    ) : RecyclerView.ViewHolder(root)
}

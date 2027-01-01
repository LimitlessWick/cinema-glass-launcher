package com.cinemaglass.launcher.ui.horizon

import android.graphics.Color
import android.graphics.Outline
import android.graphics.Typeface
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
import com.cinemaglass.launcher.model.TvInputItem

sealed class RibbonItem {
    abstract val stableId: String

    data class AppCard(val app: TvApp) : RibbonItem() {
        override val stableId: String = "app:${app.packageName}"
    }

    data object Divider : RibbonItem() {
        override val stableId: String = "divider"
    }

    data class ActionPill(
        val id: String,
        val label: String,
        val action: PillAction
    ) : RibbonItem() {
        override val stableId: String = "pill:$id"
    }
}

enum class PillAction {
    ALL_APPS,
    PRIMARY_HDMI,
    INPUTS,
    LIVE_TV,
    SETTINGS
}

/**
 * Ultra-fast native RecyclerView adapter for the signature Cinema Horizon horizontal ribbon:
 * 6+ matte obsidian landscape cards -> warm champagne hairline divider -> compact pill chips.
 */
class HorizonRibbonAdapter(
    private val onAppClick: (TvApp) -> Unit,
    private val onAppLongClick: (TvApp) -> Unit,
    private val onAppFocused: (TvApp, Int) -> Unit,
    private val onPillClick: (PillAction) -> Unit,
    private val onMoveUp: () -> Boolean
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val items = mutableListOf<RibbonItem>()
    private var primaryHdmi: TvInputItem? = null

    init {
        setHasStableIds(true)
    }

    fun submit(
        apps: List<TvApp>,
        hdmiInputs: List<TvInputItem>,
        hasLiveTv: Boolean
    ) {
        items.clear()
        apps.forEach { items.add(RibbonItem.AppCard(it)) }
        items.add(RibbonItem.Divider)
        items.add(RibbonItem.ActionPill("all_apps", "All Apps", PillAction.ALL_APPS))

        primaryHdmi = hdmiInputs.firstOrNull { it.typeLabel == "HDMI" } ?: hdmiInputs.firstOrNull()
        val firstHdmi = primaryHdmi
        if (firstHdmi != null) {
            items.add(RibbonItem.ActionPill("hdmi_1", firstHdmi.label, PillAction.PRIMARY_HDMI))
        }
        if (hdmiInputs.size > 1) {
            items.add(RibbonItem.ActionPill("inputs", "Inputs", PillAction.INPUTS))
        }
        if (hasLiveTv) {
            items.add(RibbonItem.ActionPill("live", "Live TV", PillAction.LIVE_TV))
        }
        items.add(RibbonItem.ActionPill("settings", "Settings", PillAction.SETTINGS))
        notifyDataSetChanged()
    }

    fun itemPositionById(stableId: String): Int =
        items.indexOfFirst { it.stableId == stableId }

    fun getItemAt(position: Int): RibbonItem? = items.getOrNull(position)

    override fun getItemCount(): Int = items.size

    override fun getItemId(position: Int): Long = items[position].stableId.hashCode().toLong()

    override fun getItemViewType(position: Int): Int = when (items[position]) {
        is RibbonItem.AppCard -> TYPE_APP
        is RibbonItem.Divider -> TYPE_DIVIDER
        is RibbonItem.ActionPill -> TYPE_PILL
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val ctx = parent.context
        return when (viewType) {
            TYPE_APP -> {
                val cardW = HorizonTheme.dp(ctx, 152f)
                val cardH = HorizonTheme.dp(ctx, 86f)
                val radius = HorizonTheme.dpF(ctx, 14f)

                val root = FrameLayout(ctx).apply {
                    layoutParams = RecyclerView.LayoutParams(cardW, cardH).apply {
                        marginEnd = HorizonTheme.dp(ctx, 14f)
                    }
                    isFocusable = true
                    isFocusableInTouchMode = false
                    isClickable = true
                    isLongClickable = true
                    clipToPadding = false
                    clipChildren = false
                    background = HorizonTheme.cardDrawable(ctx)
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

                val sheen = View(ctx).apply {
                    layoutParams = FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                    background = HorizonTheme.focusSheenDrawable(ctx, 14f)
                    alpha = 0f
                }

                // Thin champagne-gold bottom dash indicator inside outer slot
                root.addView(art)
                root.addView(monogram)
                root.addView(sheen)

                AppCardHolder(root, art, monogram, sheen)
            }

            TYPE_DIVIDER -> {
                val container = FrameLayout(ctx).apply {
                    layoutParams = RecyclerView.LayoutParams(
                        HorizonTheme.dp(ctx, 1f),
                        HorizonTheme.dp(ctx, 40f)
                    ).apply {
                        marginStart = HorizonTheme.dp(ctx, 8f)
                        marginEnd = HorizonTheme.dp(ctx, 22f)
                    }
                    isFocusable = false
                    isClickable = false
                    setBackgroundColor(HorizonTheme.GOLD_DIVIDER)
                }
                object : RecyclerView.ViewHolder(container) {}
            }

            else -> {
                val pill = TextView(ctx).apply {
                    layoutParams = RecyclerView.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                        HorizonTheme.dp(ctx, 42f)
                    ).apply {
                        marginEnd = HorizonTheme.dp(ctx, 10f)
                    }
                    gravity = Gravity.CENTER
                    setPadding(
                        HorizonTheme.dp(ctx, 20f), 0,
                        HorizonTheme.dp(ctx, 20f), 0
                    )
                    setTextColor(HorizonTheme.TEXT_PRIMARY)
                    setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f)
                    typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
                    isFocusable = true
                    isFocusableInTouchMode = false
                    isClickable = true
                    background = HorizonTheme.pillDrawable(ctx)
                }
                PillHolder(pill)
            }
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (val item = items[position]) {
            is RibbonItem.AppCard -> bindApp(holder as AppCardHolder, item.app, position)
            is RibbonItem.ActionPill -> bindPill(holder as PillHolder, item)
            RibbonItem.Divider -> Unit
        }
    }

    private fun bindApp(holder: AppCardHolder, app: TvApp, position: Int) {
        val ctx = holder.root.context
        holder.root.contentDescription = app.label

        when {
            app.tvBanner != null -> {
                holder.art.visibility = View.VISIBLE
                holder.monogram.visibility = View.GONE
                val pad = HorizonTheme.dp(ctx, 0f)
                holder.art.setPadding(pad, pad, pad, pad)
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

        val normalBg = HorizonTheme.cardDrawable(ctx, HorizonTheme.CARD_BG, HorizonTheme.CARD_BORDER, 1f, 14f)
        val focusedBg = HorizonTheme.cardDrawable(ctx, HorizonTheme.CARD_BG_FOCUSED, HorizonTheme.GOLD_RIM, 1.6f, 14f)

        val applyFocusVisual: (Boolean) -> Unit = { focused ->
            holder.root.background = if (focused) focusedBg else normalBg
            holder.root.elevation = if (focused) HorizonTheme.dpF(ctx, 14f) else 0f
            holder.root.animate()
                .scaleX(if (focused) 1.08f else 1f)
                .scaleY(if (focused) 1.08f else 1f)
                .setDuration(HorizonTheme.FOCUS_DURATION_MS)
                .setInterpolator(HorizonTheme.FOCUS_INTERPOLATOR)
                .withLayer()
                .start()
            holder.sheen.animate()
                .alpha(if (focused) 1f else 0f)
                .setDuration(HorizonTheme.FOCUS_DURATION_MS)
                .start()
        }

        applyFocusVisual(holder.root.hasFocus())

        holder.root.setOnFocusChangeListener { _, hasFocus ->
            applyFocusVisual(hasFocus)
            if (hasFocus) {
                onAppFocused(app, holder.bindingAdapterPosition.takeIf { it >= 0 } ?: position)
            }
        }
        holder.root.setOnClickListener { onAppClick(app) }
        holder.root.setOnLongClickListener {
            onAppLongClick(app)
            true
        }
        holder.root.setOnKeyListener { _, keyCode, event ->
            if (event.action == KeyEvent.ACTION_DOWN) {
                when (keyCode) {
                    KeyEvent.KEYCODE_MENU -> {
                        onAppLongClick(app)
                        true
                    }
                    KeyEvent.KEYCODE_DPAD_UP -> onMoveUp()
                    else -> false
                }
            } else {
                false
            }
        }
    }

    private fun bindPill(holder: PillHolder, item: RibbonItem.ActionPill) {
        val ctx = holder.pill.context
        holder.pill.text = item.label

        val normalBg = HorizonTheme.pillDrawable(ctx, HorizonTheme.PILL_BG, HorizonTheme.PILL_BORDER, 1f)
        val focusedBg = HorizonTheme.pillDrawable(ctx, HorizonTheme.GOLD_ACCENT, Color.TRANSPARENT, 0f)

        val applyFocusVisual: (Boolean) -> Unit = { focused ->
            holder.pill.background = if (focused) focusedBg else normalBg
            holder.pill.setTextColor(if (focused) HorizonTheme.TEXT_ON_GOLD else HorizonTheme.TEXT_PRIMARY)
            holder.pill.animate()
                .scaleX(if (focused) 1.06f else 1f)
                .scaleY(if (focused) 1.06f else 1f)
                .setDuration(HorizonTheme.FOCUS_DURATION_MS)
                .setInterpolator(HorizonTheme.FOCUS_INTERPOLATOR)
                .withLayer()
                .start()
        }

        applyFocusVisual(holder.pill.hasFocus())

        holder.pill.setOnFocusChangeListener { _, hasFocus -> applyFocusVisual(hasFocus) }
        holder.pill.setOnClickListener { onPillClick(item.action) }
        holder.pill.setOnKeyListener { _, keyCode, event ->
            if (event.action == KeyEvent.ACTION_DOWN && keyCode == KeyEvent.KEYCODE_DPAD_UP) {
                onMoveUp()
            } else {
                false
            }
        }
    }

    private class AppCardHolder(
        val root: FrameLayout,
        val art: ImageView,
        val monogram: TextView,
        val sheen: View
    ) : RecyclerView.ViewHolder(root)

    private class PillHolder(val pill: TextView) : RecyclerView.ViewHolder(pill)

    companion object {
        private const val TYPE_APP = 0
        private const val TYPE_DIVIDER = 1
        private const val TYPE_PILL = 2
    }
}

package com.cinemaglass.launcher

import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.text.TextUtils
import android.util.TypedValue
import android.view.Gravity
import android.view.KeyEvent
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.activity.viewModels
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.cinemaglass.launcher.model.AppsFilter
import com.cinemaglass.launcher.model.LauncherPrefs
import com.cinemaglass.launcher.model.NetworkStatus
import com.cinemaglass.launcher.model.TvApp
import com.cinemaglass.launcher.model.TvInputItem
import com.cinemaglass.launcher.model.UpdateState
import com.cinemaglass.launcher.model.WeatherInfo
import com.cinemaglass.launcher.ui.LauncherUiState
import com.cinemaglass.launcher.ui.LauncherViewModel
import com.cinemaglass.launcher.ui.horizon.HorizonAppGridAdapter
import com.cinemaglass.launcher.ui.horizon.HorizonBackgroundView
import com.cinemaglass.launcher.ui.horizon.HorizonRibbonAdapter
import com.cinemaglass.launcher.ui.horizon.HorizonTheme
import com.cinemaglass.launcher.ui.horizon.HorizonUi
import com.cinemaglass.launcher.ui.horizon.PillAction
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Cinema Horizon (v4.0.0) — Pure Android Views TV Launcher.
 * Zero Compose runtime, zero focus-loss bugs, silky 60fps native RecyclerView & ViewPropertyAnimator.
 */
class MainActivity : ComponentActivity() {

    private val viewModel: LauncherViewModel by viewModels()

    private lateinit var rootFrame: FrameLayout
    private lateinit var dateTextView: TextView
    private lateinit var clockTextView: TextView
    private lateinit var weatherTextView: TextView
    private lateinit var updateTopPill: TextView
    private lateinit var ribbonRecycler: RecyclerView
    private lateinit var ribbonAdapter: HorizonRibbonAdapter

    // Overlays
    private lateinit var appsOverlay: FrameLayout
    private lateinit var appsGridRecycler: RecyclerView
    private lateinit var appsGridAdapter: HorizonAppGridAdapter
    private val filterPills = mutableMapOf<AppsFilter, TextView>()

    private lateinit var inputsOverlay: FrameLayout
    private lateinit var inputsListContainer: LinearLayout

    private lateinit var optionsOverlay: FrameLayout
    private lateinit var optionsTitleView: TextView
    private lateinit var optionsButtonsContainer: LinearLayout

    private lateinit var settingsOverlay: FrameLayout
    private lateinit var settingsSheet: ScrollView
    private lateinit var settingsVersionText: TextView
    private lateinit var settingsStatusDot: View
    private lateinit var settingsUpdateStatusText: TextView
    private lateinit var settingsUpdateNotesText: TextView
    private lateinit var settingsAllowInstallsBtn: TextView
    private lateinit var settingsUpdateBtn: TextView
    private lateinit var settingsHiddenContainer: LinearLayout
    private lateinit var update24hToggle: (Boolean) -> Unit
    private lateinit var updateWeatherToggle: (Boolean) -> Unit
    private lateinit var updateHomeOverrideToggle: (Boolean) -> Unit
    private lateinit var updateAutoCheckToggle: (Boolean) -> Unit

    private lateinit var toastView: TextView
    private var toastHideJob: Job? = null

    private var latestState: LauncherUiState = LauncherUiState()
    private var lastRibbonSignature: String = ""
    private var lastFocusedRibbonId: String? = null
    private var initialFocusDone = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableImmersiveFullscreen()
        setContentView(buildRootView())
        observeState()
    }

    override fun onResume() {
        super.onResume()
        enableImmersiveFullscreen()
        viewModel.onResume()
        if (!hasOpenOverlay()) {
            ribbonRecycler.post { restoreRibbonFocus() }
        }
    }

    private fun buildRootView(): View {
        rootFrame = FrameLayout(this).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            setBackgroundColor(HorizonTheme.BG_BASE)
            clipChildren = false
            clipToPadding = false
        }

        // 1. Warm charcoal-obsidian canvas with soft champagne-gold upper-right glow
        rootFrame.addView(
            HorizonBackgroundView(this).apply {
                layoutParams = FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
            }
        )

        // 2. Main foreground layout (editorial header top-left, vast open space, single ribbon lower-center)
        val mainColumn = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            setPadding(
                HorizonTheme.dp(this@MainActivity, 56f),
                HorizonTheme.dp(this@MainActivity, 44f),
                HorizonTheme.dp(this@MainActivity, 56f),
                HorizonTheme.dp(this@MainActivity, 52f)
            )
            clipChildren = false
            clipToPadding = false
        }

        // Header row: editorial Date | Time · Weather on left, optional quiet Update pill on right
        val headerRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }

        val leftMeta = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        }

        dateTextView = TextView(this).apply {
            setTextColor(HorizonTheme.TEXT_SECONDARY)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f)
            letterSpacing = 0.14f
            typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
        }

        val headerDivider = View(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                HorizonTheme.dp(this@MainActivity, 1f),
                HorizonTheme.dp(this@MainActivity, 13f)
            ).apply {
                marginStart = HorizonTheme.dp(this@MainActivity, 12f)
                marginEnd = HorizonTheme.dp(this@MainActivity, 12f)
            }
            setBackgroundColor(0x40FFFFFF)
        }

        clockTextView = TextView(this).apply {
            setTextColor(HorizonTheme.TEXT_PRIMARY)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f)
            fontFeatureSettings = "tnum"
            typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
        }

        weatherTextView = TextView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                marginStart = HorizonTheme.dp(this@MainActivity, 12f)
            }
            setTextColor(HorizonTheme.TEXT_SECONDARY)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f)
            fontFeatureSettings = "tnum"
            typeface = Typeface.create("sans-serif", Typeface.NORMAL)
            visibility = View.GONE
        }

        leftMeta.addView(dateTextView)
        leftMeta.addView(headerDivider)
        leftMeta.addView(clockTextView)
        leftMeta.addView(weatherTextView)

        updateTopPill = TextView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                HorizonTheme.dp(this@MainActivity, 32f)
            )
            gravity = Gravity.CENTER
            setPadding(
                HorizonTheme.dp(this@MainActivity, 14f), 0,
                HorizonTheme.dp(this@MainActivity, 14f), 0
            )
            text = "Update Available"
            setTextColor(HorizonTheme.GOLD_ACCENT)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
            typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
            background = HorizonTheme.pillDrawable(this@MainActivity, HorizonTheme.GOLD_PILL_FOCUS, HorizonTheme.GOLD_RIM, 1f)
            isFocusable = true
            isFocusableInTouchMode = false
            isClickable = true
            visibility = View.GONE
            setOnFocusChangeListener { _, hasFocus ->
                background = if (hasFocus) {
                    HorizonTheme.pillDrawable(this@MainActivity, HorizonTheme.GOLD_ACCENT, Color.TRANSPARENT, 0f)
                } else {
                    HorizonTheme.pillDrawable(this@MainActivity, HorizonTheme.GOLD_PILL_FOCUS, HorizonTheme.GOLD_RIM, 1f)
                }
                setTextColor(if (hasFocus) HorizonTheme.TEXT_ON_GOLD else HorizonTheme.GOLD_ACCENT)
            }
            setOnClickListener { openSettings() }
            setOnKeyListener { _, keyCode, event ->
                if (event.action == KeyEvent.ACTION_DOWN && keyCode == KeyEvent.KEYCODE_DPAD_DOWN) {
                    restoreRibbonFocus()
                    true
                } else false
            }
        }

        headerRow.addView(leftMeta)
        headerRow.addView(updateTopPill)
        mainColumn.addView(headerRow)

        // Vast calm breathing room
        mainColumn.addView(
            View(this).apply {
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f
                )
            }
        )

        // Signature Cinema Horizon horizontal ribbon
        ribbonAdapter = HorizonRibbonAdapter(
            onAppClick = { app -> viewModel.launchApp(app) },
            onAppLongClick = { app -> showAppOptions(app) },
            onAppFocused = { app, _ -> lastFocusedRibbonId = "app:${app.packageName}" },
            onPillClick = { action -> handleRibbonPill(action) },
            onMoveUp = {
                if (updateTopPill.visibility == View.VISIBLE) {
                    updateTopPill.requestFocus()
                    true
                } else {
                    false
                }
            }
        )

        ribbonRecycler = RecyclerView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                HorizonTheme.dp(this@MainActivity, 120f)
            )
            layoutManager = LinearLayoutManager(this@MainActivity, LinearLayoutManager.HORIZONTAL, false)
            adapter = ribbonAdapter
            itemAnimator = null
            overScrollMode = View.OVER_SCROLL_NEVER
            clipChildren = false
            clipToPadding = false
            setPadding(
                HorizonTheme.dp(this@MainActivity, 4f),
                HorizonTheme.dp(this@MainActivity, 16f),
                HorizonTheme.dp(this@MainActivity, 16f),
                HorizonTheme.dp(this@MainActivity, 16f)
            )
            descendantFocusability = ViewGroup.FOCUS_AFTER_DESCENDANTS
        }
        mainColumn.addView(ribbonRecycler)

        rootFrame.addView(mainColumn)

        // 3. Overlays
        buildAppsOverlay()
        buildInputsOverlay()
        buildOptionsOverlay()
        buildSettingsOverlay()

        // 4. Subtle quiet toast pill
        toastView = TextView(this).apply {
            layoutParams = FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL
            ).apply {
                bottomMargin = HorizonTheme.dp(this@MainActivity, 24f)
            }
            setPadding(
                HorizonTheme.dp(this@MainActivity, 18f),
                HorizonTheme.dp(this@MainActivity, 9f),
                HorizonTheme.dp(this@MainActivity, 18f),
                HorizonTheme.dp(this@MainActivity, 9f)
            )
            setTextColor(HorizonTheme.TEXT_PRIMARY)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f)
            typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
            background = HorizonTheme.pillDrawable(this@MainActivity, 0xE61D1E24.toInt(), HorizonTheme.GOLD_RIM, 1f)
            alpha = 0f
            visibility = View.GONE
        }
        rootFrame.addView(toastView)

        return rootFrame
    }

    private fun buildAppsOverlay() {
        appsOverlay = HorizonUi.makeOverlayScrim(this) { closeOverlays() }

        val panel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            ).apply {
                val m = HorizonTheme.dp(this@MainActivity, 32f)
                setMargins(m, m, m, m)
            }
            setPadding(
                HorizonTheme.dp(this@MainActivity, 32f),
                HorizonTheme.dp(this@MainActivity, 24f),
                HorizonTheme.dp(this@MainActivity, 32f),
                HorizonTheme.dp(this@MainActivity, 24f)
            )
            background = HorizonTheme.cardDrawable(this@MainActivity, HorizonTheme.SHEET_BG, HorizonTheme.CARD_BORDER, 1f, 22f)
            isClickable = true
        }

        val topRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = HorizonTheme.dp(this@MainActivity, 16f)
            }
        }

        val title = TextView(this).apply {
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            text = "All Apps"
            setTextColor(HorizonTheme.TEXT_PRIMARY)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 22f)
            typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
        }
        topRow.addView(title)

        val filterRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        AppsFilter.entries.forEach { filter ->
            val pill = TextView(this).apply {
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    HorizonTheme.dp(this@MainActivity, 34f)
                ).apply {
                    marginStart = HorizonTheme.dp(this@MainActivity, 8f)
                }
                gravity = Gravity.CENTER
                setPadding(
                    HorizonTheme.dp(this@MainActivity, 16f), 0,
                    HorizonTheme.dp(this@MainActivity, 16f), 0
                )
                text = filter.label
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f)
                typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
                isFocusable = true
                isFocusableInTouchMode = false
                isClickable = true
                setOnClickListener { viewModel.setAppsFilter(filter) }
                setOnFocusChangeListener { _, _ -> updateFilterPills(latestState.appsFilter) }
            }
            filterPills[filter] = pill
            filterRow.addView(pill)
        }
        topRow.addView(filterRow)
        panel.addView(topRow)

        appsGridAdapter = HorizonAppGridAdapter(
            onAppClick = { app ->
                closeOverlays()
                viewModel.launchApp(app)
            },
            onAppLongClick = { app -> showAppOptions(app) }
        )

        appsGridRecycler = RecyclerView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f
            )
            layoutManager = GridLayoutManager(this@MainActivity, 5)
            adapter = appsGridAdapter
            itemAnimator = null
            clipChildren = false
            clipToPadding = false
            overScrollMode = View.OVER_SCROLL_NEVER
        }
        panel.addView(appsGridRecycler)

        appsOverlay.addView(panel)
        rootFrame.addView(appsOverlay)
    }

    private fun buildInputsOverlay() {
        inputsOverlay = HorizonUi.makeOverlayScrim(this) { closeOverlays() }

        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = FrameLayout.LayoutParams(
                HorizonTheme.dp(this@MainActivity, 380f),
                ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.CENTER
            )
            setPadding(
                HorizonTheme.dp(this@MainActivity, 24f),
                HorizonTheme.dp(this@MainActivity, 22f),
                HorizonTheme.dp(this@MainActivity, 24f),
                HorizonTheme.dp(this@MainActivity, 16f)
            )
            background = HorizonTheme.cardDrawable(this@MainActivity, HorizonTheme.SHEET_BG, HorizonTheme.GOLD_RIM, 1f, 20f)
            isClickable = true
        }

        val title = TextView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = HorizonTheme.dp(this@MainActivity, 14f)
            }
            text = "Inputs"
            setTextColor(HorizonTheme.TEXT_PRIMARY)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 20f)
            typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
        }
        card.addView(title)

        inputsListContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        card.addView(inputsListContainer)

        inputsOverlay.addView(card)
        rootFrame.addView(inputsOverlay)
    }

    private fun buildOptionsOverlay() {
        optionsOverlay = HorizonUi.makeOverlayScrim(this) {
            optionsOverlay.visibility = View.GONE
            if (appsOverlay.visibility == View.VISIBLE) {
                appsGridRecycler.requestFocus()
            } else {
                restoreRibbonFocus()
            }
        }

        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = FrameLayout.LayoutParams(
                HorizonTheme.dp(this@MainActivity, 360f),
                ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.CENTER
            )
            setPadding(
                HorizonTheme.dp(this@MainActivity, 24f),
                HorizonTheme.dp(this@MainActivity, 22f),
                HorizonTheme.dp(this@MainActivity, 24f),
                HorizonTheme.dp(this@MainActivity, 16f)
            )
            background = HorizonTheme.cardDrawable(this@MainActivity, HorizonTheme.SHEET_BG, HorizonTheme.GOLD_RIM, 1f, 20f)
            isClickable = true
        }

        optionsTitleView = TextView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = HorizonTheme.dp(this@MainActivity, 14f)
            }
            setTextColor(HorizonTheme.TEXT_PRIMARY)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 19f)
            typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
            maxLines = 1
            ellipsize = TextUtils.TruncateAt.END
        }
        card.addView(optionsTitleView)

        optionsButtonsContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        card.addView(optionsButtonsContainer)

        optionsOverlay.addView(card)
        rootFrame.addView(optionsOverlay)
    }

    private fun buildSettingsOverlay() {
        settingsOverlay = HorizonUi.makeOverlayScrim(this) { closeOverlays() }

        settingsSheet = ScrollView(this).apply {
            layoutParams = FrameLayout.LayoutParams(
                HorizonTheme.dp(this@MainActivity, 380f),
                ViewGroup.LayoutParams.MATCH_PARENT,
                Gravity.END
            ).apply {
                val m = HorizonTheme.dp(this@MainActivity, 20f)
                setMargins(0, m, m, m)
            }
            isVerticalScrollBarEnabled = false
            background = HorizonTheme.cardDrawable(this@MainActivity, HorizonTheme.SHEET_BG, HorizonTheme.CARD_BORDER, 1f, 22f)
            isClickable = true
        }

        val col = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(
                HorizonTheme.dp(this@MainActivity, 22f),
                HorizonTheme.dp(this@MainActivity, 22f),
                HorizonTheme.dp(this@MainActivity, 22f),
                HorizonTheme.dp(this@MainActivity, 22f)
            )
        }

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = HorizonTheme.dp(this@MainActivity, 6f)
            }
        }

        val sheetTitle = TextView(this).apply {
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            text = "Cinema Horizon"
            setTextColor(HorizonTheme.TEXT_PRIMARY)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 20f)
            typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
        }

        settingsVersionText = TextView(this).apply {
            setTextColor(HorizonTheme.GOLD_ACCENT)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
            typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
        }

        header.addView(sheetTitle)
        header.addView(settingsVersionText)
        col.addView(header)

        // Software Update section — single persistent native button so focus is NEVER destroyed
        col.addView(HorizonUi.makeSectionLabel(this, "Software Update"))

        val statusRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = HorizonTheme.dp(this@MainActivity, 6f)
            }
        }
        settingsStatusDot = View(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                HorizonTheme.dp(this@MainActivity, 8f),
                HorizonTheme.dp(this@MainActivity, 8f)
            ).apply {
                marginEnd = HorizonTheme.dp(this@MainActivity, 8f)
            }
            background = HorizonTheme.circleDrawable(HorizonTheme.TEXT_MUTED)
        }
        settingsUpdateStatusText = TextView(this).apply {
            setTextColor(HorizonTheme.TEXT_PRIMARY)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f)
            typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
        }
        statusRow.addView(settingsStatusDot)
        statusRow.addView(settingsUpdateStatusText)
        col.addView(statusRow)

        settingsUpdateNotesText = TextView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = HorizonTheme.dp(this@MainActivity, 8f)
            }
            setTextColor(HorizonTheme.TEXT_SECONDARY)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f)
            visibility = View.GONE
        }
        col.addView(settingsUpdateNotesText)

        settingsAllowInstallsBtn = HorizonUi.makeActionButton(this, "Allow Unknown-App Installs") {
            viewModel.openInstallPermissionSettings()
        }.apply { visibility = View.GONE }
        col.addView(settingsAllowInstallsBtn)

        settingsUpdateBtn = HorizonUi.makeActionButton(this, "Check for Updates") {
            when (latestState.updateState) {
                is UpdateState.Available,
                is UpdateState.NeedsPermission -> viewModel.downloadAndInstallUpdate()
                is UpdateState.Checking,
                is UpdateState.Downloading -> Unit
                else -> viewModel.checkForUpdates(manual = true)
            }
        }
        col.addView(settingsUpdateBtn)

        val (autoCheckRow, autoCheckSetter) = HorizonUi.makeToggleRow(this, "Auto-Check Updates", true) {
            viewModel.setAutoCheckUpdates(it)
        }
        updateAutoCheckToggle = autoCheckSetter
        col.addView(autoCheckRow)

        // Display & Clock
        col.addView(HorizonUi.makeSectionLabel(this, "Display"))
        val (clockRow, clockSetter) = HorizonUi.makeToggleRow(this, "24-Hour Clock", false) {
            viewModel.setUse24HourClock(it)
        }
        update24hToggle = clockSetter
        col.addView(clockRow)

        val (weatherRow, weatherSetter) = HorizonUi.makeToggleRow(this, "Show Weather", true) {
            viewModel.setShowWeather(it)
        }
        updateWeatherToggle = weatherSetter
        col.addView(weatherRow)

        // TV System
        col.addView(HorizonUi.makeSectionLabel(this, "System"))
        col.addView(HorizonUi.makeActionButton(this, "Wi-Fi & Network") { viewModel.openWifiSettings() })
        col.addView(HorizonUi.makeActionButton(this, "Bluetooth & Remotes") { viewModel.openBluetoothSettings() })
        col.addView(HorizonUi.makeActionButton(this, "Picture & Display") { viewModel.openDisplaySettings() })
        col.addView(HorizonUi.makeActionButton(this, "All TV Settings") { viewModel.openTvSettings() })

        // Home Button Override
        col.addView(HorizonUi.makeSectionLabel(this, "Home Button"))
        val (overrideRow, overrideSetter) = HorizonUi.makeToggleRow(this, "Intercept Home Key", true) {
            viewModel.setHomeOverrideEnabled(it)
        }
        updateHomeOverrideToggle = overrideSetter
        col.addView(overrideRow)
        col.addView(HorizonUi.makeActionButton(this, "Accessibility Settings") { viewModel.openAccessibilitySettings() })
        col.addView(HorizonUi.makeActionButton(this, "Open Stock Google TV") { viewModel.openStockGoogleTv() })

        // Hidden Apps restore container
        settingsHiddenContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        col.addView(settingsHiddenContainer)

        settingsSheet.addView(col)
        settingsOverlay.addView(settingsSheet)
        rootFrame.addView(settingsOverlay)
    }

    private fun observeState() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.uiState.collect { state ->
                        latestState = state
                        renderState(state)
                    }
                }
                launch {
                    viewModel.dateText.collect { date ->
                        dateTextView.text = date
                    }
                }
                launch {
                    viewModel.clockText.collect { clock ->
                        clockTextView.text = clock
                    }
                }
                launch {
                    viewModel.weather.collect { info ->
                        renderWeather(info, latestState.prefs.showWeather)
                    }
                }
            }
        }
    }

    private fun renderState(state: LauncherUiState) {
        renderWeather(viewModel.weather.value, state.prefs.showWeather)
        renderUpdateUi(state.updateState, state.currentVersionName)

        // Rebuild ribbon only when items actually change (zero redundant adapter churn)
        val sig = buildString {
            state.pinnedApps.forEach { append(it.packageName).append(',') }
            append('|')
            state.hdmiInputs.forEach { append(it.id).append(':') }
            append('|')
            append(state.liveTvApps.isNotEmpty() || state.tunerInputs.isNotEmpty())
        }
        if (sig != lastRibbonSignature) {
            lastRibbonSignature = sig
            ribbonAdapter.submit(
                apps = state.pinnedApps,
                hdmiInputs = state.hdmiInputs,
                hasLiveTv = state.liveTvApps.isNotEmpty() || state.tunerInputs.isNotEmpty()
            )
            if (!initialFocusDone && state.pinnedApps.isNotEmpty()) {
                initialFocusDone = true
                ribbonRecycler.post { restoreRibbonFocus() }
            }
        }

        // Apps grid
        appsGridAdapter.submit(state.filteredDrawerApps, state.prefs.pinnedPackages.toSet())
        updateFilterPills(state.appsFilter)

        // Settings toggles
        updateAutoCheckToggle(state.prefs.autoCheckUpdates)
        update24hToggle(state.prefs.use24HourClock)
        updateWeatherToggle(state.prefs.showWeather)
        updateHomeOverrideToggle(state.prefs.homeOverrideEnabled)
        settingsVersionText.text = "v${state.currentVersionName}"

        // Hidden apps
        renderHiddenApps(state.hiddenApps)

        // Quiet toast
        val msg = state.toastMessage
        if (!msg.isNullOrBlank()) {
            showToast(msg)
        }
    }

    private fun renderWeather(info: WeatherInfo?, show: Boolean) {
        if (!show || info == null) {
            weatherTextView.visibility = View.GONE
            return
        }
        weatherTextView.visibility = View.VISIBLE
        weatherTextView.text = "${info.tempF}°"
    }

    private fun renderUpdateUi(updateState: UpdateState, versionName: String) {
        val isAvail = updateState is UpdateState.Available
        updateTopPill.visibility = if (isAvail) View.VISIBLE else View.GONE
        if (isAvail) {
            updateTopPill.text = "Update v${(updateState as UpdateState.Available).info.versionName}"
        }

        val (statusText, dotColor, notes) = when (updateState) {
            is UpdateState.Idle -> Triple("Current: v$versionName", HorizonTheme.TEXT_MUTED, "")
            is UpdateState.Checking -> Triple("Checking for updates…", HorizonTheme.GOLD_ACCENT, "")
            is UpdateState.UpToDate -> Triple("Up to date (v$versionName)", HorizonTheme.STATUS_GREEN, "")
            is UpdateState.Available -> Triple(
                "v${updateState.info.versionName} Available",
                HorizonTheme.GOLD_ACCENT,
                updateState.info.notes
            )
            is UpdateState.Downloading -> Triple(
                "Downloading… ${(updateState.progress * 100).toInt()}%",
                HorizonTheme.GOLD_ACCENT,
                ""
            )
            is UpdateState.NeedsPermission -> Triple("Allow unknown-app installs", HorizonTheme.GOLD_ACCENT, "")
            is UpdateState.Error -> Triple("Error: ${updateState.message}", HorizonTheme.STATUS_RED, "")
        }

        settingsStatusDot.background = HorizonTheme.circleDrawable(dotColor)
        settingsUpdateStatusText.text = statusText
        if (notes.isNotBlank()) {
            settingsUpdateNotesText.visibility = View.VISIBLE
            settingsUpdateNotesText.text = notes
        } else {
            settingsUpdateNotesText.visibility = View.GONE
        }

        settingsAllowInstallsBtn.visibility =
            if (updateState is UpdateState.NeedsPermission) View.VISIBLE else View.GONE

        val btnLabel = when (updateState) {
            is UpdateState.Available -> "Download & Install v${updateState.info.versionName}"
            is UpdateState.NeedsPermission -> "Retry Install"
            is UpdateState.Checking -> "Checking…"
            is UpdateState.Downloading -> "Downloading… ${(updateState.progress * 100).toInt()}%"
            else -> "Check for Updates"
        }
        val isPrimary = updateState is UpdateState.Available
        settingsUpdateBtn.text = btnLabel
        HorizonUi.styleActionButton(settingsUpdateBtn, isPrimary, settingsUpdateBtn.hasFocus())
    }

    private fun renderHiddenApps(hidden: List<TvApp>) {
        settingsHiddenContainer.removeAllViews()
        if (hidden.isEmpty()) return
        settingsHiddenContainer.addView(HorizonUi.makeSectionLabel(this, "Hidden Apps"))
        hidden.forEach { app ->
            settingsHiddenContainer.addView(
                HorizonUi.makeActionButton(this, "Restore ${app.label}") {
                    viewModel.toggleHidden(app.packageName, app.label)
                }
            )
        }
    }

    private fun updateFilterPills(active: AppsFilter) {
        filterPills.forEach { (filter, pill) ->
            val selected = filter == active
            val focused = pill.hasFocus()
            pill.background = when {
                focused -> HorizonTheme.pillDrawable(this, HorizonTheme.GOLD_ACCENT, Color.TRANSPARENT, 0f)
                selected -> HorizonTheme.pillDrawable(this, HorizonTheme.GOLD_PILL_FOCUS, HorizonTheme.GOLD_RIM, 1f)
                else -> HorizonTheme.pillDrawable(this, HorizonTheme.PILL_BG, HorizonTheme.PILL_BORDER, 1f)
            }
            pill.setTextColor(
                when {
                    focused -> HorizonTheme.TEXT_ON_GOLD
                    selected -> HorizonTheme.GOLD_ACCENT
                    else -> HorizonTheme.TEXT_SECONDARY
                }
            )
        }
    }

    private fun handleRibbonPill(action: PillAction) {
        when (action) {
            PillAction.ALL_APPS -> openAppsOverlay()
            PillAction.PRIMARY_HDMI -> {
                val input = latestState.hdmiInputs.firstOrNull { it.typeLabel == "HDMI" }
                    ?: latestState.hdmiInputs.firstOrNull()
                if (input != null) viewModel.launchInput(input)
            }
            PillAction.INPUTS -> openInputsOverlay()
            PillAction.LIVE_TV -> {
                val tuner = latestState.tunerInputs.firstOrNull()
                val liveApp = latestState.liveTvApps.firstOrNull()
                when {
                    tuner != null -> viewModel.launchInput(tuner)
                    liveApp != null -> viewModel.launchApp(liveApp)
                    else -> viewModel.openLiveTv()
                }
            }
            PillAction.SETTINGS -> openSettings()
        }
    }

    private fun openAppsOverlay() {
        closeOverlays(restoreFocus = false)
        appsOverlay.alpha = 0f
        appsOverlay.visibility = View.VISIBLE
        appsOverlay.animate().alpha(1f).setDuration(140L).start()
        appsGridRecycler.post {
            appsGridRecycler.findViewHolderForAdapterPosition(0)?.itemView?.requestFocus()
                ?: appsGridRecycler.requestFocus()
        }
    }

    private fun openInputsOverlay() {
        closeOverlays(restoreFocus = false)
        inputsListContainer.removeAllViews()
        val inputs = latestState.hdmiInputs
        if (inputs.isEmpty()) {
            inputsListContainer.addView(
                HorizonUi.makeActionButton(this, "No HDMI Inputs Detected") { closeOverlays() }
            )
        } else {
            inputs.forEachIndexed { idx, input ->
                val btn = HorizonUi.makeActionButton(
                    this,
                    "${input.label}  ·  ${input.typeLabel}",
                    primary = idx == 0
                ) {
                    closeOverlays()
                    viewModel.launchInput(input)
                }
                inputsListContainer.addView(btn)
            }
        }
        inputsOverlay.alpha = 0f
        inputsOverlay.visibility = View.VISIBLE
        inputsOverlay.animate().alpha(1f).setDuration(130L).start()
        inputsListContainer.post { inputsListContainer.getChildAt(0)?.requestFocus() }
    }

    private fun openSettings() {
        closeOverlays(restoreFocus = false)
        settingsOverlay.alpha = 0f
        settingsOverlay.visibility = View.VISIBLE
        settingsSheet.translationX = HorizonTheme.dpF(this, 60f)
        settingsOverlay.animate().alpha(1f).setDuration(140L).start()
        settingsSheet.animate().translationX(0f).setDuration(180L).setInterpolator(HorizonTheme.FOCUS_INTERPOLATOR).start()
        settingsSheet.post { settingsUpdateBtn.requestFocus() }
    }

    private fun showAppOptions(app: TvApp) {
        optionsOverlay.alpha = 0f
        optionsTitleView.text = app.label
        optionsButtonsContainer.removeAllViews()

        val pinned = latestState.prefs.pinnedPackages
        val isPinned = app.packageName in pinned

        optionsButtonsContainer.addView(
            HorizonUi.makeActionButton(this, "Open", primary = true) {
                closeOverlays()
                viewModel.launchApp(app)
            }
        )
        optionsButtonsContainer.addView(
            HorizonUi.makeActionButton(this, if (isPinned) "Remove from Horizon" else "Pin to Horizon") {
                viewModel.togglePinned(app.packageName, app.label)
                optionsOverlay.visibility = View.GONE
                restoreRibbonFocus()
            }
        )
        if (isPinned && pinned.size > 1) {
            optionsButtonsContainer.addView(
                HorizonUi.makeActionButton(this, "Move Left") {
                    viewModel.reorderPinned(app.packageName, -1)
                    optionsOverlay.visibility = View.GONE
                    restoreRibbonFocus()
                }
            )
            optionsButtonsContainer.addView(
                HorizonUi.makeActionButton(this, "Move Right") {
                    viewModel.reorderPinned(app.packageName, +1)
                    optionsOverlay.visibility = View.GONE
                    restoreRibbonFocus()
                }
            )
        }
        optionsButtonsContainer.addView(
            HorizonUi.makeActionButton(this, "Hide App") {
                viewModel.toggleHidden(app.packageName, app.label)
                optionsOverlay.visibility = View.GONE
                restoreRibbonFocus()
            }
        )
        optionsButtonsContainer.addView(
            HorizonUi.makeActionButton(this, "App Info") {
                optionsOverlay.visibility = View.GONE
                viewModel.openAppInfo(app)
            }
        )

        optionsOverlay.visibility = View.VISIBLE
        optionsOverlay.animate().alpha(1f).setDuration(120L).start()
        optionsButtonsContainer.post { optionsButtonsContainer.getChildAt(0)?.requestFocus() }
    }

    private fun hasOpenOverlay(): Boolean =
        appsOverlay.visibility == View.VISIBLE ||
            inputsOverlay.visibility == View.VISIBLE ||
            optionsOverlay.visibility == View.VISIBLE ||
            settingsOverlay.visibility == View.VISIBLE

    private fun closeOverlays(restoreFocus: Boolean = true) {
        appsOverlay.visibility = View.GONE
        inputsOverlay.visibility = View.GONE
        optionsOverlay.visibility = View.GONE
        settingsOverlay.visibility = View.GONE
        if (restoreFocus) {
            ribbonRecycler.post { restoreRibbonFocus() }
        }
    }

    private fun restoreRibbonFocus() {
        val targetId = lastFocusedRibbonId
        val pos = if (targetId != null) {
            ribbonAdapter.itemPositionById(targetId).takeIf { it >= 0 } ?: 0
        } else {
            0
        }
        val vh = ribbonRecycler.findViewHolderForAdapterPosition(pos)
        if (vh != null) {
            vh.itemView.requestFocus()
        } else if (ribbonAdapter.itemCount > 0) {
            ribbonRecycler.scrollToPosition(pos)
            ribbonRecycler.post {
                ribbonRecycler.findViewHolderForAdapterPosition(pos)?.itemView?.requestFocus()
            }
        }
    }

    private fun showToast(message: String) {
        toastHideJob?.cancel()
        toastView.text = message
        toastView.visibility = View.VISIBLE
        toastView.animate().alpha(1f).setDuration(120L).start()
        toastHideJob = lifecycleScope.launch {
            delay(2200L)
            toastView.animate().alpha(0f).setDuration(180L).withEndAction {
                toastView.visibility = View.GONE
            }.start()
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        when {
            optionsOverlay.visibility == View.VISIBLE -> {
                optionsOverlay.visibility = View.GONE
                if (appsOverlay.visibility == View.VISIBLE) {
                    appsGridRecycler.requestFocus()
                } else {
                    restoreRibbonFocus()
                }
            }
            hasOpenOverlay() -> closeOverlays(restoreFocus = true)
            else -> restoreRibbonFocus()
        }
    }

    private fun enableImmersiveFullscreen() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        controller.hide(WindowInsetsCompat.Type.systemBars())
        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
    }
}

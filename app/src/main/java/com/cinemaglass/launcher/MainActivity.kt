package com.cinemaglass.launcher

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.text.Editable
import android.text.TextUtils
import android.text.TextWatcher
import android.util.TypedValue
import android.view.Gravity
import android.view.KeyEvent
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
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
import com.cinemaglass.launcher.model.AudioState
import com.cinemaglass.launcher.model.NetworkStatus
import com.cinemaglass.launcher.model.TvApp
import com.cinemaglass.launcher.model.UpdateState
import com.cinemaglass.launcher.model.WeatherInfo
import com.cinemaglass.launcher.ui.LauncherUiState
import com.cinemaglass.launcher.ui.LauncherViewModel
import com.cinemaglass.launcher.ui.horizon.HorizonAppGridAdapter
import com.cinemaglass.launcher.ui.horizon.HorizonIconDrawable
import com.cinemaglass.launcher.ui.horizon.HorizonIconKind
import com.cinemaglass.launcher.ui.horizon.HorizonLivingCanvas
import com.cinemaglass.launcher.ui.horizon.HorizonNowPlayingPill
import com.cinemaglass.launcher.ui.horizon.HorizonRibbonAdapter
import com.cinemaglass.launcher.ui.horizon.HorizonScreensaverOverlay
import com.cinemaglass.launcher.ui.horizon.HorizonTheme
import com.cinemaglass.launcher.ui.horizon.HorizonUi
import com.cinemaglass.launcher.ui.horizon.HorizonVolumeHud
import com.cinemaglass.launcher.ui.horizon.HorizontalGapDecoration
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Horizon Noir (v4.1.0) — Brandless Pure Android Views TV Launcher.
 *
 * - Zero Compose runtime, zero branding anywhere on screen
 * - Deep obsidian charcoal canvas with a GPU-gliding warm bronze horizon glow
 * - Exact 16:9 monochrome-to-color bloom cards (6 centered on 960x540dp Google TV)
 *   with unclipped champagne-gold halo rim and smart aspect-aware icon/banner fitting
 * - Top-right utility orbs (Search, All Apps, Inputs, Settings)
 * - Floating Now Playing glass pill, slim vertical Volume HUD, Search overlay,
 *   5-column All Apps grid, Inputs picker, App Options + live Grab-to-Reorder,
 *   brandless Settings sheet, and OLED Ambient Screensaver.
 */
class MainActivity : ComponentActivity() {

    private val viewModel: LauncherViewModel by viewModels()

    private lateinit var rootFrame: FrameLayout
    private lateinit var livingCanvas: HorizonLivingCanvas

    // Top architectural header (brandless: large serene clock + date/weather left, 4 orbs right)
    private lateinit var heroClockView: TextView
    private lateinit var heroSubtitleView: TextView
    private lateinit var searchOrb: HorizonUi.OrbButton
    private lateinit var appsOrb: HorizonUi.OrbButton
    private lateinit var inputsOrb: HorizonUi.OrbButton
    private lateinit var settingsOrb: HorizonUi.OrbButton

    // Center & lower Home elements
    private lateinit var nowPlayingPill: HorizonNowPlayingPill
    private lateinit var reorderBanner: TextView
    private lateinit var ribbonRecycler: RecyclerView
    private lateinit var ribbonAdapter: HorizonRibbonAdapter
    private lateinit var volumeHud: HorizonVolumeHud

    // Overlays
    private lateinit var searchOverlay: FrameLayout
    private lateinit var searchEditText: EditText
    private lateinit var searchMicOrb: FrameLayout
    private lateinit var searchResultsRecycler: RecyclerView
    private lateinit var searchResultsAdapter: HorizonAppGridAdapter
    private lateinit var searchEmptyView: TextView

    private lateinit var appsOverlay: FrameLayout
    private lateinit var appsCountView: TextView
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
    private lateinit var settingsFillWallRow: LinearLayout
    private lateinit var settingsWifiRow: LinearLayout
    private lateinit var settingsIdleSaverRow: LinearLayout
    private lateinit var settingsSleepRow: LinearLayout
    private lateinit var settingsStatusDot: View
    private lateinit var settingsUpdateStatusText: TextView
    private lateinit var settingsUpdateNotesText: TextView
    private lateinit var settingsAllowInstallsBtn: LinearLayout
    private lateinit var settingsUpdateBtn: LinearLayout
    private lateinit var settingsHiddenContainer: LinearLayout
    private lateinit var updateMonoToggle: (Boolean) -> Unit
    private lateinit var updateGlowToggle: (Boolean) -> Unit
    private lateinit var updateOledToggle: (Boolean) -> Unit
    private lateinit var update24hToggle: (Boolean) -> Unit
    private lateinit var updateWeatherToggle: (Boolean) -> Unit
    private lateinit var updateSoundsToggle: (Boolean) -> Unit
    private lateinit var updateHomeOverrideToggle: (Boolean) -> Unit
    private lateinit var updateAutoCheckToggle: (Boolean) -> Unit
    private lateinit var updateSettingsVolume: (AudioState) -> Unit

    private lateinit var screensaverOverlay: HorizonScreensaverOverlay
    private lateinit var sleepCurtain: View
    private lateinit var toastView: TextView

    private var toastHideJob: Job? = null
    private var volumeHudHideJob: Job? = null

    private var latestState: LauncherUiState = LauncherUiState()
    private var latestShortDate: String = ""
    private var latestFullDate: String = ""
    private var latestClock: String = ""
    private var latestSaverClock: String = ""
    private var latestWeather: WeatherInfo? = null

    // Signatures prevent redundant notifyDataSetChanged() / removeAllViews() from dropping focus
    private var lastRibbonSignature: String = ""
    private var lastAppsGridSignature: String = ""
    private var lastHiddenSignature: String = ""
    private var lastDisplayedToast: String? = null
    private var wasReordering: Boolean = false
    private var lastFocusedPackage: String? = null
    private var initialFocusDone = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableImmersiveFullscreen()
        setContentView(buildRootView())
        registerBackHandler()
        observeState()
    }

    override fun onResume() {
        super.onResume()
        enableImmersiveFullscreen()
        viewModel.onResume()
        if (!hasOpenOverlay() && !latestState.ambientScreensaverActive && !latestState.sleepBlankActive) {
            ribbonRecycler.post { restoreRibbonFocus() }
        }
    }

    private fun registerBackHandler() {
        onBackPressedDispatcher.addCallback(
            this,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    when {
                        latestState.sleepBlankActive -> viewModel.wakeFromSleep()
                        latestState.ambientScreensaverActive -> viewModel.dismissAmbientScreensaver()
                        latestState.reorderingPackage != null -> viewModel.finishReordering()
                        optionsOverlay.visibility == View.VISIBLE -> dismissOptionsOnly()
                        hasOpenOverlay() -> closeOverlays(restoreFocus = true)
                        else -> restoreRibbonFocus()
                    }
                }
            }
        )
    }

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        val isDown = event.action == KeyEvent.ACTION_DOWN
        if (isDown) {
            viewModel.noteUserInteraction()

            if (latestState.sleepBlankActive) {
                viewModel.wakeFromSleep()
                return true
            }
            if (latestState.ambientScreensaverActive) {
                viewModel.dismissAmbientScreensaver()
                return true
            }

            if (latestState.prefs.uiSoundsEnabled) {
                when (event.keyCode) {
                    KeyEvent.KEYCODE_DPAD_UP,
                    KeyEvent.KEYCODE_DPAD_DOWN,
                    KeyEvent.KEYCODE_DPAD_LEFT,
                    KeyEvent.KEYCODE_DPAD_RIGHT -> viewModel.playUiSound(isSelect = false)
                    KeyEvent.KEYCODE_DPAD_CENTER,
                    KeyEvent.KEYCODE_ENTER,
                    KeyEvent.KEYCODE_NUMPAD_ENTER -> viewModel.playUiSound(isSelect = true)
                }
            }

            if (event.keyCode == KeyEvent.KEYCODE_SEARCH) {
                openSearchOverlay()
                return true
            }
        }
        // Leave hardware VOLUME_UP/DOWN/MUTE untouched so Hisense TV & HDMI-ARC/eARC soundbars work natively
        return super.dispatchKeyEvent(event)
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

        // 1. Living Obsidian + GPU-gliding Bronze Horizon Canvas
        livingCanvas = HorizonLivingCanvas(this).apply {
            layoutParams = FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        }
        rootFrame.addView(livingCanvas)

        // 2. Main Home Layer (Dusk Horizon 1A: brandless hero clock + 4 orbs + 2x5 App Wall)
        val homeColumn = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            setPadding(
                HorizonTheme.dp(this@MainActivity, 40f),
                HorizonTheme.dp(this@MainActivity, 28f),
                HorizonTheme.dp(this@MainActivity, 40f),
                HorizonTheme.dp(this@MainActivity, 18f)
            )
            clipChildren = false
            clipToPadding = false
        }

        // Top Architectural Header: large thin hero clock + date/weather left, 4 clean orbs right
        val topRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.TOP
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
            clipChildren = false
            clipToPadding = false
        }

        val leftHero = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
                marginStart = HorizonTheme.dp(this@MainActivity, 6f)
            }
        }

        heroClockView = TextView(this).apply {
            setTextColor(HorizonTheme.TEXT_PRIMARY)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 64f)
            letterSpacing = -0.02f
            fontFeatureSettings = "tnum"
            includeFontPadding = false
            typeface = Typeface.create("sans-serif-thin", Typeface.NORMAL)
        }

        heroSubtitleView = TextView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = HorizonTheme.dp(this@MainActivity, 4f)
            }
            setTextColor(HorizonTheme.TEXT_SECONDARY)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f)
            letterSpacing = 0.14f
            fontFeatureSettings = "tnum"
            typeface = Typeface.create("sans-serif", Typeface.NORMAL)
        }

        leftHero.addView(heroClockView)
        leftHero.addView(heroSubtitleView)

        val moveDownFromTop: () -> Boolean = {
            if (nowPlayingPill.visibility == View.VISIBLE) {
                nowPlayingPill.focusPrimaryControl()
            } else {
                restoreRibbonFocus()
                true
            }
        }

        val rightOrbs = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = HorizonTheme.dp(this@MainActivity, 8f)
            }
            clipChildren = false
            clipToPadding = false
        }

        searchOrb = HorizonUi.makeTopOrb(this, HorizonIconKind.SEARCH, "Search", moveDownFromTop) {
            openSearchOverlay()
        }
        appsOrb = HorizonUi.makeTopOrb(this, HorizonIconKind.APPS_GRID, "All Apps", moveDownFromTop) {
            openAppsOverlay()
        }
        inputsOrb = HorizonUi.makeTopOrb(this, HorizonIconKind.HDMI, "Inputs", moveDownFromTop) {
            openInputsOverlay()
        }
        settingsOrb = HorizonUi.makeTopOrb(this, HorizonIconKind.SETTINGS, "Settings", moveDownFromTop) {
            openSettings()
        }

        rightOrbs.addView(searchOrb.root)
        rightOrbs.addView(appsOrb.root)
        rightOrbs.addView(inputsOrb.root)
        rightOrbs.addView(settingsOrb.root)

        topRow.addView(leftHero)
        topRow.addView(rightOrbs)
        homeColumn.addView(topRow)

        // Scenic dusk mountain ridge horizon band (houses optional floating Now Playing pill & reorder banner)
        val midSpace = FrameLayout(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f
            )
            clipChildren = false
            clipToPadding = false
        }

        nowPlayingPill = HorizonNowPlayingPill(
            ctx = this,
            onPrev = { viewModel.mediaPrevious() },
            onPlayPause = { viewModel.mediaPlayPause() },
            onNext = { viewModel.mediaNext() },
            onMoveUp = { appsOrb.root.requestFocus() },
            onMoveDown = {
                restoreRibbonFocus()
                true
            }
        ).apply {
            (layoutParams as FrameLayout.LayoutParams).gravity = Gravity.CENTER
        }
        midSpace.addView(nowPlayingPill)

        reorderBanner = TextView(this).apply {
            layoutParams = FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL
            ).apply {
                bottomMargin = HorizonTheme.dp(this@MainActivity, 6f)
            }
            setPadding(
                HorizonTheme.dp(this@MainActivity, 16f),
                HorizonTheme.dp(this@MainActivity, 6f),
                HorizonTheme.dp(this@MainActivity, 16f),
                HorizonTheme.dp(this@MainActivity, 6f)
            )
            setTextColor(HorizonTheme.TEXT_ON_GOLD)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
            typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
            background = HorizonTheme.pillDrawable(this@MainActivity, HorizonTheme.GOLD_ACCENT, Color.TRANSPARENT, 0f)
            visibility = View.GONE
        }
        midSpace.addView(reorderBanner)
        homeColumn.addView(midSpace)

        // Commanding 2-row x 5-column Monochrome-to-Color Bloom Home App Wall
        ribbonAdapter = HorizonRibbonAdapter(
            onAppClick = { app -> viewModel.launchApp(app) },
            onAppLongClick = { app -> showAppOptions(app) },
            onAppFocused = { app, cardView, _ ->
                lastFocusedPackage = app.packageName
                viewModel.focusApp(app)
                glideHorizonGlowToView(cardView)
            },
            onMoveUpFromFirstRow = {
                if (nowPlayingPill.visibility == View.VISIBLE) {
                    nowPlayingPill.focusPrimaryControl()
                } else {
                    appsOrb.root.requestFocus()
                }
            },
            onReorderStep = { app, dir ->
                lastFocusedPackage = app.packageName
                viewModel.reorderPinned(app.packageName, dir)
            },
            onFinishReorder = {
                viewModel.finishReordering()
            }
        )

        ribbonRecycler = RecyclerView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                HorizonTheme.dp(this@MainActivity, 294f)
            )
            layoutManager = GridLayoutManager(this@MainActivity, HorizonRibbonAdapter.COLUMNS)
            adapter = ribbonAdapter
            itemAnimator = null
            overScrollMode = View.OVER_SCROLL_NEVER
            clipChildren = false
            clipToPadding = false
            setPadding(
                HorizonTheme.dp(this@MainActivity, 2f),
                HorizonTheme.dp(this@MainActivity, 8f),
                HorizonTheme.dp(this@MainActivity, 2f),
                HorizonTheme.dp(this@MainActivity, 4f)
            )
            descendantFocusability = ViewGroup.FOCUS_AFTER_DESCENDANTS
        }
        homeColumn.addView(ribbonRecycler)
        rootFrame.addView(homeColumn)

        // 3. Slim right-edge vertical Volume HUD
        volumeHud = HorizonVolumeHud(this)
        rootFrame.addView(volumeHud)

        // 4. Overlays (Search, All Apps, Inputs, App Options, Settings)
        buildSearchOverlay()
        buildAppsOverlay()
        buildInputsOverlay()
        buildOptionsOverlay()
        buildSettingsOverlay()

        // 5. Quiet toast pill
        toastView = TextView(this).apply {
            layoutParams = FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL
            ).apply {
                bottomMargin = HorizonTheme.dp(this@MainActivity, 18f)
            }
            setPadding(
                HorizonTheme.dp(this@MainActivity, 18f),
                HorizonTheme.dp(this@MainActivity, 8f),
                HorizonTheme.dp(this@MainActivity, 18f),
                HorizonTheme.dp(this@MainActivity, 8f)
            )
            setTextColor(HorizonTheme.TEXT_PRIMARY)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f)
            typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
            background = HorizonTheme.pillDrawable(this@MainActivity, 0xEC16181E.toInt(), HorizonTheme.GOLD_RIM_SUBTLE, 1f)
            alpha = 0f
            visibility = View.GONE
        }
        rootFrame.addView(toastView)

        // 6. OLED Ambient Screensaver Overlay
        screensaverOverlay = HorizonScreensaverOverlay(this) {
            viewModel.dismissAmbientScreensaver()
        }
        rootFrame.addView(screensaverOverlay)

        // 7. Sleep Timer Blackout Curtain
        sleepCurtain = View(this).apply {
            layoutParams = FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            setBackgroundColor(Color.BLACK)
            visibility = View.GONE
            isClickable = true
            setOnClickListener { viewModel.wakeFromSleep() }
        }
        rootFrame.addView(sleepCurtain)

        return rootFrame
    }

    private fun buildSearchOverlay() {
        searchOverlay = HorizonUi.makeOverlayScrim(this) { closeOverlays() }

        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            layoutParams = FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            setPadding(
                HorizonTheme.dp(this@MainActivity, 64f),
                HorizonTheme.dp(this@MainActivity, 92f),
                HorizonTheme.dp(this@MainActivity, 64f),
                HorizonTheme.dp(this@MainActivity, 40f)
            )
            clipChildren = false
            clipToPadding = false
        }

        val searchPill = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                HorizonTheme.dp(this@MainActivity, 520f),
                HorizonTheme.dp(this@MainActivity, 52f)
            )
            setPadding(
                HorizonTheme.dp(this@MainActivity, 20f), 0,
                HorizonTheme.dp(this@MainActivity, 10f), 0
            )
            background = HorizonTheme.pillDrawable(this@MainActivity, 0xF015171C.toInt(), HorizonTheme.GOLD_RIM, 1.2f)
            isClickable = true
        }

        searchPill.addView(
            ImageView(this).apply {
                val s = HorizonTheme.dp(this@MainActivity, 18f)
                layoutParams = LinearLayout.LayoutParams(s, s).apply {
                    marginEnd = HorizonTheme.dp(this@MainActivity, 12f)
                }
                setImageDrawable(HorizonIconDrawable(HorizonIconKind.SEARCH, HorizonTheme.TEXT_SECONDARY, 1.6f, this@MainActivity))
            }
        )

        searchEditText = EditText(this).apply {
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f)
            background = null
            hint = "Search apps…"
            setHintTextColor(HorizonTheme.TEXT_MUTED)
            setTextColor(HorizonTheme.TEXT_PRIMARY)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 15.5f)
            typeface = Typeface.create("sans-serif", Typeface.NORMAL)
            isSingleLine = true
            imeOptions = EditorInfo.IME_ACTION_SEARCH
            addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                    refreshSearchResults(s?.toString().orEmpty())
                }
                override fun afterTextChanged(s: Editable?) = Unit
            })
            setOnKeyListener { _, keyCode, event ->
                if (event.action == KeyEvent.ACTION_DOWN) {
                    when (keyCode) {
                        KeyEvent.KEYCODE_DPAD_DOWN -> {
                            hideSoftKeyboard()
                            focusFirstGridCard(searchResultsRecycler)
                        }
                        KeyEvent.KEYCODE_DPAD_RIGHT -> {
                            if (selectionEnd >= length()) {
                                searchMicOrb.requestFocus()
                            } else false
                        }
                        else -> false
                    }
                } else false
            }
        }

        val micIcon = HorizonIconDrawable(HorizonIconKind.MIC, HorizonTheme.GOLD_ACCENT, 1.65f, this)
        searchMicOrb = FrameLayout(this).apply {
            val s = HorizonTheme.dp(this@MainActivity, 36f)
            layoutParams = LinearLayout.LayoutParams(s, s)
            contentDescription = "Voice Search"
            isFocusable = true
            isFocusableInTouchMode = false
            isClickable = true
            background = HorizonTheme.circleDrawable(this@MainActivity, 0x16FFFFFF)
            addView(
                ImageView(this@MainActivity).apply {
                    val ic = HorizonTheme.dp(this@MainActivity, 17f)
                    layoutParams = FrameLayout.LayoutParams(ic, ic, Gravity.CENTER)
                    setImageDrawable(micIcon)
                }
            )
            setOnFocusChangeListener { _, hasFocus ->
                background = if (hasFocus) {
                    HorizonTheme.circleDrawable(this@MainActivity, HorizonTheme.GOLD_ACCENT)
                } else {
                    HorizonTheme.circleDrawable(this@MainActivity, 0x16FFFFFF)
                }
                micIcon.setTintColor(if (hasFocus) HorizonTheme.TEXT_ON_GOLD else HorizonTheme.GOLD_ACCENT)
            }
            setOnClickListener {
                closeOverlays()
                viewModel.launchVoiceSearch()
            }
            setOnKeyListener { _, keyCode, event ->
                if (event.action == KeyEvent.ACTION_DOWN) {
                    when (keyCode) {
                        KeyEvent.KEYCODE_DPAD_LEFT -> searchEditText.requestFocus()
                        KeyEvent.KEYCODE_DPAD_DOWN -> {
                            hideSoftKeyboard()
                            focusFirstGridCard(searchResultsRecycler)
                        }
                        else -> false
                    }
                } else false
            }
        }

        searchPill.addView(searchEditText)
        searchPill.addView(searchMicOrb)
        container.addView(searchPill)

        searchResultsAdapter = HorizonAppGridAdapter(
            isHorizontalRow = true,
            onAppClick = { app ->
                closeOverlays()
                viewModel.launchApp(app)
            },
            onAppLongClick = { app -> showAppOptions(app) },
            onMoveUpFromFirstRow = { searchEditText.requestFocus() }
        )

        searchResultsRecycler = RecyclerView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                HorizonTheme.dp(this@MainActivity, 152f)
            ).apply {
                topMargin = HorizonTheme.dp(this@MainActivity, 32f)
            }
            layoutManager = LinearLayoutManager(this@MainActivity, LinearLayoutManager.HORIZONTAL, false)
            adapter = searchResultsAdapter
            addItemDecoration(HorizontalGapDecoration(HorizonTheme.dp(this@MainActivity, 8f)))
            itemAnimator = null
            clipChildren = false
            clipToPadding = false
            setPadding(
                HorizonTheme.dp(this@MainActivity, 12f),
                HorizonTheme.dp(this@MainActivity, 12f),
                HorizonTheme.dp(this@MainActivity, 12f),
                HorizonTheme.dp(this@MainActivity, 12f)
            )
        }
        container.addView(searchResultsRecycler)

        searchEmptyView = TextView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = HorizonTheme.dp(this@MainActivity, 32f)
            }
            text = "No matching apps"
            setTextColor(HorizonTheme.TEXT_MUTED)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
            visibility = View.GONE
        }
        container.addView(searchEmptyView)

        searchOverlay.addView(container)
        rootFrame.addView(searchOverlay)
    }

    private fun buildAppsOverlay() {
        appsOverlay = HorizonUi.makeOverlayScrim(this) { closeOverlays() }

        val panel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            setPadding(
                HorizonTheme.dp(this@MainActivity, 48f),
                HorizonTheme.dp(this@MainActivity, 34f),
                HorizonTheme.dp(this@MainActivity, 48f),
                HorizonTheme.dp(this@MainActivity, 28f)
            )
            setBackgroundColor(0xF00B0C10.toInt())
            clipChildren = false
            clipToPadding = false
            isClickable = true
        }

        val topRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = HorizonTheme.dp(this@MainActivity, 20f)
            }
        }

        val titleGroup = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.BOTTOM
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        }

        titleGroup.addView(
            TextView(this).apply {
                text = "All Apps"
                setTextColor(HorizonTheme.TEXT_PRIMARY)
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 23f)
                typeface = Typeface.create("sans-serif-light", Typeface.NORMAL)
            }
        )

        appsCountView = TextView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                marginStart = HorizonTheme.dp(this@MainActivity, 12f)
                bottomMargin = HorizonTheme.dp(this@MainActivity, 3f)
            }
            setTextColor(HorizonTheme.TEXT_MUTED)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f)
            fontFeatureSettings = "tnum"
        }
        titleGroup.addView(appsCountView)
        topRow.addView(titleGroup)

        val filterShell = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(
                HorizonTheme.dp(this@MainActivity, 4f),
                HorizonTheme.dp(this@MainActivity, 4f),
                HorizonTheme.dp(this@MainActivity, 4f),
                HorizonTheme.dp(this@MainActivity, 4f)
            )
            background = HorizonTheme.pillDrawable(this@MainActivity, 0xFF15171C.toInt(), HorizonTheme.PILL_BORDER, 1f)
        }

        val labels = mapOf(
            AppsFilter.ALL to "All",
            AppsFilter.TV to "TV Apps",
            AppsFilter.SIDELOADED to "Other"
        )
        AppsFilter.entries.forEach { filter ->
            val pill = TextView(this).apply {
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    HorizonTheme.dp(this@MainActivity, 32f)
                )
                gravity = Gravity.CENTER
                setPadding(
                    HorizonTheme.dp(this@MainActivity, 16f), 0,
                    HorizonTheme.dp(this@MainActivity, 16f), 0
                )
                text = labels[filter] ?: filter.label
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f)
                typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
                isFocusable = true
                isFocusableInTouchMode = false
                isClickable = true
                setOnClickListener { viewModel.setAppsFilter(filter) }
                setOnFocusChangeListener { _, _ -> updateFilterPills(latestState.appsFilter) }
                setOnKeyListener { _, keyCode, event ->
                    if (event.action == KeyEvent.ACTION_DOWN && keyCode == KeyEvent.KEYCODE_DPAD_DOWN) {
                        focusFirstGridCard(appsGridRecycler)
                    } else false
                }
            }
            filterPills[filter] = pill
            filterShell.addView(pill)
        }
        topRow.addView(filterShell)
        panel.addView(topRow)

        appsGridAdapter = HorizonAppGridAdapter(
            isHorizontalRow = false,
            onAppClick = { app ->
                closeOverlays()
                viewModel.launchApp(app)
            },
            onAppLongClick = { app -> showAppOptions(app) },
            onMoveUpFromFirstRow = {
                filterPills[latestState.appsFilter]?.requestFocus() ?: false
            }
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
            setPadding(
                HorizonTheme.dp(this@MainActivity, 4f),
                HorizonTheme.dp(this@MainActivity, 6f),
                HorizonTheme.dp(this@MainActivity, 4f),
                HorizonTheme.dp(this@MainActivity, 12f)
            )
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
                HorizonTheme.dp(this@MainActivity, 396f),
                ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.CENTER
            )
            setPadding(
                HorizonTheme.dp(this@MainActivity, 24f),
                HorizonTheme.dp(this@MainActivity, 22f),
                HorizonTheme.dp(this@MainActivity, 24f),
                HorizonTheme.dp(this@MainActivity, 18f)
            )
            background = HorizonTheme.cardDrawable(this@MainActivity, HorizonTheme.MODAL_BG, HorizonTheme.GOLD_RIM, 1.15f, 18f)
            isClickable = true
        }

        val headerRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = HorizonTheme.dp(this@MainActivity, 14f)
            }
        }
        headerRow.addView(
            ImageView(this).apply {
                val s = HorizonTheme.dp(this@MainActivity, 20f)
                layoutParams = LinearLayout.LayoutParams(s, s).apply {
                    marginEnd = HorizonTheme.dp(this@MainActivity, 9f)
                }
                setImageDrawable(HorizonIconDrawable(HorizonIconKind.HDMI, HorizonTheme.GOLD_ACCENT, 1.6f, this@MainActivity))
            }
        )
        headerRow.addView(
            TextView(this).apply {
                text = "Inputs"
                setTextColor(HorizonTheme.TEXT_PRIMARY)
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 19f)
                typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
            }
        )
        card.addView(headerRow)

        card.addView(
            View(this).apply {
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    HorizonTheme.dp(this@MainActivity, 1f)
                ).apply {
                    bottomMargin = HorizonTheme.dp(this@MainActivity, 14f)
                }
                setBackgroundColor(0x1CFFFFFF)
            }
        )

        inputsListContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        card.addView(inputsListContainer)

        inputsOverlay.addView(card)
        rootFrame.addView(inputsOverlay)
    }

    private fun buildOptionsOverlay() {
        optionsOverlay = HorizonUi.makeOverlayScrim(this) { dismissOptionsOnly() }

        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = FrameLayout.LayoutParams(
                HorizonTheme.dp(this@MainActivity, 348f),
                ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.CENTER
            )
            setPadding(
                HorizonTheme.dp(this@MainActivity, 22f),
                HorizonTheme.dp(this@MainActivity, 22f),
                HorizonTheme.dp(this@MainActivity, 22f),
                HorizonTheme.dp(this@MainActivity, 16f)
            )
            background = HorizonTheme.cardDrawable(this@MainActivity, HorizonTheme.MODAL_BG, HorizonTheme.GOLD_RIM, 1.15f, 18f)
            isClickable = true
        }

        optionsTitleView = TextView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = HorizonTheme.dp(this@MainActivity, 16f)
            }
            gravity = Gravity.CENTER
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
                HorizonTheme.dp(this@MainActivity, 360f),
                ViewGroup.LayoutParams.MATCH_PARENT,
                Gravity.END
            )
            isVerticalScrollBarEnabled = false
            background = HorizonTheme.settingsSheetDrawable(this@MainActivity)
            isClickable = true
        }

        val col = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(
                HorizonTheme.dp(this@MainActivity, 24f),
                HorizonTheme.dp(this@MainActivity, 26f),
                HorizonTheme.dp(this@MainActivity, 24f),
                HorizonTheme.dp(this@MainActivity, 26f)
            )
        }

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.BOTTOM
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = HorizonTheme.dp(this@MainActivity, 12f)
            }
        }
        header.addView(
            TextView(this).apply {
                layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
                text = "Settings"
                setTextColor(HorizonTheme.TEXT_PRIMARY)
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 22f)
                typeface = Typeface.create("sans-serif-light", Typeface.NORMAL)
            }
        )
        settingsVersionText = TextView(this).apply {
            setTextColor(HorizonTheme.GOLD_ACCENT)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
            typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
        }
        header.addView(settingsVersionText)
        col.addView(header)

        col.addView(
            View(this).apply {
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    HorizonTheme.dp(this@MainActivity, 1f)
                ).apply {
                    bottomMargin = HorizonTheme.dp(this@MainActivity, 4f)
                }
                setBackgroundColor(0x18FFFFFF)
            }
        )

        col.addView(HorizonUi.makeSectionLabel(this, "Appearance"))
        val (monoRow, monoSet) = HorizonUi.makeToggleRow(this, "Monochrome Idle Cards", true) {
            viewModel.setMonochromeIdleCards(it)
        }
        updateMonoToggle = monoSet
        col.addView(monoRow)

        val (glowRow, glowSet) = HorizonUi.makeToggleRow(this, "Horizon Glow Follows Focus", true) {
            viewModel.setAmbientGlowFollowsFocus(it)
        }
        updateGlowToggle = glowSet
        col.addView(glowRow)

        val (oledRow, oledSet) = HorizonUi.makeToggleRow(this, "OLED Black Canvas", false) {
            viewModel.setOledBackdrop(it)
        }
        updateOledToggle = oledSet
        col.addView(oledRow)

        val (clockRow, clockSet) = HorizonUi.makeToggleRow(this, "24-Hour Clock", false) {
            viewModel.setUse24HourClock(it)
        }
        update24hToggle = clockSet
        col.addView(clockRow)

        val (weatherRow, weatherSet) = HorizonUi.makeToggleRow(this, "Show Weather", true) {
            viewModel.setShowWeather(it)
        }
        updateWeatherToggle = weatherSet
        col.addView(weatherRow)

        val (soundsRow, soundsSet) = HorizonUi.makeToggleRow(this, "Subtle Navigation Sounds", false) {
            viewModel.setUiSoundsEnabled(it)
        }
        updateSoundsToggle = soundsSet
        col.addView(soundsRow)

        settingsFillWallRow = HorizonUi.makeActionRow(
            this,
            title = "Auto-Fill 10 Home Apps",
            leadingIcon = HorizonIconKind.APPS_GRID,
            showChevron = true
        ) {
            viewModel.fillHomeWallToTen()
        }.apply { visibility = View.GONE }
        col.addView(settingsFillWallRow)

        col.addView(HorizonUi.makeSectionLabel(this, "Screensaver & Sleep"))
        col.addView(
            HorizonUi.makeActionRow(
                this,
                title = "Start Screensaver Now",
                leadingIcon = HorizonIconKind.SCREENSAVER,
                showChevron = true
            ) {
                closeOverlays(restoreFocus = false)
                viewModel.startAmbientScreensaver()
            }
        )
        settingsIdleSaverRow = HorizonUi.makeActionRow(
            this,
            title = "Idle Screensaver · Off",
            showChevron = true
        ) { viewModel.cycleIdleScreensaver() }
        col.addView(settingsIdleSaverRow)

        settingsSleepRow = HorizonUi.makeActionRow(
            this,
            title = "Sleep Timer · Off",
            showChevron = true
        ) { viewModel.cycleSleepTimer() }
        col.addView(settingsSleepRow)

        col.addView(HorizonUi.makeSectionLabel(this, "System"))
        val (volRow, volUpdater) = HorizonUi.makeVolumeRow(
            this,
            onAdjustVolume = { delta ->
                viewModel.adjustVolume(delta)
                showVolumeHud(viewModel.audioState.value)
            },
            onToggleMute = {
                viewModel.toggleMute()
                showVolumeHud(viewModel.audioState.value)
            }
        )
        updateSettingsVolume = volUpdater
        col.addView(volRow)

        settingsWifiRow = HorizonUi.makeActionRow(
            this,
            title = "Wi-Fi · Connected",
            leadingIcon = HorizonIconKind.WIFI,
            showChevron = true
        ) { viewModel.openWifiSettings() }
        col.addView(settingsWifiRow)

        col.addView(
            HorizonUi.makeActionRow(
                this,
                title = "Bluetooth",
                leadingIcon = HorizonIconKind.BLUETOOTH,
                showChevron = true
            ) { viewModel.openBluetoothSettings() }
        )
        col.addView(
            HorizonUi.makeActionRow(
                this,
                title = "Picture & Display",
                leadingIcon = HorizonIconKind.DISPLAY,
                showChevron = true
            ) { viewModel.openDisplaySettings() }
        )
        col.addView(
            HorizonUi.makeActionRow(
                this,
                title = "All TV Settings",
                leadingIcon = HorizonIconKind.SETTINGS,
                showChevron = true
            ) { viewModel.openTvSettings() }
        )

        col.addView(HorizonUi.makeSectionLabel(this, "Home Button"))
        val (homeRow, homeSet) = HorizonUi.makeToggleRow(this, "Intercept Home Key", true) {
            viewModel.setHomeOverrideEnabled(it)
        }
        updateHomeOverrideToggle = homeSet
        col.addView(homeRow)
        col.addView(
            HorizonUi.makeActionRow(this, "Accessibility Settings", showChevron = true) {
                viewModel.openAccessibilitySettings()
            }
        )
        col.addView(
            HorizonUi.makeActionRow(this, "Open Stock Google TV", showChevron = true) {
                closeOverlays()
                viewModel.openStockGoogleTv()
            }
        )

        col.addView(HorizonUi.makeSectionLabel(this, "Update"))

        val statusRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = HorizonTheme.dp(this@MainActivity, 8f)
            }
        }
        settingsStatusDot = View(this).apply {
            val s = HorizonTheme.dp(this@MainActivity, 8f)
            layoutParams = LinearLayout.LayoutParams(s, s).apply {
                marginEnd = HorizonTheme.dp(this@MainActivity, 8f)
            }
            background = HorizonTheme.solidCircle(HorizonTheme.TEXT_MUTED)
        }
        settingsUpdateStatusText = TextView(this).apply {
            setTextColor(HorizonTheme.TEXT_PRIMARY)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f)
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

        settingsAllowInstallsBtn = HorizonUi.makeActionRow(this, "Allow Unknown-App Installs") {
            viewModel.openInstallPermissionSettings()
        }.apply { visibility = View.GONE }
        col.addView(settingsAllowInstallsBtn)

        settingsUpdateBtn = HorizonUi.makeActionRow(this, "Check for Updates") {
            when (latestState.updateState) {
                is UpdateState.Available,
                is UpdateState.NeedsPermission -> viewModel.downloadAndInstallUpdate()
                is UpdateState.Checking,
                is UpdateState.Downloading -> Unit
                else -> viewModel.checkForUpdates(manual = true)
            }
        }
        col.addView(settingsUpdateBtn)

        val (autoCheckRow, autoCheckSet) = HorizonUi.makeToggleRow(this, "Auto-Check Updates", true) {
            viewModel.setAutoCheckUpdates(it)
        }
        updateAutoCheckToggle = autoCheckSet
        col.addView(autoCheckRow)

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
                    viewModel.shortDateText.collect { shortDate ->
                        latestShortDate = shortDate
                        renderHeaderClock()
                    }
                }
                launch {
                    viewModel.dateText.collect { fullDate ->
                        latestFullDate = fullDate
                        renderHeaderClock()
                        renderScreensaverText()
                    }
                }
                launch {
                    viewModel.clockText.collect { clock ->
                        latestClock = clock
                    }
                }
                launch {
                    viewModel.screensaverClockText.collect { saverClock ->
                        latestSaverClock = saverClock
                        renderHeaderClock()
                        renderScreensaverText()
                    }
                }
                launch {
                    viewModel.weather.collect { info ->
                        latestWeather = info
                        renderHeaderClock()
                        renderScreensaverText()
                    }
                }
                launch {
                    viewModel.isMediaPlaying.collect { playing ->
                        nowPlayingPill.setPlaying(playing)
                    }
                }
                launch {
                    viewModel.audioState.collect { audio ->
                        updateSettingsVolume(audio)
                    }
                }
            }
        }
    }

    private fun renderHeaderClock() {
        heroClockView.text = latestSaverClock.ifBlank { latestClock }
        val w = latestWeather
        heroSubtitleView.text = if (latestState.prefs.showWeather && w != null) {
            val cond = LauncherViewModel.weatherConditionLabel(w.condition).uppercase()
            if (latestFullDate.isNotBlank()) "$latestFullDate  ·  ${w.tempF}° $cond" else "${w.tempF}° $cond"
        } else {
            latestFullDate
        }
    }

    private fun renderScreensaverText() {
        screensaverOverlay.updateTimeAndWeather(
            clockText = latestSaverClock,
            dateText = latestFullDate,
            weather = latestWeather,
            showWeather = latestState.prefs.showWeather
        )
    }

    private fun renderState(state: LauncherUiState) {
        livingCanvas.configure(
            oledBlack = state.prefs.oledBackdrop,
            followFocus = state.prefs.ambientGlowFollowsFocus
        )
        renderHeaderClock()
        renderScreensaverText()
        renderUpdateUi(state.updateState, state.currentVersionName)

        // Close any open overlay cleanly if sleep blackout or ambient screensaver triggers
        if ((state.sleepBlankActive || state.ambientScreensaverActive) && hasOpenOverlay()) {
            closeOverlays(restoreFocus = false)
        }
        applySleepBrightness(state.sleepBlankActive)
        sleepCurtain.visibility = if (state.sleepBlankActive) View.VISIBLE else View.GONE
        screensaverOverlay.setActive(state.ambientScreensaverActive)

        // Grab-to-reorder floating banner (supports 2D Left/Right/Up/Down across rows 1 & 2)
        val reorderPkg = state.reorderingPackage
        val justFinishedReorder = wasReordering && reorderPkg == null
        wasReordering = reorderPkg != null

        if (reorderPkg != null) {
            val moving = state.pinnedApps.firstOrNull { it.packageName == reorderPkg }
            if (moving != null) {
                reorderBanner.text = "◀ ▲ ▼ ▶  Moving ${moving.label}  ·  OK to place"
                reorderBanner.visibility = View.VISIBLE
            }
        } else {
            reorderBanner.visibility = View.GONE
        }

        // Home App Wall updates ONLY when pinned apps / monochrome mode / reorder state changes
        val ribbonSig = buildString {
            state.pinnedApps.forEach { append(it.packageName).append(',') }
            append('|').append(state.prefs.monochromeIdleCards)
            append('|').append(reorderPkg ?: "")
        }
        if (ribbonSig != lastRibbonSignature) {
            lastRibbonSignature = ribbonSig
            ribbonAdapter.submit(
                newApps = state.pinnedApps,
                monochromeIdleCards = state.prefs.monochromeIdleCards,
                reorderingPackage = reorderPkg
            )
            val shouldRestore = !hasOpenOverlay() &&
                !state.ambientScreensaverActive &&
                !state.sleepBlankActive &&
                (reorderPkg != null || justFinishedReorder || !initialFocusDone || ribbonRecycler.hasFocus())
            if (shouldRestore && state.pinnedApps.isNotEmpty()) {
                initialFocusDone = true
                ribbonRecycler.post { restoreRibbonFocus(reorderPkg) }
            }
        }

        // Show one-click Auto-Fill in Settings if user has fewer than 10 pinned apps on the 2x5 wall
        settingsFillWallRow.visibility = if (state.pinnedApps.size < 10 && state.visibleApps.size > state.pinnedApps.size) {
            View.VISIBLE
        } else {
            View.GONE
        }

        // All Apps grid updates ONLY when filtered list, pinned set, filter, or monochrome mode changes
        appsCountView.text = "${state.filteredDrawerApps.size}"
        val gridSig = buildString {
            append(state.appsFilter.name).append('|')
            append(state.prefs.monochromeIdleCards).append('|')
            state.filteredDrawerApps.forEach { append(it.packageName).append(',') }
            append('|')
            state.prefs.pinnedPackages.forEach { append(it).append(',') }
        }
        if (gridSig != lastAppsGridSignature) {
            lastAppsGridSignature = gridSig
            appsGridAdapter.submit(
                newApps = state.filteredDrawerApps,
                pinnedPackages = state.prefs.pinnedPackages.toSet(),
                monochromeIdleCards = state.prefs.monochromeIdleCards
            )
            if (searchOverlay.visibility == View.VISIBLE) {
                refreshSearchResults(searchEditText.text?.toString().orEmpty())
            }
        }
        updateFilterPills(state.appsFilter)

        // Settings state sync
        settingsVersionText.text = "v${state.currentVersionName}"
        updateMonoToggle(state.prefs.monochromeIdleCards)
        updateGlowToggle(state.prefs.ambientGlowFollowsFocus)
        updateOledToggle(state.prefs.oledBackdrop)
        update24hToggle(state.prefs.use24HourClock)
        updateWeatherToggle(state.prefs.showWeather)
        updateSoundsToggle(state.prefs.uiSoundsEnabled)
        updateHomeOverrideToggle(state.prefs.homeOverrideEnabled)
        updateAutoCheckToggle(state.prefs.autoCheckUpdates)

        val netLabel = when (state.networkStatus) {
            NetworkStatus.WIFI -> "Wi-Fi · Connected"
            NetworkStatus.ETHERNET -> "Ethernet · Connected"
            NetworkStatus.OFFLINE -> "Network · Offline"
        }
        HorizonUi.updateActionRow(settingsWifiRow, netLabel, primary = false)

        val idleLabel = if (state.prefs.idleScreensaverMinutes > 0) {
            "Idle Screensaver · ${state.prefs.idleScreensaverMinutes}m"
        } else {
            "Idle Screensaver · Off"
        }
        HorizonUi.updateActionRow(settingsIdleSaverRow, idleLabel, primary = false)

        val sleepLabel = state.sleepTimerMinutesLeft?.let { "Sleep Timer · ${it}m left" } ?: "Sleep Timer · Off"
        HorizonUi.updateActionRow(settingsSleepRow, sleepLabel, primary = false)

        // Hidden apps section rebuilds ONLY when hidden packages actually change (prevents Settings focus drop!)
        val hiddenSig = state.hiddenApps.joinToString(",") { it.packageName }
        if (hiddenSig != lastHiddenSignature) {
            lastHiddenSignature = hiddenSig
            renderHiddenApps(state.hiddenApps)
        }

        // Trigger toast only once per new message
        val msg = state.toastMessage
        if (msg != lastDisplayedToast) {
            lastDisplayedToast = msg
            if (!msg.isNullOrBlank()) {
                showToast(msg)
            }
        }
    }

    private fun renderUpdateUi(updateState: UpdateState, versionName: String) {
        val isAvail = updateState is UpdateState.Available
        settingsOrb.badgeDot.visibility = if (isAvail) View.VISIBLE else View.GONE

        val (statusText, dotColor, notes) = when (updateState) {
            is UpdateState.Idle -> Triple("Current · v$versionName", HorizonTheme.TEXT_MUTED, "")
            is UpdateState.Checking -> Triple("Checking for updates…", HorizonTheme.GOLD_ACCENT, "")
            is UpdateState.UpToDate -> Triple("Up to date", HorizonTheme.STATUS_GREEN, "")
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

        settingsStatusDot.background = HorizonTheme.solidCircle(dotColor)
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
        HorizonUi.updateActionRow(settingsUpdateBtn, btnLabel, primary = isAvail)
    }

    private fun renderHiddenApps(hidden: List<TvApp>) {
        settingsHiddenContainer.removeAllViews()
        if (hidden.isEmpty()) return
        settingsHiddenContainer.addView(HorizonUi.makeSectionLabel(this, "Hidden Apps"))
        hidden.forEach { app ->
            settingsHiddenContainer.addView(
                HorizonUi.makeActionRow(this, "Restore ${app.label}") {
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
                selected -> HorizonTheme.pillDrawable(this, HorizonTheme.GOLD_PILL_BG, HorizonTheme.GOLD_RIM, 1f)
                else -> HorizonTheme.pillDrawable(this, Color.TRANSPARENT, Color.TRANSPARENT, 0f)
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

    private fun refreshSearchResults(rawQuery: String) {
        val q = rawQuery.trim().lowercase()
        val matches = if (q.isEmpty()) {
            latestState.pinnedApps.ifEmpty { latestState.visibleApps.take(6) }
        } else {
            latestState.visibleApps.filter {
                it.label.lowercase().contains(q) || it.packageName.lowercase().contains(q)
            }.take(12)
        }
        searchResultsAdapter.submit(
            newApps = matches,
            pinnedPackages = latestState.prefs.pinnedPackages.toSet(),
            monochromeIdleCards = latestState.prefs.monochromeIdleCards
        )
        searchEmptyView.visibility = if (matches.isEmpty()) View.VISIBLE else View.GONE
        searchResultsRecycler.visibility = if (matches.isEmpty()) View.GONE else View.VISIBLE
    }

    private fun focusFirstGridCard(recycler: RecyclerView): Boolean {
        val count = recycler.adapter?.itemCount ?: 0
        if (count <= 0) return false
        val vh = recycler.findViewHolderForAdapterPosition(0) as? HorizonAppGridAdapter.Holder
        return if (vh != null) {
            vh.cardSlot.requestFocus()
        } else {
            recycler.scrollToPosition(0)
            recycler.post {
                (recycler.findViewHolderForAdapterPosition(0) as? HorizonAppGridAdapter.Holder)
                    ?.cardSlot?.requestFocus()
            }
            true
        }
    }

    private fun openSearchOverlay() {
        closeOverlays(restoreFocus = false)
        searchEditText.setText("")
        refreshSearchResults("")
        searchOverlay.alpha = 0f
        searchOverlay.visibility = View.VISIBLE
        searchOverlay.animate().alpha(1f).setDuration(150L).setInterpolator(HorizonTheme.LUXURY_EASE).start()
        searchEditText.post { searchEditText.requestFocus() }
    }

    private fun openAppsOverlay() {
        closeOverlays(restoreFocus = false)
        appsOverlay.alpha = 0f
        appsOverlay.visibility = View.VISIBLE
        appsOverlay.animate().alpha(1f).setDuration(160L).setInterpolator(HorizonTheme.LUXURY_EASE).start()
        appsGridRecycler.post {
            if (!focusFirstGridCard(appsGridRecycler)) {
                filterPills[latestState.appsFilter]?.requestFocus()
            }
        }
    }

    private fun openInputsOverlay() {
        closeOverlays(restoreFocus = false)
        inputsListContainer.removeAllViews()
        val inputs = latestState.hdmiInputs
        if (inputs.isEmpty()) {
            inputsListContainer.addView(
                HorizonUi.makeActionRow(this, "Live TV", leadingIcon = HorizonIconKind.LIVE_TV, primary = true) {
                    closeOverlays()
                    viewModel.openLiveTv()
                }
            )
            inputsListContainer.addView(
                HorizonUi.makeActionRow(this, "System Input Settings", leadingIcon = HorizonIconKind.HDMI) {
                    closeOverlays()
                    viewModel.openTvSettings()
                }
            )
        } else {
            inputs.forEachIndexed { idx, input ->
                val icon = if (input.typeLabel == "TUNER") HorizonIconKind.LIVE_TV else HorizonIconKind.HDMI
                inputsListContainer.addView(
                    HorizonUi.makeActionRow(
                        this,
                        title = input.label,
                        subtitle = input.typeLabel,
                        leadingIcon = icon,
                        primary = idx == 0
                    ) {
                        closeOverlays()
                        viewModel.launchInput(input)
                    }
                )
            }
            if (inputs.none { it.typeLabel == "TUNER" }) {
                inputsListContainer.addView(
                    HorizonUi.makeActionRow(this, "Live TV", subtitle = "Channels", leadingIcon = HorizonIconKind.LIVE_TV) {
                        closeOverlays()
                        viewModel.openLiveTv()
                    }
                )
            }
        }
        inputsOverlay.alpha = 0f
        inputsOverlay.visibility = View.VISIBLE
        inputsOverlay.animate().alpha(1f).setDuration(145L).setInterpolator(HorizonTheme.LUXURY_EASE).start()
        inputsListContainer.post { inputsListContainer.getChildAt(0)?.requestFocus() }
    }

    private fun openSettings() {
        closeOverlays(restoreFocus = false)
        updateSettingsVolume(viewModel.audioState.value)
        settingsOverlay.alpha = 0f
        settingsOverlay.visibility = View.VISIBLE
        settingsSheet.translationX = HorizonTheme.dpF(this, 68f)
        settingsOverlay.animate().alpha(1f).setDuration(160L).start()
        settingsSheet.animate()
            .translationX(0f)
            .setDuration(210L)
            .setInterpolator(HorizonTheme.LUXURY_EASE)
            .start()
        settingsSheet.post {
            if (latestState.updateState is UpdateState.Available) {
                settingsUpdateBtn.requestFocus()
            } else {
                settingsWifiRow.requestFocus()
            }
        }
    }

    private fun showAppOptions(app: TvApp) {
        optionsOverlay.alpha = 0f
        optionsTitleView.text = app.label
        optionsButtonsContainer.removeAllViews()

        val pinned = latestState.prefs.pinnedPackages
        val isPinned = app.packageName in pinned

        optionsButtonsContainer.addView(
            HorizonUi.makeActionRow(this, "Open", leadingIcon = HorizonIconKind.PLAY, primary = true) {
                closeOverlays()
                viewModel.launchApp(app)
            }
        )
        if (isPinned && pinned.size > 1 && appsOverlay.visibility != View.VISIBLE && searchOverlay.visibility != View.VISIBLE) {
            optionsButtonsContainer.addView(
                HorizonUi.makeActionRow(this, "Move App", leadingIcon = HorizonIconKind.REORDER) {
                    optionsOverlay.visibility = View.GONE
                    viewModel.startReordering(app.packageName)
                }
            )
        }
        optionsButtonsContainer.addView(
            HorizonUi.makeActionRow(this, if (isPinned) "Remove from Home" else "Pin to Home") {
                viewModel.togglePinned(app.packageName, app.label)
                dismissOptionsOnly()
            }
        )
        optionsButtonsContainer.addView(
            HorizonUi.makeActionRow(this, "Hide App") {
                viewModel.toggleHidden(app.packageName, app.label)
                dismissOptionsOnly()
            }
        )
        optionsButtonsContainer.addView(
            HorizonUi.makeActionRow(this, "App Info") {
                dismissOptionsOnly()
                viewModel.openAppInfo(app)
            }
        )

        optionsOverlay.visibility = View.VISIBLE
        optionsOverlay.animate().alpha(1f).setDuration(135L).setInterpolator(HorizonTheme.LUXURY_EASE).start()
        optionsButtonsContainer.post { optionsButtonsContainer.getChildAt(0)?.requestFocus() }
    }

    private fun dismissOptionsOnly() {
        optionsOverlay.visibility = View.GONE
        when {
            appsOverlay.visibility == View.VISIBLE -> focusFirstGridCard(appsGridRecycler)
            searchOverlay.visibility == View.VISIBLE -> focusFirstGridCard(searchResultsRecycler)
            else -> restoreRibbonFocus()
        }
    }

    private fun hasOpenOverlay(): Boolean =
        searchOverlay.visibility == View.VISIBLE ||
            appsOverlay.visibility == View.VISIBLE ||
            inputsOverlay.visibility == View.VISIBLE ||
            optionsOverlay.visibility == View.VISIBLE ||
            settingsOverlay.visibility == View.VISIBLE

    private fun closeOverlays(restoreFocus: Boolean = true) {
        hideSoftKeyboard()
        searchOverlay.visibility = View.GONE
        appsOverlay.visibility = View.GONE
        inputsOverlay.visibility = View.GONE
        optionsOverlay.visibility = View.GONE
        settingsOverlay.visibility = View.GONE
        if (restoreFocus) {
            ribbonRecycler.post { restoreRibbonFocus() }
        }
    }

    private fun restoreRibbonFocus(explicitPkg: String? = null) {
        val targetPkg = explicitPkg ?: lastFocusedPackage
        val pos = if (targetPkg != null) {
            ribbonAdapter.positionOf(targetPkg).takeIf { it >= 0 } ?: 0
        } else {
            0
        }
        val vh = ribbonRecycler.findViewHolderForAdapterPosition(pos) as? HorizonRibbonAdapter.CardHolder
        if (vh != null) {
            vh.cardSlot.requestFocus()
        } else if (ribbonAdapter.itemCount > 0) {
            ribbonRecycler.scrollToPosition(pos)
            ribbonRecycler.post {
                (ribbonRecycler.findViewHolderForAdapterPosition(pos) as? HorizonRibbonAdapter.CardHolder)
                    ?.cardSlot?.requestFocus()
            }
        } else {
            appsOrb.root.requestFocus()
        }
    }

    private fun glideHorizonGlowToView(cardView: View) {
        val rootW = rootFrame.width
        if (rootW <= 0) return
        val loc = IntArray(2)
        cardView.getLocationInWindow(loc)
        val centerX = loc[0] + cardView.width / 2f
        livingCanvas.glideGlowToNormalizedX(centerX / rootW.toFloat())
    }

    private fun showVolumeHud(audio: AudioState) {
        volumeHudHideJob?.cancel()
        volumeHud.showAudio(audio)
        volumeHudHideJob = lifecycleScope.launch {
            delay(2200L)
            volumeHud.hideSmoothly()
        }
    }

    private fun showToast(message: String) {
        toastHideJob?.cancel()
        toastView.text = message
        toastView.visibility = View.VISIBLE
        toastView.animate().alpha(1f).setDuration(130L).start()
        toastHideJob = lifecycleScope.launch {
            delay(2200L)
            toastView.animate().alpha(0f).setDuration(180L).withEndAction {
                toastView.visibility = View.GONE
            }.start()
        }
    }

    private fun hideSoftKeyboard() {
        val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
        imm?.hideSoftInputFromWindow(searchEditText.windowToken, 0)
    }

    private fun applySleepBrightness(sleeping: Boolean) {
        val attrs = window.attributes
        val target = if (sleeping) 0.01f else WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE
        if (attrs.screenBrightness != target) {
            attrs.screenBrightness = target
            window.attributes = attrs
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

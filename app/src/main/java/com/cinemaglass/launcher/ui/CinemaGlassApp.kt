package com.cinemaglass.launcher.ui

import android.view.KeyEvent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.cinemaglass.launcher.model.LauncherTab
import com.cinemaglass.launcher.model.TvApp
import com.cinemaglass.launcher.model.UpdateState
import com.cinemaglass.launcher.model.WatchNextItem
import com.cinemaglass.launcher.ui.components.AmbientModeOverlay
import com.cinemaglass.launcher.ui.components.AppDock
import com.cinemaglass.launcher.ui.components.AppOptionsCard
import com.cinemaglass.launcher.ui.components.AppsDrawerView
import com.cinemaglass.launcher.ui.components.AtmosphericBackdrop
import com.cinemaglass.launcher.ui.components.HeroSpotlight
import com.cinemaglass.launcher.ui.components.InputsView
import com.cinemaglass.launcher.ui.components.LaunchCurtainOverlay
import com.cinemaglass.launcher.ui.components.LibraryView
import com.cinemaglass.launcher.ui.components.LiveTvView
import com.cinemaglass.launcher.ui.components.QuickSettingsDrawerPanel
import com.cinemaglass.launcher.ui.components.SearchOverlayCard
import com.cinemaglass.launcher.ui.components.TopNavBar
import com.cinemaglass.launcher.ui.components.WatchNextDetailsCard
import com.cinemaglass.launcher.ui.theme.ChalkFonts
import com.cinemaglass.launcher.ui.theme.ChalkTvTheme
import com.cinemaglass.launcher.ui.theme.LocalChalkPalette
import com.cinemaglass.launcher.ui.theme.dashedChalkBorder

@Composable
fun CinemaGlassApp(viewModel: LauncherViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val dockFocusRequester = remember { FocusRequester() }

    // Retain last targets so exit scale+fade animations render cleanly
    var lastOptionsApp by remember { mutableStateOf<TvApp?>(null) }
    var lastDetailsItem by remember { mutableStateOf<WatchNextItem?>(null) }
    var lastLaunchLabel by remember { mutableStateOf<String?>(null) }
    var lastToast by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(state.appOptionsTarget) {
        if (state.appOptionsTarget != null) lastOptionsApp = state.appOptionsTarget
    }
    LaunchedEffect(state.detailsTarget) {
        if (state.detailsTarget != null) lastDetailsItem = state.detailsTarget
    }
    LaunchedEffect(state.launchingLabel) {
        if (state.launchingLabel != null) lastLaunchLabel = state.launchingLabel
    }
    LaunchedEffect(state.toastMessage) {
        if (state.toastMessage != null) lastToast = state.toastMessage
    }

    LaunchedEffect(
        state.activeTab,
        state.pinnedApps.isNotEmpty(),
        state.searchOpen,
        state.settingsOpen,
        state.appOptionsTarget,
        state.detailsTarget
    ) {
        if (state.activeTab == LauncherTab.HOME &&
            !state.searchOpen &&
            !state.settingsOpen &&
            state.appOptionsTarget == null &&
            state.detailsTarget == null &&
            state.launchingLabel == null
        ) {
            runCatching { dockFocusRequester.requestFocus() }
        }
    }

    ChalkTvTheme(
        themeId = state.prefs.chalkThemeId,
        oledBlack = state.prefs.oledBlack
    ) {
        val palette = LocalChalkPalette.current
        val activeSpotlightApp = state.spotlightApp

        Box(
            modifier = Modifier
                .fillMaxSize()
                .onPreviewKeyEvent { keyEvent ->
                    if (keyEvent.type == KeyEventType.KeyDown) {
                        viewModel.recordUserInteraction()
                        if (state.ambientActive) {
                            return@onPreviewKeyEvent true
                        }
                        when (keyEvent.nativeKeyEvent.keyCode) {
                            KeyEvent.KEYCODE_BACK -> viewModel.dismissOverlays()
                            KeyEvent.KEYCODE_MENU -> {
                                val focused = state.focusedApp
                                if (state.settingsOpen) {
                                    viewModel.toggleSettings(false)
                                } else if (focused != null && !state.searchOpen && state.appOptionsTarget == null) {
                                    viewModel.openAppOptions(focused)
                                } else {
                                    viewModel.toggleSettings(true)
                                }
                                true
                            }
                            KeyEvent.KEYCODE_SEARCH -> {
                                viewModel.toggleSearch(true)
                                true
                            }
                            else -> false
                        }
                    } else {
                        false
                    }
                }
        ) {
            // Full-bleed crossfading backdrop melting seamlessly into active chalkboard theme
            AtmosphericBackdrop(
                fallbackTheme = state.activeTheme,
                adaptiveTintColor = activeSpotlightApp?.accentColor,
                enableAdaptiveTint = state.prefs.adaptiveAppTint,
                dimMore = state.activeTab != LauncherTab.HOME
            )

            // Main 10-foot safe-area layout
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 48.dp, vertical = 26.dp)
            ) {
                TopNavBar(
                    activeTab = state.activeTab,
                    networkStatus = state.networkStatus,
                    clockText = state.clockText,
                    showBrandWordmark = state.prefs.showBrandWordmark,
                    updateAvailable = state.updateState is UpdateState.Available,
                    onSelectTab = viewModel::selectTab,
                    onOpenSearch = { viewModel.toggleSearch(true) },
                    onOpenWifi = viewModel::openWifiSettings,
                    onOpenSettings = { viewModel.toggleSettings(true) }
                )

                // Directional slide + crossfade between all 5 tabs
                AnimatedContent(
                    targetState = state.activeTab,
                    transitionSpec = {
                        val movingRight = targetState.ordinal > initialState.ordinal
                        val enterOffset = if (movingRight) 1 else -1
                        (slideInHorizontally(tween(300, easing = FastOutSlowInEasing)) { w -> enterOffset * (w / 14) } +
                            fadeIn(tween(260, easing = FastOutSlowInEasing))) togetherWith
                            (slideOutHorizontally(tween(210, easing = FastOutSlowInEasing)) { w -> -enterOffset * (w / 18) } +
                                fadeOut(tween(180, easing = FastOutSlowInEasing)))
                    },
                    modifier = Modifier.weight(1f),
                    label = "tabContentTransition"
                ) { tab ->
                    when (tab) {
                        LauncherTab.HOME -> {
                            // Clean Cinematic Chalk Home: Spotlight + Floating Dock ONLY (no Continue Watching, no ledge, no mascot)
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(top = 12.dp, bottom = 8.dp),
                                    contentAlignment = Alignment.CenterStart
                                ) {
                                    val isPinned = activeSpotlightApp != null &&
                                        activeSpotlightApp.packageName in state.prefs.pinnedPackages
                                    HeroSpotlight(
                                        focusedApp = activeSpotlightApp,
                                        isPinned = isPinned,
                                        theme = state.activeTheme,
                                        onLaunchApp = viewModel::launchApp,
                                        onOpenAppOptions = viewModel::openAppOptions,
                                        onOpenApps = { viewModel.selectTab(LauncherTab.APPS) }
                                    )
                                }

                                AppDock(
                                    apps = state.pinnedApps,
                                    dockStyle = state.activeDockStyle,
                                    firstTileFocusRequester = dockFocusRequester,
                                    onFocusApp = viewModel::focusApp,
                                    onLaunchApp = viewModel::launchApp,
                                    onOpenAppOptions = viewModel::openAppOptions,
                                    onOpenAllApps = { viewModel.selectTab(LauncherTab.APPS) }
                                )
                            }
                        }

                        LauncherTab.APPS -> {
                            Column(modifier = Modifier.fillMaxSize()) {
                                Spacer(modifier = Modifier.height(16.dp))
                                Box(modifier = Modifier.weight(1f)) {
                                    AppsDrawerView(
                                        apps = state.filteredDrawerApps,
                                        pinnedPackages = state.prefs.pinnedPackages.toSet(),
                                        activeFilter = state.appsFilter,
                                        onSelectFilter = viewModel::setAppsFilter,
                                        onLaunchApp = viewModel::launchApp,
                                        onOpenAppOptions = viewModel::openAppOptions
                                    )
                                }
                            }
                        }

                        LauncherTab.LIVE -> {
                            Column(modifier = Modifier.fillMaxSize()) {
                                Spacer(modifier = Modifier.height(16.dp))
                                Box(modifier = Modifier.weight(1f)) {
                                    LiveTvView(
                                        tunerInputs = state.tunerInputs,
                                        liveApps = state.liveTvApps,
                                        onOpenLiveTv = viewModel::openLiveTv,
                                        onLaunchInput = viewModel::launchInput,
                                        onLaunchApp = viewModel::launchApp,
                                        onOpenStockGoogleTv = viewModel::openStockGoogleTv,
                                        onBrowseApps = { viewModel.selectTab(LauncherTab.APPS) }
                                    )
                                }
                            }
                        }

                        LauncherTab.INPUTS -> {
                            Column(modifier = Modifier.fillMaxSize()) {
                                Spacer(modifier = Modifier.height(16.dp))
                                Box(modifier = Modifier.weight(1f)) {
                                    InputsView(
                                        inputs = state.hdmiInputs,
                                        onLaunchInput = viewModel::launchInput,
                                        onOpenDisplay = viewModel::openDisplaySettings,
                                        onOpenBluetooth = viewModel::openBluetoothSettings,
                                        onOpenWifi = viewModel::openWifiSettings,
                                        onOpenTvSettings = viewModel::openTvSettings
                                    )
                                }
                            }
                        }

                        LauncherTab.LIBRARY -> {
                            Column(modifier = Modifier.fillMaxSize()) {
                                Spacer(modifier = Modifier.height(16.dp))
                                Box(modifier = Modifier.weight(1f)) {
                                    LibraryView(
                                        watchNextState = state.watchNextState,
                                        onLaunchItem = viewModel::launchWatchNext,
                                        onOpenDetails = viewModel::openDetails,
                                        onOpenStockGoogleTv = viewModel::openStockGoogleTv
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Search Overlay (scrim fade + modal scale/fade both in and out)
            AnimatedVisibility(
                visible = state.searchOpen,
                enter = fadeIn(tween(220)),
                exit = fadeOut(tween(180))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(palette.scrim)
                        .clickable(onClick = { viewModel.toggleSearch(false) })
                )
            }
            AnimatedVisibility(
                visible = state.searchOpen,
                enter = scaleIn(tween(240, easing = FastOutSlowInEasing), initialScale = 0.94f) + fadeIn(tween(200)),
                exit = scaleOut(tween(180, easing = FastOutSlowInEasing), targetScale = 0.96f) + fadeOut(tween(160)),
                modifier = Modifier.align(Alignment.TopCenter).padding(top = 56.dp)
            ) {
                SearchOverlayCard(
                    query = state.searchQuery,
                    apps = state.visibleApps,
                    watchNextItems = state.watchNextItems,
                    onQueryChange = viewModel::updateSearchQuery,
                    onVoiceSearch = viewModel::launchVoiceSearch,
                    onLaunchApp = viewModel::launchApp,
                    onLaunchWatchNext = viewModel::launchWatchNext,
                    onClose = { viewModel.toggleSearch(false) }
                )
            }

            // Quick Settings Drawer (scrim fade + right-edge slide both in and out)
            AnimatedVisibility(
                visible = state.settingsOpen,
                enter = fadeIn(tween(240)),
                exit = fadeOut(tween(200))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(palette.scrim)
                        .clickable(onClick = { viewModel.toggleSettings(false) })
                )
            }
            AnimatedVisibility(
                visible = state.settingsOpen,
                enter = slideInHorizontally(tween(280, easing = FastOutSlowInEasing)) { it } + fadeIn(tween(220)),
                exit = slideOutHorizontally(tween(230, easing = FastOutSlowInEasing)) { it } + fadeOut(tween(180)),
                modifier = Modifier.align(Alignment.CenterEnd)
            ) {
                QuickSettingsDrawerPanel(
                    prefs = state.prefs,
                    accessibilityEnabled = state.accessibilityEnabled,
                    hdmiInputs = state.hdmiInputs,
                    hiddenApps = state.hiddenApps,
                    currentVersionName = state.currentVersionName,
                    updateState = state.updateState,
                    onClose = { viewModel.toggleSettings(false) },
                    onWifi = viewModel::openWifiSettings,
                    onBluetooth = viewModel::openBluetoothSettings,
                    onDisplay = viewModel::openDisplaySettings,
                    onAllSettings = viewModel::openTvSettings,
                    onLaunchInput = viewModel::launchInput,
                    onSelectChalkTheme = viewModel::setChalkTheme,
                    onToggleOledBlack = viewModel::setOledBlack,
                    onSelectBackdropTheme = viewModel::setBackdropTheme,
                    onSelectDockStyle = viewModel::setDockStyle,
                    onToggleAdaptiveTint = viewModel::setAdaptiveAppTint,
                    onToggle24h = viewModel::setUse24HourClock,
                    onToggleWordmark = viewModel::setShowBrandWordmark,
                    onToggleHomeOverride = viewModel::setHomeOverrideEnabled,
                    onOpenAccessibility = viewModel::openAccessibilitySettings,
                    onOpenStockGoogleTv = viewModel::openStockGoogleTv,
                    onStartAmbient = viewModel::startAmbientNow,
                    onSelectAmbientTimeout = viewModel::setAmbientTimeout,
                    onOpenScreensaverSettings = viewModel::openScreensaverSettings,
                    onToggleAutoUpdates = viewModel::setAutoCheckUpdates,
                    onCheckUpdates = { viewModel.checkForUpdates(manual = true) },
                    onInstallUpdate = viewModel::downloadAndInstallUpdate,
                    onOpenInstallPermission = viewModel::openInstallPermissionSettings,
                    onUnhideApp = { app -> viewModel.toggleHidden(app.packageName, app.label) }
                )
            }

            // App Options Modal
            AnimatedVisibility(
                visible = state.appOptionsTarget != null,
                enter = fadeIn(tween(200)),
                exit = fadeOut(tween(170))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(palette.scrim)
                        .clickable(onClick = { viewModel.dismissOverlays() })
                )
            }
            AnimatedVisibility(
                visible = state.appOptionsTarget != null,
                enter = scaleIn(tween(220, easing = FastOutSlowInEasing), initialScale = 0.93f) + fadeIn(tween(190)),
                exit = scaleOut(tween(170, easing = FastOutSlowInEasing), targetScale = 0.95f) + fadeOut(tween(150)),
                modifier = Modifier.align(Alignment.Center)
            ) {
                val optionsApp = state.appOptionsTarget ?: lastOptionsApp
                if (optionsApp != null) {
                    val pinnedList = state.prefs.pinnedPackages
                    val idx = pinnedList.indexOf(optionsApp.packageName)
                    AppOptionsCard(
                        app = optionsApp,
                        isPinned = idx >= 0,
                        canMoveLeft = idx > 0,
                        canMoveRight = idx >= 0 && idx < pinnedList.lastIndex,
                        onOpen = { viewModel.launchApp(optionsApp) },
                        onTogglePin = { viewModel.togglePinned(optionsApp.packageName, optionsApp.label) },
                        onMoveLeft = { viewModel.reorderPinned(optionsApp.packageName, -1) },
                        onMoveRight = { viewModel.reorderPinned(optionsApp.packageName, +1) },
                        onHide = { viewModel.toggleHidden(optionsApp.packageName, optionsApp.label) },
                        onAppInfo = { viewModel.openAppInfo(optionsApp) }
                    )
                }
            }

            // Watch Next Details Modal
            AnimatedVisibility(
                visible = state.detailsTarget != null,
                enter = fadeIn(tween(200)),
                exit = fadeOut(tween(170))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(palette.scrim)
                        .clickable(onClick = { viewModel.dismissOverlays() })
                )
            }
            AnimatedVisibility(
                visible = state.detailsTarget != null,
                enter = scaleIn(tween(220, easing = FastOutSlowInEasing), initialScale = 0.93f) + fadeIn(tween(190)),
                exit = scaleOut(tween(170, easing = FastOutSlowInEasing), targetScale = 0.95f) + fadeOut(tween(150)),
                modifier = Modifier.align(Alignment.Center)
            ) {
                val detailItem = state.detailsTarget ?: lastDetailsItem
                if (detailItem != null) {
                    WatchNextDetailsCard(
                        item = detailItem,
                        onResume = { viewModel.launchWatchNext(detailItem) },
                        onClose = { viewModel.dismissOverlays() }
                    )
                }
            }

            // Smooth Launch Curtain when opening apps / inputs / shows
            AnimatedVisibility(
                visible = state.launchingLabel != null,
                enter = fadeIn(tween(180)) + scaleIn(tween(200, easing = FastOutSlowInEasing), initialScale = 0.96f),
                exit = fadeOut(tween(220))
            ) {
                LaunchCurtainOverlay(label = state.launchingLabel ?: lastLaunchLabel.orEmpty())
            }

            // Serene Ambient Mode (no mascot)
            AnimatedVisibility(
                visible = state.ambientActive,
                enter = fadeIn(tween(480, easing = FastOutSlowInEasing)),
                exit = fadeOut(tween(340, easing = FastOutSlowInEasing))
            ) {
                AmbientModeOverlay(
                    theme = state.activeTheme,
                    clockText = state.clockText,
                    dateText = state.ambientDateText,
                    onWake = viewModel::recordUserInteraction
                )
            }

            // Transient Chalk Toast Pill
            AnimatedVisibility(
                visible = state.toastMessage != null,
                enter = slideInVertically(tween(220, easing = FastOutSlowInEasing)) { 28 } + fadeIn(tween(200)),
                exit = slideOutVertically(tween(180, easing = FastOutSlowInEasing)) { 24 } + fadeOut(tween(160)),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 24.dp)
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(palette.chalk)
                        .dashedChalkBorder(
                            color = palette.yellow,
                            cornerRadius = 999.dp,
                            strokeWidth = 1.25.dp,
                            dashDp = 5.dp,
                            gapDp = 3.5.dp
                        )
                        .padding(horizontal = 20.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = state.toastMessage ?: lastToast.orEmpty(),
                        color = palette.bg,
                        fontFamily = ChalkFonts.Body,
                        fontSize = 13.sp
                    )
                }
            }
        }
    }
}

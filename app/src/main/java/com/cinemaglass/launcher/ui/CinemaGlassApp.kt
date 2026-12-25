package com.cinemaglass.launcher.ui

import android.view.KeyEvent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusTarget
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.cinemaglass.launcher.model.LauncherTab
import com.cinemaglass.launcher.model.UpdateState
import com.cinemaglass.launcher.ui.components.AppDock
import com.cinemaglass.launcher.ui.components.AppOptionsCard
import androidx.compose.animation.core.Animatable
import androidx.compose.ui.graphics.graphicsLayer
import com.cinemaglass.launcher.ui.components.AmbientScreensaverOverlay
import com.cinemaglass.launcher.ui.components.AppsDrawerView
import com.cinemaglass.launcher.ui.components.AtmosphericBackdrop
import com.cinemaglass.launcher.ui.components.HeroSpotlight
import com.cinemaglass.launcher.ui.components.InputsView
import com.cinemaglass.launcher.ui.components.LibraryView
import com.cinemaglass.launcher.ui.components.LiveTvView
import com.cinemaglass.launcher.ui.components.QuickSettingsDrawerPanel
import com.cinemaglass.launcher.ui.components.SearchOverlayCard
import com.cinemaglass.launcher.ui.components.TopNavBar
import com.cinemaglass.launcher.ui.components.WatchNextDetailsCard
import com.cinemaglass.launcher.ui.theme.CinemaGlassTheme
import com.cinemaglass.launcher.ui.theme.GlassColors

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun CinemaGlassApp(
    viewModel: LauncherViewModel,
    onSleepBlankChanged: (Boolean) -> Unit = {}
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val hasOverlay = state.searchOpen ||
        state.settingsOpen ||
        state.appOptionsTarget != null ||
        state.detailsTarget != null ||
        state.sleepBlankActive ||
        state.ambientScreensaverActive

    // Smooth 180ms Apple-style ease-in on cold launch or waking from sleep / screensaver
    val wakeAlpha = androidx.compose.runtime.remember { Animatable(0f) }
    LaunchedEffect(state.sleepBlankActive, state.ambientScreensaverActive) {
        onSleepBlankChanged(state.sleepBlankActive)
        if (!state.sleepBlankActive && !state.ambientScreensaverActive) {
            wakeAlpha.snapTo(0.18f)
            wakeAlpha.animateTo(1f, animationSpec = tween(durationMillis = 180, easing = FastOutSlowInEasing))
        }
    }

    CinemaGlassTheme {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
                .graphicsLayer { alpha = wakeAlpha.value }
                .onPreviewKeyEvent { keyEvent ->
                    val isDown = keyEvent.type == KeyEventType.KeyDown
                    if (isDown) viewModel.noteUserInteraction()

                    if (state.sleepBlankActive) {
                        if (isDown) viewModel.wakeFromSleep()
                        return@onPreviewKeyEvent true
                    }
                    if (state.ambientScreensaverActive) {
                        if (isDown) viewModel.dismissAmbientScreensaver()
                        return@onPreviewKeyEvent true
                    }

                    val keyCode = keyEvent.nativeKeyEvent.keyCode
                    if (isDown && state.prefs.uiSoundsEnabled) {
                        when (keyCode) {
                            KeyEvent.KEYCODE_DPAD_UP,
                            KeyEvent.KEYCODE_DPAD_DOWN,
                            KeyEvent.KEYCODE_DPAD_LEFT,
                            KeyEvent.KEYCODE_DPAD_RIGHT -> viewModel.playUiSound(isSelect = false)
                            KeyEvent.KEYCODE_DPAD_CENTER,
                            KeyEvent.KEYCODE_ENTER,
                            KeyEvent.KEYCODE_NUMPAD_ENTER -> viewModel.playUiSound(isSelect = true)
                        }
                    }

                    val reorderPkg = state.reorderingPackage
                    if (reorderPkg != null) {
                        when (keyCode) {
                            KeyEvent.KEYCODE_DPAD_LEFT -> {
                                if (isDown) viewModel.reorderPinned(reorderPkg, -1)
                                return@onPreviewKeyEvent true
                            }
                            KeyEvent.KEYCODE_DPAD_RIGHT -> {
                                if (isDown) viewModel.reorderPinned(reorderPkg, +1)
                                return@onPreviewKeyEvent true
                            }
                            KeyEvent.KEYCODE_DPAD_UP,
                            KeyEvent.KEYCODE_DPAD_DOWN -> return@onPreviewKeyEvent true
                            KeyEvent.KEYCODE_DPAD_CENTER,
                            KeyEvent.KEYCODE_ENTER,
                            KeyEvent.KEYCODE_NUMPAD_ENTER,
                            KeyEvent.KEYCODE_BACK -> {
                                if (isDown) viewModel.finishReordering()
                                return@onPreviewKeyEvent true
                            }
                        }
                    }

                    if (!isDown) return@onPreviewKeyEvent false
                    when (keyCode) {
                        KeyEvent.KEYCODE_BACK -> viewModel.dismissOverlays()
                        KeyEvent.KEYCODE_MENU -> {
                            val focused = viewModel.focusedApp.value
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
                }
        ) {
            // Single pre-vignetted 1280x720 twilight Aerial backdrop (or pure OLED Black) + subtle Day/Night tint
            AtmosphericBackdrop(
                dimMore = state.activeTab != LauncherTab.HOME,
                oledBlack = state.prefs.oledBackdrop,
                autoDayNightTint = state.prefs.autoDayNightTint,
                dayPhaseFlow = viewModel.dayPhase
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 48.dp, vertical = 26.dp)
                    .focusProperties {
                        canFocus = false
                        enter = { if (hasOverlay) FocusRequester.Cancel else FocusRequester.Default }
                    }
                    .focusTarget()
            ) {
                TopNavBar(
                    activeTab = state.activeTab,
                    autoSwitchTabs = state.prefs.autoSwitchTabs,
                    clockFlow = viewModel.clockText,
                    weatherFlow = viewModel.weather,
                    showWeather = state.prefs.showWeather,
                    updateAvailable = state.updateState is UpdateState.Available,
                    onSelectTab = viewModel::selectTab,
                    onOpenSearch = { viewModel.toggleSearch(true) },
                    onVoiceSearch = viewModel::launchVoiceSearch,
                    onOpenSettings = { viewModel.toggleSettings(true) }
                )

                Crossfade(
                    targetState = state.activeTab,
                    animationSpec = tween(durationMillis = 110, easing = FastOutSlowInEasing),
                    modifier = Modifier.weight(1f),
                    label = "tabCrossfade"
                ) { tab ->
                    when (tab) {
                        LauncherTab.HOME -> {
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
                                    HeroSpotlight(
                                        focusedAppFlow = viewModel.focusedApp,
                                        fallbackApp = state.pinnedApps.firstOrNull() ?: state.visibleApps.firstOrNull(),
                                        watchNextByPackage = state.watchNextByPackage,
                                        onLaunchApp = viewModel::launchApp,
                                        onLaunchWatchNext = viewModel::launchWatchNext,
                                        onOpenAppOptions = viewModel::openAppOptions,
                                        onOpenApps = { viewModel.selectTab(LauncherTab.APPS, moveFocusToContent = true) }
                                    )
                                }

                                AppDock(
                                    apps = state.pinnedApps,
                                    dockStyle = state.activeDockStyle,
                                    focusTargetPkgProvider = { viewModel.lastFocusedDockPkg },
                                    focusRequestTick = state.dockFocusRequestTick,
                                    reorderingPackage = state.reorderingPackage,
                                    onFinishReorder = viewModel::finishReordering,
                                    onFocusApp = viewModel::focusApp,
                                    onLaunchApp = viewModel::launchApp,
                                    onOpenAppOptions = viewModel::openAppOptions,
                                    onOpenAllApps = { viewModel.selectTab(LauncherTab.APPS, moveFocusToContent = true) }
                                )
                            }
                        }

                        LauncherTab.APPS -> {
                            Column(modifier = Modifier.fillMaxSize()) {
                                Spacer(modifier = Modifier.height(18.dp))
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
                                Spacer(modifier = Modifier.height(18.dp))
                                Box(modifier = Modifier.weight(1f)) {
                                    LiveTvView(
                                        tunerInputs = state.tunerInputs,
                                        liveApps = state.liveTvApps,
                                        onOpenLiveTv = viewModel::openLiveTv,
                                        onLaunchInput = viewModel::launchInput,
                                        onLaunchApp = viewModel::launchApp,
                                        onOpenStockGoogleTv = viewModel::openStockGoogleTv,
                                        onBrowseApps = { viewModel.selectTab(LauncherTab.APPS, moveFocusToContent = true) }
                                    )
                                }
                            }
                        }

                        LauncherTab.INPUTS -> {
                            Column(modifier = Modifier.fillMaxSize()) {
                                Spacer(modifier = Modifier.height(18.dp))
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
                                Spacer(modifier = Modifier.height(18.dp))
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

            // Spotlight Search Overlay (focus-trapped)
            AnimatedVisibility(
                visible = state.searchOpen,
                enter = fadeIn(tween(110)),
                exit = fadeOut(tween(90))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(GlassColors.Scrim)
                        .pointerInput(Unit) { detectTapGestures { viewModel.toggleSearch(false) } }
                        .padding(top = 60.dp)
                        .focusProperties {
                            canFocus = false
                            exit = { if (hasOverlay) FocusRequester.Cancel else FocusRequester.Default }
                        }
                        .focusTarget(),
                    contentAlignment = Alignment.TopCenter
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
            }

            // Apple tvOS Control Center Drawer (focus-trapped)
            AnimatedVisibility(
                visible = state.settingsOpen,
                enter = fadeIn(tween(110)),
                exit = fadeOut(tween(90))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(GlassColors.Scrim)
                        .pointerInput(Unit) { detectTapGestures { viewModel.toggleSettings(false) } }
                        .focusProperties {
                            canFocus = false
                            exit = { if (hasOverlay) FocusRequester.Cancel else FocusRequester.Default }
                        }
                        .focusTarget(),
                    contentAlignment = Alignment.CenterEnd
                ) {
                    QuickSettingsDrawerPanel(
                        prefs = state.prefs,
                        networkStatus = state.networkStatus,
                        hdmiInputs = state.hdmiInputs,
                        accessibilityEnabled = state.accessibilityEnabled,
                        hiddenApps = state.hiddenApps,
                        recentApps = state.recentApps,
                        sleepTimerMinutesLeft = state.sleepTimerMinutesLeft,
                        audioFlow = viewModel.audioState,
                        mediaPlayingFlow = viewModel.isMediaPlaying,
                        currentVersionName = state.currentVersionName,
                        updateState = state.updateState,
                        onClose = { viewModel.toggleSettings(false) },
                        onWifi = viewModel::openWifiSettings,
                        onBluetooth = viewModel::openBluetoothSettings,
                        onDisplay = viewModel::openDisplaySettings,
                        onVoiceSearch = viewModel::launchVoiceSearch,
                        onAllSettings = viewModel::openTvSettings,
                        onLaunchInput = viewModel::launchInput,
                        onSelectDockStyle = viewModel::setDockStyle,
                        onToggle24h = viewModel::setUse24HourClock,
                        onAdjustVolume = viewModel::adjustVolume,
                        onToggleMute = viewModel::toggleMute,
                        onMediaPlayPause = viewModel::mediaPlayPause,
                        onMediaNext = viewModel::mediaNext,
                        onMediaPrevious = viewModel::mediaPrevious,
                        onStartScreensaver = viewModel::startAmbientScreensaver,
                        onCycleIdleScreensaver = viewModel::cycleIdleScreensaver,
                        onCycleSleepTimer = viewModel::cycleSleepTimer,
                        onToggleOledBackdrop = viewModel::setOledBackdrop,
                        onToggleAutoSwitchTabs = viewModel::setAutoSwitchTabs,
                        onToggleShowWeather = viewModel::setShowWeather,
                        onToggleUiSounds = viewModel::setUiSoundsEnabled,
                        onToggleAutoDayNight = viewModel::setAutoDayNightTint,
                        onLaunchRecentApp = viewModel::launchApp,
                        onOpenRecentAppInfo = viewModel::openAppInfo,
                        onToggleHomeOverride = viewModel::setHomeOverrideEnabled,
                        onOpenAccessibility = viewModel::openAccessibilitySettings,
                        onOpenStockGoogleTv = viewModel::openStockGoogleTv,
                        onToggleAutoUpdates = viewModel::setAutoCheckUpdates,
                        onCheckUpdates = { viewModel.checkForUpdates(manual = true) },
                        onInstallUpdate = viewModel::downloadAndInstallUpdate,
                        onOpenInstallPermission = viewModel::openInstallPermissionSettings,
                        onUnhideApp = { app -> viewModel.toggleHidden(app.packageName, app.label) }
                    )
                }
            }

            // App Options Modal (focus-trapped)
            val optionsApp = state.appOptionsTarget
            AnimatedVisibility(
                visible = optionsApp != null,
                enter = fadeIn(tween(100)),
                exit = fadeOut(tween(80))
            ) {
                if (optionsApp != null) {
                    val pinnedList = state.prefs.pinnedPackages
                    val isPinned = optionsApp.packageName in pinnedList
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(GlassColors.Scrim)
                            .pointerInput(Unit) { detectTapGestures { viewModel.dismissOverlays() } }
                            .focusProperties {
                                canFocus = false
                                exit = { if (hasOverlay) FocusRequester.Cancel else FocusRequester.Default }
                            }
                            .focusTarget(),
                        contentAlignment = Alignment.Center
                    ) {
                        AppOptionsCard(
                            app = optionsApp,
                            isPinned = isPinned,
                            canReorder = isPinned && pinnedList.size > 1,
                            onOpen = { viewModel.launchApp(optionsApp) },
                            onTogglePin = { viewModel.togglePinned(optionsApp.packageName, optionsApp.label) },
                            onStartReorder = { viewModel.startReordering(optionsApp.packageName) },
                            onHide = { viewModel.toggleHidden(optionsApp.packageName, optionsApp.label) },
                            onAppInfo = { viewModel.openAppInfo(optionsApp) }
                        )
                    }
                }
            }

            // Watch Next Details Modal (focus-trapped)
            val detailItem = state.detailsTarget
            AnimatedVisibility(
                visible = detailItem != null,
                enter = fadeIn(tween(100)),
                exit = fadeOut(tween(80))
            ) {
                if (detailItem != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(GlassColors.Scrim)
                            .pointerInput(Unit) { detectTapGestures { viewModel.dismissOverlays() } }
                            .focusProperties {
                                canFocus = false
                                exit = { if (hasOverlay) FocusRequester.Cancel else FocusRequester.Default }
                            }
                            .focusTarget(),
                        contentAlignment = Alignment.Center
                    ) {
                        WatchNextDetailsCard(
                            item = detailItem,
                            onResume = { viewModel.launchWatchNext(detailItem) },
                            onClose = { viewModel.dismissOverlays() }
                        )
                    }
                }
            }

            // Transient frosted-white toast pill
            AnimatedVisibility(
                visible = state.toastMessage != null,
                enter = fadeIn(tween(100)),
                exit = fadeOut(tween(100)),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 22.dp)
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(GlassColors.ActivePill)
                        .padding(horizontal = 20.dp, vertical = 9.dp)
                ) {
                    Text(
                        text = state.toastMessage.orEmpty(),
                        color = GlassColors.TextOnLight,
                        fontFamily = FontFamily.SansSerif,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            // In-app Liquid Glass Ambient Screensaver (Start Now or Idle Timer)
            AnimatedVisibility(
                visible = state.ambientScreensaverActive,
                enter = fadeIn(tween(450)),
                exit = fadeOut(tween(180))
            ) {
                AmbientScreensaverOverlay(
                    clockFlow = viewModel.clockText,
                    dateFlow = viewModel.dateText,
                    weatherFlow = viewModel.weather,
                    oledBlack = state.prefs.oledBackdrop,
                    onDismiss = viewModel::dismissAmbientScreensaver
                )
            }

            // Pitch-black Sleep Curtain (dims backlight via MainActivity & wakes on any remote key press)
            AnimatedVisibility(
                visible = state.sleepBlankActive,
                enter = fadeIn(tween(350)),
                exit = fadeOut(tween(160))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black)
                        .pointerInput(Unit) { detectTapGestures { viewModel.wakeFromSleep() } }
                )
            }
        }
    }
}

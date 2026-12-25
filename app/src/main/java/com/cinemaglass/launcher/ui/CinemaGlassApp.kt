package com.cinemaglass.launcher.ui

import android.view.KeyEvent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.cinemaglass.launcher.model.LauncherTab
import com.cinemaglass.launcher.model.UpdateState
import com.cinemaglass.launcher.ui.components.AppDock
import com.cinemaglass.launcher.ui.components.AppOptionsCard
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

@Composable
fun CinemaGlassApp(viewModel: LauncherViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val dockFocusRequester = remember { FocusRequester() }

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
            state.detailsTarget == null
        ) {
            runCatching { dockFocusRequester.requestFocus() }
        }
    }

    CinemaGlassTheme {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .onPreviewKeyEvent { keyEvent ->
                    if (keyEvent.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                    when (keyEvent.nativeKeyEvent.keyCode) {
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
            // Single pre-vignetted 1280x720 twilight Aerial backdrop
            AtmosphericBackdrop(dimMore = state.activeTab != LauncherTab.HOME)

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 48.dp, vertical = 26.dp)
            ) {
                TopNavBar(
                    activeTab = state.activeTab,
                    clockFlow = viewModel.clockText,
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
                                        onBrowseApps = { viewModel.selectTab(LauncherTab.APPS) }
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

            // Spotlight Search Overlay
            AnimatedVisibility(
                visible = state.searchOpen,
                enter = fadeIn(tween(110)),
                exit = fadeOut(tween(90))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(GlassColors.Scrim)
                        .clickable(onClick = { viewModel.toggleSearch(false) })
                        .padding(top = 60.dp),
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

            // Apple tvOS Control Center Drawer
            AnimatedVisibility(
                visible = state.settingsOpen,
                enter = fadeIn(tween(110)),
                exit = fadeOut(tween(90))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(GlassColors.Scrim)
                        .clickable(onClick = { viewModel.toggleSettings(false) }),
                    contentAlignment = Alignment.CenterEnd
                ) {
                    QuickSettingsDrawerPanel(
                        prefs = state.prefs,
                        networkStatus = state.networkStatus,
                        hdmiInputs = state.hdmiInputs,
                        accessibilityEnabled = state.accessibilityEnabled,
                        hiddenApps = state.hiddenApps,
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

            // App Options Modal
            val optionsApp = state.appOptionsTarget
            AnimatedVisibility(
                visible = optionsApp != null,
                enter = fadeIn(tween(100)),
                exit = fadeOut(tween(80))
            ) {
                if (optionsApp != null) {
                    val pinnedList = state.prefs.pinnedPackages
                    val idx = pinnedList.indexOf(optionsApp.packageName)
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(GlassColors.Scrim)
                            .clickable(onClick = { viewModel.dismissOverlays() }),
                        contentAlignment = Alignment.Center
                    ) {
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
            }

            // Watch Next Details Modal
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
                            .clickable(onClick = { viewModel.dismissOverlays() }),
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
        }
    }
}

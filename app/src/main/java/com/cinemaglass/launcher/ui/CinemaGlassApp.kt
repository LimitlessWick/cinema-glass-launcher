package com.cinemaglass.launcher.ui

import android.view.KeyEvent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.cinemaglass.launcher.model.LauncherTab
import com.cinemaglass.launcher.ui.components.AmbientModeOverlay
import com.cinemaglass.launcher.ui.components.AppDock
import com.cinemaglass.launcher.ui.components.AppOptionsModal
import com.cinemaglass.launcher.ui.components.AppsDrawerView
import com.cinemaglass.launcher.ui.components.AtmosphericBackdrop
import com.cinemaglass.launcher.ui.components.ContinueWatchingRow
import com.cinemaglass.launcher.ui.components.HeroSpotlight
import com.cinemaglass.launcher.ui.components.LibraryView
import com.cinemaglass.launcher.ui.components.QuickSettingsDrawer
import com.cinemaglass.launcher.ui.components.SearchOverlay
import com.cinemaglass.launcher.ui.components.TopNavBar
import com.cinemaglass.launcher.ui.components.WatchNextDetailsModal
import com.cinemaglass.launcher.ui.theme.CinemaColors
import com.cinemaglass.launcher.ui.theme.CinemaGlassTheme

@Composable
fun CinemaGlassApp(viewModel: LauncherViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val dockFocusRequester = remember { FocusRequester() }

    LaunchedEffect(state.activeTab, state.pinnedApps.isNotEmpty()) {
        if (state.activeTab == LauncherTab.HOME && !state.searchOpen && !state.settingsOpen) {
            runCatching { dockFocusRequester.requestFocus() }
        }
    }

    CinemaGlassTheme {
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
            // Full-bleed crossfading atmospheric backdrop
            val activeHero = if (state.activeTab == LauncherTab.HOME) state.heroWatchNext else null
            AtmosphericBackdrop(
                posterUri = activeHero?.posterUri,
                fallbackTheme = state.activeTheme,
                adaptiveTintColor = state.focusedApp?.accentColor,
                enableAdaptiveTint = state.prefs.adaptiveAppTint,
                dimMore = state.activeTab != LauncherTab.HOME
            )

            // Main 10-foot safe-area layout
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 48.dp, vertical = 26.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                TopNavBar(
                    activeTab = state.activeTab,
                    networkStatus = state.networkStatus,
                    clockText = state.clockText,
                    showBrandWordmark = state.prefs.showBrandWordmark,
                    updateAvailable = state.updateState is com.cinemaglass.launcher.model.UpdateState.Available,
                    onSelectTab = viewModel::selectTab,
                    onOpenSearch = { viewModel.toggleSearch(true) },
                    onOpenWifi = viewModel::openWifiSettings,
                    onOpenSettings = { viewModel.toggleSettings(true) }
                )

                when (state.activeTab) {
                    LauncherTab.HOME -> {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .padding(top = 12.dp, bottom = 8.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            HeroSpotlight(
                                watchNext = state.heroWatchNext,
                                focusedApp = state.focusedApp,
                                theme = state.activeTheme,
                                onResumeWatchNext = viewModel::launchWatchNext,
                                onOpenDetails = viewModel::openDetails,
                                onLaunchApp = viewModel::launchApp,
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

                        if (state.watchNextItems.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(14.dp))
                            ContinueWatchingRow(
                                items = state.watchNextItems,
                                onFocusItem = viewModel::focusWatchNext,
                                onLaunchItem = viewModel::launchWatchNext
                            )
                        }
                    }

                    LauncherTab.APPS -> {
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

                    LauncherTab.LIBRARY -> {
                        Spacer(modifier = Modifier.height(16.dp))
                        Box(modifier = Modifier.weight(1f)) {
                            LibraryView(
                                watchNextState = state.watchNextState,
                                onLaunchItem = viewModel::launchWatchNext,
                                onOpenStockGoogleTv = viewModel::openStockGoogleTv
                            )
                        }
                    }
                }
            }

            // Overlays
            AnimatedVisibility(visible = state.searchOpen, enter = fadeIn(), exit = fadeOut()) {
                SearchOverlay(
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

            AnimatedVisibility(visible = state.settingsOpen, enter = fadeIn(), exit = fadeOut()) {
                QuickSettingsDrawer(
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
                    onSelectTheme = viewModel::setBackdropTheme,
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

            val optionsApp = state.appOptionsTarget
            if (optionsApp != null) {
                val pinnedList = state.prefs.pinnedPackages
                val idx = pinnedList.indexOf(optionsApp.packageName)
                AppOptionsModal(
                    app = optionsApp,
                    isPinned = idx >= 0,
                    canMoveLeft = idx > 0,
                    canMoveRight = idx >= 0 && idx < pinnedList.lastIndex,
                    onOpen = { viewModel.launchApp(optionsApp) },
                    onTogglePin = { viewModel.togglePinned(optionsApp.packageName, optionsApp.label) },
                    onMoveLeft = { viewModel.reorderPinned(optionsApp.packageName, -1) },
                    onMoveRight = { viewModel.reorderPinned(optionsApp.packageName, +1) },
                    onHide = { viewModel.toggleHidden(optionsApp.packageName, optionsApp.label) },
                    onAppInfo = { viewModel.openAppInfo(optionsApp) },
                    onClose = { viewModel.dismissOverlays() }
                )
            }

            val detailItem = state.detailsTarget
            if (detailItem != null) {
                WatchNextDetailsModal(
                    item = detailItem,
                    onResume = { viewModel.launchWatchNext(detailItem) },
                    onClose = { viewModel.dismissOverlays() }
                )
            }

            AnimatedVisibility(visible = state.ambientActive, enter = fadeIn(), exit = fadeOut()) {
                AmbientModeOverlay(
                    theme = state.activeTheme,
                    clockText = state.clockText,
                    dateText = state.ambientDateText,
                    onWake = viewModel::recordUserInteraction
                )
            }

            // Transient subtle toast pill
            AnimatedVisibility(
                visible = state.toastMessage != null,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 22.dp)
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(Color(0xE8F5F2EC))
                        .border(1.dp, Color(0x33FFFFFF), RoundedCornerShape(999.dp))
                        .padding(horizontal = 18.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = state.toastMessage.orEmpty(),
                        color = CinemaColors.Obsidian,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

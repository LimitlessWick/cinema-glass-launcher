package com.cinemaglass.launcher.ui.components

import android.view.KeyEvent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DisplaySettings
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SettingsEthernet
import androidx.compose.material.icons.rounded.SettingsInputHdmi
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.cinemaglass.launcher.model.AudioState
import com.cinemaglass.launcher.model.DockStyle
import com.cinemaglass.launcher.model.LauncherPrefs
import com.cinemaglass.launcher.model.NetworkStatus
import com.cinemaglass.launcher.model.TvApp
import com.cinemaglass.launcher.model.TvInputItem
import com.cinemaglass.launcher.model.UpdateState
import com.cinemaglass.launcher.ui.theme.GlassColors
import com.cinemaglass.launcher.ui.theme.liquidGlassSurface
import com.cinemaglass.launcher.ui.theme.tvGlassFocusable
import kotlinx.coroutines.flow.StateFlow

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun QuickSettingsDrawerPanel(
    prefs: LauncherPrefs,
    networkStatus: NetworkStatus,
    hdmiInputs: List<TvInputItem>,
    accessibilityEnabled: Boolean,
    hiddenApps: List<TvApp>,
    recentApps: List<TvApp>,
    sleepTimerMinutesLeft: Int?,
    audioFlow: StateFlow<AudioState>,
    mediaPlayingFlow: StateFlow<Boolean>,
    currentVersionName: String,
    updateState: UpdateState,
    onClose: () -> Unit,
    onWifi: () -> Unit,
    onBluetooth: () -> Unit,
    onDisplay: () -> Unit,
    onVoiceSearch: () -> Unit,
    onAllSettings: () -> Unit,
    onLaunchInput: (TvInputItem) -> Unit,
    onSelectDockStyle: (DockStyle) -> Unit,
    onToggle24h: (Boolean) -> Unit,
    onAdjustVolume: (Int) -> Unit,
    onToggleMute: () -> Unit,
    onMediaPlayPause: () -> Unit,
    onMediaNext: () -> Unit,
    onMediaPrevious: () -> Unit,
    onStartScreensaver: () -> Unit,
    onCycleIdleScreensaver: () -> Unit,
    onCycleSleepTimer: () -> Unit,
    onToggleOledBackdrop: (Boolean) -> Unit,
    onToggleAutoSwitchTabs: (Boolean) -> Unit,
    onToggleShowWeather: (Boolean) -> Unit,
    onToggleUiSounds: (Boolean) -> Unit,
    onToggleAutoDayNight: (Boolean) -> Unit,
    onLaunchRecentApp: (TvApp) -> Unit,
    onOpenRecentAppInfo: (TvApp) -> Unit,
    onToggleHomeOverride: (Boolean) -> Unit,
    onOpenAccessibility: () -> Unit,
    onOpenStockGoogleTv: () -> Unit,
    onToggleAutoUpdates: (Boolean) -> Unit,
    onCheckUpdates: () -> Unit,
    onInstallUpdate: () -> Unit,
    onOpenInstallPermission: () -> Unit,
    onUnhideApp: (TvApp) -> Unit,
    modifier: Modifier = Modifier
) {
    val closeFocus = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        runCatching { closeFocus.requestFocus() }
    }
    val activeStyle = DockStyle.fromId(prefs.dockStyle)
    val nextStyle = if (activeStyle == DockStyle.ICONS) DockStyle.BANNERS else DockStyle.ICONS
    val isOnline = networkStatus != NetworkStatus.OFFLINE
    val netIcon = when (networkStatus) {
        NetworkStatus.WIFI -> Icons.Rounded.Wifi
        NetworkStatus.ETHERNET -> Icons.Rounded.SettingsEthernet
        NetworkStatus.OFFLINE -> Icons.Rounded.WifiOff
    }
    val netSubtitle = when (networkStatus) {
        NetworkStatus.WIFI -> "Wi-Fi"
        NetworkStatus.ETHERNET -> "Ethernet"
        NetworkStatus.OFFLINE -> "Offline"
    }

    Column(
        modifier = modifier
            .width(368.dp)
            .fillMaxHeight()
            .padding(top = 18.dp, bottom = 18.dp, end = 18.dp)
            .liquidGlassSurface(RoundedCornerShape(28.dp), GlassColors.SheetBg)
            .pointerInput(Unit) { detectTapGestures { } }
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Top pill header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier
                    .liquidGlassSurface(CircleShape, Color(0x22FFFFFF))
                    .padding(horizontal = 12.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(Color(0x38FFFFFF)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Q",
                        color = GlassColors.TextPrimary,
                        fontFamily = FontFamily.SansSerif,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = "Hisense 75\" QD6  ·  v$currentVersionName",
                    color = GlassColors.TextPrimary,
                    fontFamily = FontFamily.SansSerif,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            Box(
                modifier = Modifier
                    .size(34.dp)
                    .focusRequester(closeFocus)
                    .tvGlassFocusable(
                        isCircle = true,
                        focusedScale = 1.06f,
                        focusedBg = GlassColors.TileFocusedBg,
                        unfocusedBg = Color(0x22FFFFFF),
                        showFocusBorder = false,
                        showFocusSheen = false,
                        focusDurationMs = 120,
                        onClick = onClose
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Close, contentDescription = "Close", tint = GlassColors.TextPrimary, modifier = Modifier.size(16.dp))
            }
        }

        // Live Volume Bar + Mute (isolated audioFlow collection)
        VolumeControlCard(
            audioFlow = audioFlow,
            onAdjustVolume = onAdjustVolume,
            onToggleMute = onToggleMute
        )

        // Compact Now-Playing Mini Bar (visible when audio is playing in background)
        NowPlayingCard(
            mediaPlayingFlow = mediaPlayingFlow,
            onPlayPause = onMediaPlayPause,
            onNext = onMediaNext,
            onPrevious = onMediaPrevious
        )

        // 2-Column Tactile Apple Control Center Squircles
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            ControlSquircle(
                title = "Wi-Fi",
                subtitle = netSubtitle,
                icon = netIcon,
                activeBlue = isOnline,
                onClick = onWifi,
                modifier = Modifier.weight(1f)
            )
            ControlSquircle(
                title = "Bluetooth",
                subtitle = "Audio & Remotes",
                icon = Icons.Rounded.Bluetooth,
                onClick = onBluetooth,
                modifier = Modifier.weight(1f)
            )
        }

        val quickInputs = hdmiInputs.take(2)
        if (quickInputs.isNotEmpty()) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                quickInputs.forEach { input ->
                    ControlSquircle(
                        title = input.label,
                        subtitle = input.typeLabel,
                        icon = Icons.Rounded.SettingsInputHdmi,
                        onClick = { onLaunchInput(input) },
                        modifier = Modifier.weight(1f)
                    )
                }
                if (quickInputs.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            ControlSquircle(
                title = "Screensaver",
                subtitle = "Start Now",
                icon = Icons.Rounded.NightsStay,
                onClick = onStartScreensaver,
                modifier = Modifier.weight(1f)
            )
            ControlSquircle(
                title = "Idle Timer",
                subtitle = if (prefs.idleScreensaverMinutes > 0) "${prefs.idleScreensaverMinutes}m" else "Off",
                icon = Icons.Rounded.Timer,
                activeBlue = prefs.idleScreensaverMinutes > 0,
                onClick = onCycleIdleScreensaver,
                modifier = Modifier.weight(1f)
            )
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            ControlSquircle(
                title = "Sleep Timer",
                subtitle = sleepTimerMinutesLeft?.let { "${it}m left" } ?: "Off",
                icon = Icons.Rounded.Bedtime,
                activeBlue = sleepTimerMinutesLeft != null,
                onClick = onCycleSleepTimer,
                modifier = Modifier.weight(1f)
            )
            ControlSquircle(
                title = "Backdrop",
                subtitle = if (prefs.oledBackdrop) "OLED Black" else "Twilight",
                icon = Icons.Rounded.DarkMode,
                activeBlue = prefs.oledBackdrop,
                onClick = { onToggleOledBackdrop(!prefs.oledBackdrop) },
                modifier = Modifier.weight(1f)
            )
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            ControlSquircle(
                title = "Picture",
                subtitle = "Display & Vision",
                icon = Icons.Rounded.DisplaySettings,
                onClick = onDisplay,
                modifier = Modifier.weight(1f)
            )
            ControlSquircle(
                title = "Hey Google",
                subtitle = "Voice Search",
                icon = Icons.Rounded.Mic,
                onClick = onVoiceSearch,
                modifier = Modifier.weight(1f)
            )
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            ControlSquircle(
                title = "Dock Style",
                subtitle = activeStyle.label,
                icon = Icons.Rounded.GridView,
                onClick = { onSelectDockStyle(nextStyle) },
                modifier = Modifier.weight(1f)
            )
            ControlSquircle(
                title = "Clock",
                subtitle = if (prefs.use24HourClock) "24-Hour" else "12-Hour",
                icon = Icons.Rounded.Schedule,
                onClick = { onToggle24h(!prefs.use24HourClock) },
                modifier = Modifier.weight(1f)
            )
        }

        ControlSquircle(
            title = "All Settings",
            subtitle = "Google TV System",
            icon = Icons.Rounded.Settings,
            onClick = onAllSettings,
            modifier = Modifier.fillMaxWidth()
        )

        // Recent Apps strip (quick relaunch or Hold OK for App Info / Force Stop)
        if (recentApps.isNotEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .liquidGlassSurface(RoundedCornerShape(20.dp), Color(0x18FFFFFF))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Recent Apps",
                        color = GlassColors.TextPrimary,
                        fontFamily = FontFamily.SansSerif,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Hold OK · Force Stop",
                        color = GlassColors.TextSecondary.copy(alpha = 0.72f),
                        fontFamily = FontFamily.SansSerif,
                        fontSize = 10.sp
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val items = recentApps.take(4)
                    items.forEach { app ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(58.dp)
                                .tvGlassFocusable(
                                    cornerRadius = 14.dp,
                                    focusedScale = 1.07f,
                                    focusedBg = GlassColors.TileFocusedBg,
                                    unfocusedBg = GlassColors.TileBg,
                                    showFocusSheen = true,
                                    onLongClick = { onOpenRecentAppInfo(app) },
                                    onClick = { onLaunchRecentApp(app) }
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            when {
                                app.squareIcon != null && app.isFullBleedSquare -> Image(
                                    bitmap = app.squareIcon,
                                    contentDescription = app.label,
                                    contentScale = ContentScale.Crop,
                                    filterQuality = FilterQuality.Medium,
                                    modifier = Modifier.fillMaxSize()
                                )
                                app.squareIcon != null -> Image(
                                    bitmap = app.squareIcon,
                                    contentDescription = app.label,
                                    contentScale = ContentScale.Fit,
                                    filterQuality = FilterQuality.Medium,
                                    modifier = Modifier.fillMaxSize().padding(6.dp)
                                )
                                app.tvBanner != null -> Image(
                                    bitmap = app.tvBanner,
                                    contentDescription = app.label,
                                    contentScale = ContentScale.Fit,
                                    filterQuality = FilterQuality.Medium,
                                    modifier = Modifier.fillMaxSize().padding(4.dp)
                                )
                                else -> Text(
                                    text = app.label.take(2).uppercase(),
                                    color = GlassColors.TextPrimary,
                                    fontFamily = FontFamily.SansSerif,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                    repeat(4 - items.size) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }

        // Compact Launcher Behavior toggles
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .liquidGlassSurface(RoundedCornerShape(20.dp), Color(0x18FFFFFF))
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Launcher",
                color = GlassColors.TextPrimary,
                fontFamily = FontFamily.SansSerif,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )
            CompactToggleRow(
                title = "Auto-Switch Tabs",
                checked = prefs.autoSwitchTabs,
                onToggle = onToggleAutoSwitchTabs
            )
            CompactToggleRow(
                title = "Weather in Top Bar",
                checked = prefs.showWeather,
                onToggle = onToggleShowWeather
            )
        }

        // Home Button Override card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .liquidGlassSurface(RoundedCornerShape(20.dp), Color(0x18FFFFFF))
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(
                            if (accessibilityEnabled && prefs.homeOverrideEnabled) GlassColors.AppleGreen
                            else GlassColors.AppleBlue
                        )
                )
                Text(
                    text = when {
                        accessibilityEnabled && prefs.homeOverrideEnabled -> "Home Override Active"
                        accessibilityEnabled && !prefs.homeOverrideEnabled -> "Home Override Paused"
                        else -> "Accessibility Not Enabled"
                    },
                    color = GlassColors.TextPrimary,
                    fontFamily = FontFamily.SansSerif,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
            CompactToggleRow(
                title = "Intercept Home Key",
                checked = prefs.homeOverrideEnabled,
                onToggle = onToggleHomeOverride
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                GlassActionButton("Accessibility", Modifier.weight(1f), onClick = onOpenAccessibility)
                GlassActionButton("Stock Google TV", Modifier.weight(1f), onClick = onOpenStockGoogleTv)
            }
        }

        // Software Update (OTA) card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .liquidGlassSurface(RoundedCornerShape(20.dp), Color(0x18FFFFFF))
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val statusText = when (updateState) {
                is UpdateState.Idle -> "Software Update · v$currentVersionName"
                is UpdateState.Checking -> "Checking for updates…"
                is UpdateState.UpToDate -> "Up to date (v$currentVersionName)"
                is UpdateState.Available -> "v${updateState.info.versionName} Available"
                is UpdateState.Downloading -> "Downloading… ${(updateState.progress * 100).toInt()}%"
                is UpdateState.NeedsPermission -> "Allow unknown-app installs"
                is UpdateState.Error -> "Error: ${updateState.message}"
            }
            val dotColor = when (updateState) {
                is UpdateState.Available -> GlassColors.AppleBlue
                is UpdateState.UpToDate -> GlassColors.AppleGreen
                is UpdateState.Error -> GlassColors.AppleRed
                is UpdateState.Downloading,
                is UpdateState.Checking -> GlassColors.AppleBlue.copy(alpha = 0.72f)
                else -> Color(0x66FFFFFF)
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(dotColor)
                )
                Text(
                    text = statusText,
                    color = when (updateState) {
                        is UpdateState.Available -> GlassColors.AppleBlue
                        is UpdateState.Error -> GlassColors.AppleRed
                        else -> GlassColors.TextPrimary
                    },
                    fontFamily = FontFamily.SansSerif,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
            if (updateState is UpdateState.Available && updateState.info.notes.isNotBlank()) {
                Text(
                    text = updateState.info.notes,
                    color = GlassColors.TextSecondary,
                    fontFamily = FontFamily.SansSerif,
                    fontSize = 11.sp,
                    lineHeight = 15.sp
                )
            }
            if (updateState is UpdateState.Downloading) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(Color(0x30FFFFFF))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(updateState.progress.coerceIn(0.03f, 1f))
                            .height(4.dp)
                            .clip(CircleShape)
                            .background(GlassColors.AppleBlue)
                    )
                }
            }
            CompactToggleRow(
                title = "Auto-Check Updates",
                checked = prefs.autoCheckUpdates,
                onToggle = onToggleAutoUpdates
            )
            if (updateState is UpdateState.NeedsPermission) {
                GlassActionButton(
                    label = "Allow Installs",
                    modifier = Modifier.fillMaxWidth(),
                    onClick = onOpenInstallPermission
                )
            }
            // Keep one persistent button at the same call site across all states so Compose
            // never destroys the currently focused node during Idle -> Checking -> Available.
            val primaryLabel = when (updateState) {
                is UpdateState.Available -> "Download & Install v${updateState.info.versionName}"
                is UpdateState.NeedsPermission -> "Retry Install"
                is UpdateState.Checking -> "Checking…"
                is UpdateState.Downloading -> "Downloading… ${(updateState.progress * 100).toInt()}%"
                else -> "Check for Updates"
            }
            val isPrimaryAction = updateState is UpdateState.Available
            val primaryClick: () -> Unit = when (updateState) {
                is UpdateState.Available,
                is UpdateState.NeedsPermission -> onInstallUpdate
                is UpdateState.Checking,
                is UpdateState.Downloading -> ({})
                else -> onCheckUpdates
            }
            GlassActionButton(
                label = primaryLabel,
                modifier = Modifier.fillMaxWidth(),
                primary = isPrimaryAction,
                onClick = primaryClick
            )
        }

        // Hidden Apps restore (only when non-empty)
        if (hiddenApps.isNotEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .liquidGlassSurface(RoundedCornerShape(20.dp), Color(0x18FFFFFF))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Hidden Apps (${hiddenApps.size})",
                    color = GlassColors.TextSecondary,
                    fontFamily = FontFamily.SansSerif,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    hiddenApps.forEach { app ->
                        Box(
                            modifier = Modifier
                                .tvGlassFocusable(
                                    cornerRadius = 999.dp,
                                    focusedScale = 1.04f,
                                    focusedBg = GlassColors.TileFocusedBg,
                                    unfocusedBg = Color(0x1EFFFFFF),
                                    showFocusSheen = false,
                                    onClick = { onUnhideApp(app) }
                                )
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = "Restore ${app.label}",
                                color = GlassColors.TextPrimary,
                                fontFamily = FontFamily.SansSerif,
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NowPlayingCard(
    mediaPlayingFlow: StateFlow<Boolean>,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit
) {
    val isPlaying by mediaPlayingFlow.collectAsStateWithLifecycle()
    if (!isPlaying) return

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .liquidGlassSurface(RoundedCornerShape(20.dp), Color(0x220A84FF))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.MusicNote,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = "Now Playing",
                color = Color.White,
                fontFamily = FontFamily.SansSerif,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .tvGlassFocusable(
                        isCircle = true,
                        focusedScale = 1.08f,
                        focusedBg = Color(0x40FFFFFF),
                        unfocusedBg = Color(0x22FFFFFF),
                        showFocusSheen = false,
                        onClick = onPrevious
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.SkipPrevious, contentDescription = "Previous", tint = Color.White, modifier = Modifier.size(16.dp))
            }
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .tvGlassFocusable(
                        isCircle = true,
                        focusedScale = 1.08f,
                        focusedBg = Color.White,
                        unfocusedBg = GlassColors.ActivePill,
                        showUnfocusedBorder = false,
                        showFocusSheen = false,
                        onClick = onPlayPause
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = "Play/Pause",
                    tint = GlassColors.TextOnLight,
                    modifier = Modifier.size(16.dp)
                )
            }
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .tvGlassFocusable(
                        isCircle = true,
                        focusedScale = 1.08f,
                        focusedBg = Color(0x40FFFFFF),
                        unfocusedBg = Color(0x22FFFFFF),
                        showFocusSheen = false,
                        onClick = onNext
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.SkipNext, contentDescription = "Next", tint = Color.White, modifier = Modifier.size(16.dp))
            }
        }
    }
}

@Composable
private fun VolumeControlCard(
    audioFlow: StateFlow<AudioState>,
    onAdjustVolume: (Int) -> Unit,
    onToggleMute: () -> Unit
) {
    val audio by audioFlow.collectAsStateWithLifecycle()
    val muteTint = if (audio.isMuted) GlassColors.AppleRed else Color.White
    val muteBg = if (audio.isMuted) GlassColors.AppleRed.copy(alpha = 0.25f) else Color(0x20FFFFFF)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .liquidGlassSurface(RoundedCornerShape(20.dp), Color(0x18FFFFFF))
            .padding(horizontal = 10.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Mute toggle circle
        Box(
            modifier = Modifier
                .size(34.dp)
                .tvGlassFocusable(
                    isCircle = true,
                    focusedScale = 1.08f,
                    focusedBg = if (audio.isMuted) GlassColors.AppleRed.copy(alpha = 0.45f) else GlassColors.TileFocusedBg,
                    unfocusedBg = muteBg,
                    showFocusSheen = false,
                    onClick = onToggleMute
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (audio.isMuted) Icons.AutoMirrored.Rounded.VolumeOff else Icons.AutoMirrored.Rounded.VolumeUp,
                contentDescription = if (audio.isMuted) "Unmute" else "Mute",
                tint = muteTint,
                modifier = Modifier.size(17.dp)
            )
        }

        // Decrement button
        Box(
            modifier = Modifier
                .size(28.dp)
                .tvGlassFocusable(
                    isCircle = true,
                    focusedScale = 1.08f,
                    focusedBg = GlassColors.TileFocusedBg,
                    unfocusedBg = Color(0x1AFFFFFF),
                    showFocusSheen = false,
                    onClick = { onAdjustVolume(-1) }
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Rounded.Remove, contentDescription = "Volume Down", tint = Color.White, modifier = Modifier.size(15.dp))
        }

        // Interactive D-pad Left/Right volume bar (OK toggles Mute)
        Box(
            modifier = Modifier
                .weight(1f)
                .height(34.dp)
                .tvGlassFocusable(
                    cornerRadius = 999.dp,
                    focusedScale = 1.03f,
                    focusedBg = Color(0x26FFFFFF),
                    unfocusedBg = Color(0x18FFFFFF),
                    showFocusSheen = false,
                    onClick = onToggleMute
                )
                .onPreviewKeyEvent { ev ->
                    if (ev.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                    when (ev.nativeKeyEvent.keyCode) {
                        KeyEvent.KEYCODE_DPAD_LEFT -> {
                            onAdjustVolume(-1)
                            true
                        }
                        KeyEvent.KEYCODE_DPAD_RIGHT -> {
                            onAdjustVolume(+1)
                            true
                        }
                        else -> false
                    }
                },
            contentAlignment = Alignment.CenterStart
        ) {
            val fraction = audio.fraction
            if (fraction > 0f) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(fraction.coerceIn(0.04f, 1f))
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(999.dp))
                        .background(GlassColors.ActivePill.copy(alpha = 0.88f))
                )
            }
            Text(
                text = if (audio.isMuted) "Muted" else "${audio.percent}%",
                color = if (audio.isMuted || fraction < 0.45f) GlassColors.TextPrimary else GlassColors.TextOnLight,
                style = TextStyle(
                    fontFamily = FontFamily.SansSerif,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    fontFeatureSettings = "tnum"
                ),
                modifier = Modifier
                    .align(Alignment.Center)
            )
        }

        // Increment button
        Box(
            modifier = Modifier
                .size(28.dp)
                .tvGlassFocusable(
                    isCircle = true,
                    focusedScale = 1.08f,
                    focusedBg = GlassColors.TileFocusedBg,
                    unfocusedBg = Color(0x1AFFFFFF),
                    showFocusSheen = false,
                    onClick = { onAdjustVolume(+1) }
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Rounded.Add, contentDescription = "Volume Up", tint = Color.White, modifier = Modifier.size(15.dp))
        }
    }
}

@Composable
private fun ControlSquircle(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    activeBlue: Boolean = false
) {
    val bg = if (activeBlue) GlassColors.AppleBlue.copy(alpha = 0.72f) else Color(0x20FFFFFF)
    val focusedBg = if (activeBlue) GlassColors.AppleBlue else GlassColors.TileFocusedBg

    Column(
        modifier = modifier
            .tvGlassFocusable(
                cornerRadius = 18.dp,
                focusedScale = 1.03f,
                focusedBg = focusedBg,
                unfocusedBg = bg,
                showFocusBorder = false,
                showFocusSheen = true,
                focusDurationMs = 110,
                onClick = onClick
            )
            .padding(horizontal = 13.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(19.dp)
        )
        Text(
            text = title,
            color = Color.White,
            fontFamily = FontFamily.SansSerif,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = subtitle,
            color = Color.White.copy(alpha = if (activeBlue) 0.88f else 0.65f),
            fontFamily = FontFamily.SansSerif,
            fontSize = 11.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun CompactToggleRow(
    title: String,
    checked: Boolean,
    onToggle: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .tvGlassFocusable(
                cornerRadius = 12.dp,
                focusedScale = 1.02f,
                focusedBg = Color(0x28FFFFFF),
                unfocusedBg = Color(0x14FFFFFF),
                showFocusBorder = false,
                showFocusSheen = false,
                focusDurationMs = 110,
                onClick = { onToggle(!checked) }
            )
            .padding(horizontal = 12.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = title,
            color = GlassColors.TextPrimary,
            fontFamily = FontFamily.SansSerif,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium
        )
        Box(
            modifier = Modifier
                .width(34.dp)
                .height(18.dp)
                .clip(CircleShape)
                .background(if (checked) GlassColors.AppleBlue else Color(0x38FFFFFF))
                .padding(2.dp),
            contentAlignment = if (checked) Alignment.CenterEnd else Alignment.CenterStart
        ) {
            Box(
                modifier = Modifier
                    .size(14.dp)
                    .clip(CircleShape)
                    .background(Color.White)
            )
        }
    }
}

@Composable
private fun GlassActionButton(
    label: String,
    modifier: Modifier = Modifier,
    primary: Boolean = false,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .tvGlassFocusable(
                cornerRadius = 12.dp,
                focusedScale = 1.02f,
                focusedBg = if (primary) Color.White else Color(0x32FFFFFF),
                unfocusedBg = if (primary) GlassColors.ActivePill else Color(0x1EFFFFFF),
                showUnfocusedBorder = !primary,
                showFocusBorder = false,
                showFocusSheen = false,
                focusDurationMs = 110,
                onClick = onClick
            )
            .padding(vertical = 8.dp, horizontal = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = if (primary) GlassColors.TextOnLight else GlassColors.TextPrimary,
            fontFamily = FontFamily.SansSerif,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

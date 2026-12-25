package com.cinemaglass.launcher.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DisplaySettings
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SettingsEthernet
import androidx.compose.material.icons.rounded.SettingsInputHdmi
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cinemaglass.launcher.model.DockStyle
import com.cinemaglass.launcher.model.LauncherPrefs
import com.cinemaglass.launcher.model.NetworkStatus
import com.cinemaglass.launcher.model.TvApp
import com.cinemaglass.launcher.model.TvInputItem
import com.cinemaglass.launcher.model.UpdateState
import com.cinemaglass.launcher.ui.theme.GlassColors
import com.cinemaglass.launcher.ui.theme.liquidGlassSurface
import com.cinemaglass.launcher.ui.theme.tvGlassFocusable

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun QuickSettingsDrawerPanel(
    prefs: LauncherPrefs,
    networkStatus: NetworkStatus,
    hdmiInputs: List<TvInputItem>,
    accessibilityEnabled: Boolean,
    hiddenApps: List<TvApp>,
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
            .clickable(enabled = false, onClick = {})
            .verticalScroll(rememberScrollState())
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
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
                        focusedScale = 1.08f,
                        focusedBg = GlassColors.TileFocusedBg,
                        unfocusedBg = Color(0x22FFFFFF),
                        showFocusSheen = false,
                        onClick = onClose
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Close, contentDescription = "Close", tint = GlassColors.TextPrimary, modifier = Modifier.size(16.dp))
            }
        }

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
                .padding(14.dp),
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
            when (updateState) {
                is UpdateState.Available -> {
                    GlassActionButton(
                        label = "Download & Install v${updateState.info.versionName}",
                        modifier = Modifier.fillMaxWidth(),
                        primary = true,
                        onClick = onInstallUpdate
                    )
                }
                is UpdateState.NeedsPermission -> {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        GlassActionButton("Allow Installs", Modifier.weight(1f), onClick = onOpenInstallPermission)
                        GlassActionButton("Retry Install", Modifier.weight(1f), onClick = onInstallUpdate)
                    }
                }
                is UpdateState.Checking, is UpdateState.Downloading -> Unit
                else -> {
                    GlassActionButton("Check for Updates", Modifier.fillMaxWidth(), onClick = onCheckUpdates)
                }
            }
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
                cornerRadius = 20.dp,
                focusedScale = 1.04f,
                focusedBg = focusedBg,
                unfocusedBg = bg,
                showFocusSheen = true,
                onClick = onClick
            )
            .padding(horizontal = 14.dp, vertical = 13.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(20.dp)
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
                showFocusSheen = false,
                onClick = { onToggle(!checked) }
            )
            .padding(horizontal = 12.dp, vertical = 8.dp),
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
                focusedScale = 1.03f,
                focusedBg = if (primary) Color.White else Color(0x32FFFFFF),
                unfocusedBg = if (primary) GlassColors.ActivePill else Color(0x1EFFFFFF),
                showUnfocusedBorder = !primary,
                showFocusSheen = false,
                onClick = onClick
            )
            .padding(vertical = 9.dp, horizontal = 8.dp),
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

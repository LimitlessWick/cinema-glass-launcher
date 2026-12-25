package com.cinemaglass.launcher.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Wifi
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cinemaglass.launcher.model.DockStyle
import com.cinemaglass.launcher.model.LauncherPrefs
import com.cinemaglass.launcher.model.TvApp
import com.cinemaglass.launcher.model.UpdateState
import com.cinemaglass.launcher.ui.theme.ChalkColors
import com.cinemaglass.launcher.ui.theme.ChalkFonts
import com.cinemaglass.launcher.ui.theme.ChalkUnderline
import com.cinemaglass.launcher.ui.theme.tvFastFocusable

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun QuickSettingsDrawerPanel(
    prefs: LauncherPrefs,
    accessibilityEnabled: Boolean,
    hiddenApps: List<TvApp>,
    currentVersionName: String,
    updateState: UpdateState,
    onClose: () -> Unit,
    onWifi: () -> Unit,
    onBluetooth: () -> Unit,
    onDisplay: () -> Unit,
    onAllSettings: () -> Unit,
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
    val shape = RoundedCornerShape(22.dp)

    Column(
        modifier = modifier
            .width(380.dp)
            .fillMaxHeight()
            .padding(top = 18.dp, bottom = 18.dp, end = 18.dp)
            .clip(shape)
            .background(ChalkColors.PanelSolid, shape)
            .border(1.dp, ChalkColors.Border, shape)
            .clickable(enabled = false, onClick = {})
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = "Quick Settings",
                    color = ChalkColors.Chalk,
                    fontFamily = ChalkFonts.Title,
                    fontSize = 26.sp,
                    lineHeight = 28.sp
                )
                ChalkUnderline(width = 56.dp, height = 2.5.dp)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "ChalkTV v$currentVersionName",
                    color = ChalkColors.ChalkMuted,
                    fontFamily = ChalkFonts.Body,
                    fontSize = 11.sp
                )
            }
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .focusRequester(closeFocus)
                    .tvFastFocusable(
                        isCircle = true,
                        focusedScale = 1.08f,
                        focusedBg = Color(0x30E6ECFB),
                        unfocusedBg = ChalkColors.TileBg,
                        onClick = onClose
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Close, contentDescription = "Close", tint = ChalkColors.Chalk, modifier = Modifier.size(18.dp))
            }
        }

        // TV Controls
        DrawerSection("TV CONTROLS") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                QuickActionTile("Wi-Fi", Icons.Rounded.Wifi, onWifi, Modifier.weight(1f))
                QuickActionTile("Bluetooth", Icons.Rounded.Bluetooth, onBluetooth, Modifier.weight(1f))
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                QuickActionTile("Picture", Icons.Rounded.DisplaySettings, onDisplay, Modifier.weight(1f))
                QuickActionTile("All Settings", Icons.Rounded.Settings, onAllSettings, Modifier.weight(1f))
            }
        }

        // Dock & Clock
        DrawerSection("DOCK & CLOCK") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val activeStyle = DockStyle.fromId(prefs.dockStyle)
                DockStyle.entries.forEach { style ->
                    DrawerChip(
                        label = style.label,
                        selected = style == activeStyle,
                        onClick = { onSelectDockStyle(style) }
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            DrawerToggleRow("24-Hour Clock", "Show 20:45 instead of 8:45 PM", prefs.use24HourClock, onToggle24h)
        }

        // App Updates (OTA)
        DrawerSection("APP UPDATES") {
            val statusText = when (updateState) {
                is UpdateState.Idle -> "Installed: v$currentVersionName"
                is UpdateState.Checking -> "Checking for updates…"
                is UpdateState.UpToDate -> "Up to date (v$currentVersionName)"
                is UpdateState.Available -> "v${updateState.info.versionName} available"
                is UpdateState.Downloading -> "Downloading v${updateState.info.versionName}… ${(updateState.progress * 100).toInt()}%"
                is UpdateState.NeedsPermission -> "Allow unknown-app installs to finish v${updateState.info.versionName}"
                is UpdateState.Error -> "Error: ${updateState.message}"
            }
            Text(
                text = statusText,
                color = when (updateState) {
                    is UpdateState.Available -> ChalkColors.Accent
                    is UpdateState.Error -> ChalkColors.Danger
                    else -> ChalkColors.Chalk
                },
                fontFamily = ChalkFonts.Body,
                fontSize = 13.sp
            )
            if (updateState is UpdateState.Available && updateState.info.notes.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = updateState.info.notes,
                    color = ChalkColors.ChalkMuted,
                    fontFamily = ChalkFonts.Body,
                    fontSize = 11.sp,
                    lineHeight = 15.sp
                )
            }
            if (updateState is UpdateState.Downloading) {
                Spacer(modifier = Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(CircleShape)
                        .background(Color(0x33E6ECFB))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(updateState.progress.coerceIn(0.03f, 1f))
                            .height(5.dp)
                            .clip(CircleShape)
                            .background(ChalkColors.Accent)
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            DrawerToggleRow(
                "Auto-Check Updates",
                "Check on launch and every 6 hours",
                prefs.autoCheckUpdates,
                onToggleAutoUpdates
            )
            Spacer(modifier = Modifier.height(8.dp))
            when (updateState) {
                is UpdateState.Available -> {
                    DrawerButton("Download & Install v${updateState.info.versionName}", Modifier.fillMaxWidth(), highlight = true, onClick = onInstallUpdate)
                }
                is UpdateState.NeedsPermission -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        DrawerButton("Allow Installs", Modifier.weight(1f), onClick = onOpenInstallPermission)
                        DrawerButton("Retry Install", Modifier.weight(1f), onClick = onInstallUpdate)
                    }
                }
                is UpdateState.Checking, is UpdateState.Downloading -> Unit
                else -> {
                    DrawerButton("Check for Updates", Modifier.fillMaxWidth(), onClick = onCheckUpdates)
                }
            }
        }

        // Home Button Override
        DrawerSection("HOME BUTTON OVERRIDE") {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(
                            if (accessibilityEnabled && prefs.homeOverrideEnabled) Color(0xFF4ADE80)
                            else ChalkColors.Accent
                        )
                )
                Text(
                    text = when {
                        accessibilityEnabled && prefs.homeOverrideEnabled -> "Override Active"
                        accessibilityEnabled && !prefs.homeOverrideEnabled -> "Override Paused"
                        else -> "Accessibility Not Enabled"
                    },
                    color = ChalkColors.Chalk,
                    fontFamily = ChalkFonts.Body,
                    fontSize = 12.sp
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            DrawerToggleRow(
                "Intercept Home Key",
                "Redirect remote Home button to ChalkTV",
                prefs.homeOverrideEnabled,
                onToggleHomeOverride
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DrawerButton("Accessibility", Modifier.weight(1f), onClick = onOpenAccessibility)
                DrawerButton("Stock Google TV", Modifier.weight(1f), onClick = onOpenStockGoogleTv)
            }
        }

        // Hidden Apps restore
        if (hiddenApps.isNotEmpty()) {
            DrawerSection("HIDDEN APPS (${hiddenApps.size})") {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    hiddenApps.forEach { app ->
                        DrawerChip(
                            label = "Restore ${app.label}",
                            selected = false,
                            onClick = { onUnhideApp(app) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DrawerSection(title: String, content: @Composable () -> Unit) {
    Column {
        Text(
            text = title,
            color = ChalkColors.ChalkMuted,
            fontFamily = ChalkFonts.Body,
            fontSize = 11.sp,
            letterSpacing = 1.2.sp
        )
        Spacer(modifier = Modifier.height(8.dp))
        content()
    }
}

@Composable
private fun QuickActionTile(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .tvFastFocusable(
                cornerRadius = 12.dp,
                focusedScale = 1.04f,
                focusedBg = Color(0x28E6ECFB),
                unfocusedBg = ChalkColors.TileBg,
                onClick = onClick
            )
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(icon, contentDescription = null, tint = ChalkColors.Chalk, modifier = Modifier.size(16.dp))
        Text(label, color = ChalkColors.Chalk, fontFamily = ChalkFonts.Body, fontSize = 13.sp)
    }
}

@Composable
private fun DrawerChip(label: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .tvFastFocusable(
                cornerRadius = 999.dp,
                focusedScale = 1.04f,
                focusedBg = if (selected) ChalkColors.Chalk else Color(0x28E6ECFB),
                unfocusedBg = if (selected) ChalkColors.Chalk else ChalkColors.TileBg,
                unfocusedBorder = if (selected) Color.Transparent else ChalkColors.Border,
                focusedBorder = ChalkColors.Accent,
                onClick = onClick
            )
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Text(
            text = label,
            color = if (selected) ChalkColors.Bg else ChalkColors.Chalk,
            fontFamily = ChalkFonts.Body,
            fontSize = 12.sp
        )
    }
}

@Composable
private fun DrawerToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onToggle: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .tvFastFocusable(
                cornerRadius = 12.dp,
                focusedScale = 1.02f,
                focusedBg = Color(0x22E6ECFB),
                unfocusedBg = ChalkColors.TileBg,
                onClick = { onToggle(!checked) }
            )
            .padding(horizontal = 12.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
            Text(title, color = ChalkColors.Chalk, fontFamily = ChalkFonts.Body, fontSize = 13.sp)
            Text(subtitle, color = ChalkColors.ChalkMuted, fontFamily = ChalkFonts.Body, fontSize = 10.sp)
        }
        Box(
            modifier = Modifier
                .width(34.dp)
                .height(18.dp)
                .clip(CircleShape)
                .background(if (checked) ChalkColors.Accent else Color(0x33E6ECFB))
                .padding(2.dp),
            contentAlignment = if (checked) Alignment.CenterEnd else Alignment.CenterStart
        ) {
            Box(
                modifier = Modifier
                    .size(14.dp)
                    .clip(CircleShape)
                    .background(if (checked) ChalkColors.Bg else ChalkColors.Chalk)
            )
        }
    }
}

@Composable
private fun DrawerButton(
    label: String,
    modifier: Modifier = Modifier,
    highlight: Boolean = false,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .tvFastFocusable(
                cornerRadius = 12.dp,
                focusedScale = 1.03f,
                focusedBg = if (highlight) ChalkColors.Chalk else Color(0x30E6ECFB),
                unfocusedBg = if (highlight) ChalkColors.Accent else ChalkColors.TileBg,
                unfocusedBorder = if (highlight) Color.Transparent else ChalkColors.Border,
                focusedBorder = if (highlight) ChalkColors.Accent else ChalkColors.Accent,
                onClick = onClick
            )
            .padding(vertical = 9.dp, horizontal = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = if (highlight) ChalkColors.Bg else ChalkColors.Chalk,
            fontFamily = ChalkFonts.Body,
            fontSize = 12.sp
        )
    }
}

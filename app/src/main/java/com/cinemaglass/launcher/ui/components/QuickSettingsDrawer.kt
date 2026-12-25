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
import androidx.compose.material.icons.automirrored.rounded.Input
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DisplaySettings
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cinemaglass.launcher.model.BackdropTheme
import com.cinemaglass.launcher.model.DockStyle
import com.cinemaglass.launcher.model.LauncherPrefs
import com.cinemaglass.launcher.model.TvApp
import com.cinemaglass.launcher.model.TvInputItem
import com.cinemaglass.launcher.model.UpdateState
import com.cinemaglass.launcher.ui.theme.CinemaColors
import com.cinemaglass.launcher.ui.theme.tvGlassFocusable

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun QuickSettingsDrawer(
    prefs: LauncherPrefs,
    accessibilityEnabled: Boolean,
    hdmiInputs: List<TvInputItem>,
    hiddenApps: List<TvApp>,
    currentVersionName: String,
    updateState: UpdateState,
    onClose: () -> Unit,
    onWifi: () -> Unit,
    onBluetooth: () -> Unit,
    onDisplay: () -> Unit,
    onAllSettings: () -> Unit,
    onLaunchInput: (TvInputItem) -> Unit,
    onSelectTheme: (String) -> Unit,
    onSelectDockStyle: (DockStyle) -> Unit,
    onToggleAdaptiveTint: (Boolean) -> Unit,
    onToggle24h: (Boolean) -> Unit,
    onToggleWordmark: (Boolean) -> Unit,
    onToggleHomeOverride: (Boolean) -> Unit,
    onOpenAccessibility: () -> Unit,
    onOpenStockGoogleTv: () -> Unit,
    onStartAmbient: () -> Unit,
    onSelectAmbientTimeout: (Int) -> Unit,
    onOpenScreensaverSettings: () -> Unit,
    onToggleAutoUpdates: (Boolean) -> Unit,
    onCheckUpdates: () -> Unit,
    onInstallUpdate: () -> Unit,
    onOpenInstallPermission: () -> Unit,
    onUnhideApp: (TvApp) -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {
        // Scrim click dismisses drawer
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0x80040508))
                .clickable(onClick = onClose)
        )

        Column(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .width(388.dp)
                .fillMaxHeight()
                .background(CinemaColors.FrostedDrawer)
                .border(1.dp, CinemaColors.Hairline)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 22.dp),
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
                        color = CinemaColors.Ivory,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Cinema Glass v$currentVersionName  ·  Hisense QD6",
                        color = CinemaColors.IvoryMuted,
                        fontSize = 11.sp
                    )
                }
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .tvGlassFocusable(
                            shape = CircleShape,
                            focusedBg = Color(0x38FFFFFF),
                            unfocusedBg = Color(0x1CFFFFFF),
                            onClick = onClose
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close", tint = CinemaColors.Ivory, modifier = Modifier.size(18.dp))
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

            // Dynamic HDMI Inputs (when reported by TvInputManager)
            if (hdmiInputs.isNotEmpty()) {
                DrawerSection("INPUTS") {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        hdmiInputs.forEach { input ->
                            Row(
                                modifier = Modifier
                                    .tvGlassFocusable(
                                        shape = RoundedCornerShape(12.dp),
                                        focusedBg = Color(0x2EFFFFFF),
                                        unfocusedBg = Color(0x14FFFFFF),
                                        onClick = { onLaunchInput(input) }
                                    )
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.Input, contentDescription = null, tint = CinemaColors.IvoryMuted, modifier = Modifier.size(14.dp))
                                Text(
                                    text = "${input.typeLabel} · ${input.label}",
                                    color = CinemaColors.Ivory,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }
            }

            // Appearance, Dock Style & Backdrop Themes
            DrawerSection("BACKDROP & APPEARANCE") {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    BackdropTheme.ALL.forEach { theme ->
                        DrawerChip(
                            label = theme.name,
                            selected = theme.id == prefs.backdropThemeId,
                            onClick = { onSelectTheme(theme.id) }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "DOCK STYLE",
                    color = CinemaColors.Ivory.copy(alpha = 0.48f),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 1.2.sp
                )
                Spacer(modifier = Modifier.height(6.dp))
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
                Spacer(modifier = Modifier.height(10.dp))
                DrawerToggleRow("Adaptive App Tint", "Glow subtly with focused app", prefs.adaptiveAppTint, onToggleAdaptiveTint)
                Spacer(modifier = Modifier.height(6.dp))
                DrawerToggleRow("24-Hour Clock", "Show 20:45 instead of 8:45 PM", prefs.use24HourClock, onToggle24h)
                Spacer(modifier = Modifier.height(6.dp))
                DrawerToggleRow("Top Bar Wordmark", "Show Cinema Glass label", prefs.showBrandWordmark, onToggleWordmark)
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
                        is UpdateState.Available -> CinemaColors.WarmAmber
                        is UpdateState.Error -> Color(0xFFE57373)
                        else -> CinemaColors.Ivory.copy(alpha = 0.85f)
                    },
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
                if (updateState is UpdateState.Available && updateState.info.notes.isNotBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = updateState.info.notes,
                        color = CinemaColors.IvoryMuted.copy(alpha = 0.82f),
                        fontSize = 11.sp,
                        lineHeight = 15.sp
                    )
                }
                if (updateState is UpdateState.Downloading) {
                    Spacer(modifier = Modifier.height(8.dp))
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
                                .background(CinemaColors.WarmAmber)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                DrawerToggleRow(
                    "Auto-Check Updates",
                    "Check GitHub on launch and every 6 hours",
                    prefs.autoCheckUpdates,
                    onToggleAutoUpdates
                )
                Spacer(modifier = Modifier.height(8.dp))
                when (updateState) {
                    is UpdateState.Available -> {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            DrawerButton("Download & Install v${updateState.info.versionName}", Modifier.weight(1f), onInstallUpdate)
                        }
                    }
                    is UpdateState.NeedsPermission -> {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            DrawerButton("Allow Installs", Modifier.weight(1f), onOpenInstallPermission)
                            DrawerButton("Retry Install", Modifier.weight(1f), onInstallUpdate)
                        }
                    }
                    is UpdateState.Checking, is UpdateState.Downloading -> {
                        // Disable duplicate action while active
                    }
                    else -> {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            DrawerButton("Check for Updates", Modifier.weight(1f), onCheckUpdates)
                        }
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
                            .background(if (accessibilityEnabled && prefs.homeOverrideEnabled) Color(0xFF4ADE80) else CinemaColors.WarmAmber)
                    )
                    Text(
                        text = when {
                            accessibilityEnabled && prefs.homeOverrideEnabled -> "Accessibility Override Active"
                            accessibilityEnabled && !prefs.homeOverrideEnabled -> "Accessibility Service Paused"
                            else -> "Accessibility Service Not Enabled"
                        },
                        color = CinemaColors.Ivory,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                DrawerToggleRow(
                    "Intercept Home Key",
                    "Redirect remote Home button to Cinema Glass",
                    prefs.homeOverrideEnabled,
                    onToggleHomeOverride
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    DrawerButton("Accessibility", Modifier.weight(1f), onOpenAccessibility)
                    DrawerButton("Stock Google TV", Modifier.weight(1f), onOpenStockGoogleTv)
                }
            }

            // Ambient Mode
            DrawerSection("AMBIENT MODE") {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(0 to "Off", 2 to "2m", 5 to "5m", 10 to "10m", 15 to "15m").forEach { (mins, label) ->
                        DrawerChip(
                            label = label,
                            selected = prefs.ambientTimeoutMinutes == mins,
                            onClick = { onSelectAmbientTimeout(mins) }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    DrawerButton("Start Ambient Now", Modifier.weight(1f), onStartAmbient)
                    DrawerButton("System Dream", Modifier.weight(1f), onOpenScreensaverSettings)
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
}

@Composable
private fun DrawerSection(title: String, content: @Composable () -> Unit) {
    Column {
        Text(
            text = title,
            color = CinemaColors.Ivory.copy(alpha = 0.54f),
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 1.4.sp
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
            .tvGlassFocusable(
                shape = RoundedCornerShape(12.dp),
                focusedScale = 1.04f,
                focusedBg = Color(0x30FFFFFF),
                unfocusedBg = Color(0x16FFFFFF),
                onClick = onClick
            )
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(icon, contentDescription = null, tint = CinemaColors.Ivory, modifier = Modifier.size(16.dp))
        Text(label, color = CinemaColors.Ivory, fontSize = 12.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun DrawerChip(label: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .tvGlassFocusable(
                shape = RoundedCornerShape(999.dp),
                focusedScale = 1.05f,
                focusedBg = if (selected) CinemaColors.Ivory else Color(0x36FFFFFF),
                unfocusedBg = if (selected) CinemaColors.Ivory else Color(0x18FFFFFF),
                unfocusedBorder = if (selected) CinemaColors.Ivory else CinemaColors.Hairline,
                onClick = onClick
            )
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Text(
            text = label,
            color = if (selected) CinemaColors.Obsidian else CinemaColors.Ivory.copy(alpha = 0.88f),
            fontSize = 11.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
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
            .tvGlassFocusable(
                shape = RoundedCornerShape(12.dp),
                focusedScale = 1.02f,
                focusedBg = Color(0x28FFFFFF),
                unfocusedBg = Color(0x12FFFFFF),
                onClick = { onToggle(!checked) }
            )
            .padding(horizontal = 12.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
            Text(title, color = CinemaColors.Ivory, fontSize = 12.sp, fontWeight = FontWeight.Medium)
            Text(subtitle, color = CinemaColors.IvoryMuted.copy(alpha = 0.72f), fontSize = 10.sp)
        }
        Box(
            modifier = Modifier
                .width(34.dp)
                .height(18.dp)
                .clip(CircleShape)
                .background(if (checked) CinemaColors.Ivory else Color(0x30FFFFFF))
                .padding(2.dp),
            contentAlignment = if (checked) Alignment.CenterEnd else Alignment.CenterStart
        ) {
            Box(
                modifier = Modifier
                    .size(14.dp)
                    .clip(CircleShape)
                    .background(if (checked) CinemaColors.Obsidian else CinemaColors.IvoryMuted)
            )
        }
    }
}

@Composable
private fun DrawerButton(label: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Box(
        modifier = modifier
            .tvGlassFocusable(
                shape = RoundedCornerShape(12.dp),
                focusedScale = 1.04f,
                focusedBg = Color(0x34FFFFFF),
                unfocusedBg = Color(0x1AFFFFFF),
                onClick = onClick
            )
            .padding(vertical = 9.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(label, color = CinemaColors.Ivory, fontSize = 12.sp, fontWeight = FontWeight.Medium)
    }
}

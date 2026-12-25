package com.cinemaglass.launcher.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.offset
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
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
import com.cinemaglass.launcher.ui.theme.CHALK_THEMES
import com.cinemaglass.launcher.ui.theme.ChalkFonts
import com.cinemaglass.launcher.ui.theme.ChalkThemeGroup
import com.cinemaglass.launcher.ui.theme.ChalkThemeSpec
import com.cinemaglass.launcher.ui.theme.ChalkUnderline
import com.cinemaglass.launcher.ui.theme.LocalChalkPalette
import com.cinemaglass.launcher.ui.theme.dashedChalkBorder
import com.cinemaglass.launcher.ui.theme.tvChalkFocusable

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun QuickSettingsDrawerPanel(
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
    onSelectChalkTheme: (String) -> Unit,
    onToggleOledBlack: (Boolean) -> Unit,
    onSelectBackdropTheme: (String) -> Unit,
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
    onUnhideApp: (TvApp) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalChalkPalette.current
    val closeFocus = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        runCatching { closeFocus.requestFocus() }
    }

    Column(
        modifier = modifier
            .width(420.dp)
            .fillMaxHeight()
            .padding(top = 18.dp, bottom = 18.dp, end = 18.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(palette.panel.copy(alpha = if (palette.isLight) 0.96f else 0.94f))
            .dashedChalkBorder(
                color = palette.border,
                cornerRadius = 24.dp,
                strokeWidth = 1.5.dp
            )
            .clickable(enabled = false, onClick = {})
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
                    color = palette.chalk,
                    fontFamily = ChalkFonts.Title,
                    fontSize = 28.sp,
                    lineHeight = 30.sp
                )
                ChalkUnderline(color = palette.yellow, width = 62.dp, height = 2.5.dp)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "ChalkTV v$currentVersionName  ·  Hisense QD6",
                    color = palette.chalkMuted,
                    fontFamily = ChalkFonts.Body,
                    fontSize = 11.sp
                )
            }
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .focusRequester(closeFocus)
                    .tvChalkFocusable(
                        isCircle = true,
                        focusedScale = 1.1f,
                        focusedLiftDp = 1.dp,
                        focusedBg = palette.chalk.copy(alpha = 0.22f),
                        unfocusedBg = palette.chalk.copy(alpha = 0.10f),
                        onClick = onClose
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Close, contentDescription = "Close", tint = palette.chalk, modifier = Modifier.size(18.dp))
            }
        }

        // All 16 Authentic Chalked Themes + OLED Black
        DrawerSection("CHALKED THEMES (16)") {
            DrawerToggleRow(
                title = "OLED True Black",
                subtitle = "Pure #000000 canvas on dark themes",
                checked = prefs.oledBlack,
                onToggle = onToggleOledBlack
            )
            Spacer(modifier = Modifier.height(10.dp))
            ChalkThemeGroup.entries.forEach { group ->
                val groupThemes = CHALK_THEMES.filter { it.group == group }
                if (groupThemes.isNotEmpty()) {
                    Text(
                        text = group.label.uppercase(),
                        color = palette.chalkMuted.copy(alpha = 0.72f),
                        fontFamily = ChalkFonts.Body,
                        fontSize = 10.sp,
                        letterSpacing = 1.1.sp
                    )
                    Spacer(modifier = Modifier.height(5.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(7.dp),
                        verticalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        groupThemes.forEach { spec ->
                            ThemeSwatchChip(
                                spec = spec,
                                selected = spec.id == prefs.chalkThemeId,
                                onClick = { onSelectChalkTheme(spec.id) }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }

        // Backdrop Scene & Dock Style
        DrawerSection("BACKDROP & DOCK") {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                BackdropTheme.ALL.forEach { theme ->
                    DrawerChip(
                        label = theme.name,
                        selected = theme.id == prefs.backdropThemeId,
                        onClick = { onSelectBackdropTheme(theme.id) }
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "DOCK STYLE",
                color = palette.chalkMuted.copy(alpha = 0.72f),
                fontFamily = ChalkFonts.Body,
                fontSize = 10.sp,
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
            DrawerToggleRow("Adaptive App Tint", "Subtle radial glow matching focused app", prefs.adaptiveAppTint, onToggleAdaptiveTint)
            Spacer(modifier = Modifier.height(6.dp))
            DrawerToggleRow("24-Hour Clock", "Show 20:45 instead of 8:45 PM", prefs.use24HourClock, onToggle24h)
            Spacer(modifier = Modifier.height(6.dp))
            DrawerToggleRow("Top Bar Wordmark", "Show ChalkTV title in top bar", prefs.showBrandWordmark, onToggleWordmark)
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

        // Dynamic HDMI Inputs
        if (hdmiInputs.isNotEmpty()) {
            DrawerSection("INPUTS") {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    hdmiInputs.forEach { input ->
                        Row(
                            modifier = Modifier
                                .tvChalkFocusable(
                                    cornerRadius = 12.dp,
                                    focusedScale = 1.05f,
                                    focusedBg = palette.chalk.copy(alpha = 0.16f),
                                    unfocusedBg = palette.bg.copy(alpha = 0.55f),
                                    onClick = { onLaunchInput(input) }
                                )
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.Input, contentDescription = null, tint = palette.blue, modifier = Modifier.size(14.dp))
                            Text(
                                text = "${input.typeLabel} · ${input.label}",
                                color = palette.chalk,
                                fontFamily = ChalkFonts.Body,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }
        }

        // App Updates (OTA)
        DrawerSection("APP UPDATES (OTA)") {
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
                    is UpdateState.Available -> palette.yellow
                    is UpdateState.Error -> palette.pink
                    else -> palette.chalk
                },
                fontFamily = ChalkFonts.Body,
                fontSize = 13.sp
            )
            if (updateState is UpdateState.Available && updateState.info.notes.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = updateState.info.notes,
                    color = palette.chalkMuted,
                    fontFamily = ChalkFonts.Body,
                    fontSize = 11.sp,
                    lineHeight = 15.sp
                )
            }
            if (updateState is UpdateState.Downloading) {
                val animatedProgress by animateFloatAsState(
                    targetValue = updateState.progress.coerceIn(0.03f, 1f),
                    animationSpec = tween(220, easing = FastOutSlowInEasing),
                    label = "otaProgress"
                )
                Spacer(modifier = Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(CircleShape)
                        .background(palette.chalk.copy(alpha = 0.22f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(animatedProgress)
                            .height(5.dp)
                            .clip(CircleShape)
                            .background(palette.yellow)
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
                        DrawerButton("Download & Install v${updateState.info.versionName}", Modifier.weight(1f), highlight = true, onClick = onInstallUpdate)
                    }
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
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        DrawerButton("Check for Updates", Modifier.weight(1f), onClick = onCheckUpdates)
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
                        .background(
                            if (accessibilityEnabled && prefs.homeOverrideEnabled) Color(0xFF4ADE80)
                            else palette.yellow
                        )
                )
                Text(
                    text = when {
                        accessibilityEnabled && prefs.homeOverrideEnabled -> "Accessibility Override Active"
                        accessibilityEnabled && !prefs.homeOverrideEnabled -> "Accessibility Service Paused"
                        else -> "Accessibility Service Not Enabled"
                    },
                    color = palette.chalk,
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
                DrawerButton("Start Ambient Now", Modifier.weight(1f), onClick = onStartAmbient)
                DrawerButton("System Dream", Modifier.weight(1f), onClick = onOpenScreensaverSettings)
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
    val palette = LocalChalkPalette.current
    Column {
        Text(
            text = title,
            color = palette.chalkMuted,
            fontFamily = ChalkFonts.Body,
            fontSize = 11.sp,
            fontWeight = FontWeight.Normal,
            letterSpacing = 1.3.sp
        )
        Spacer(modifier = Modifier.height(8.dp))
        content()
    }
}

@Composable
private fun ThemeSwatchChip(
    spec: ChalkThemeSpec,
    selected: Boolean,
    onClick: () -> Unit
) {
    val palette = LocalChalkPalette.current
    Row(
        modifier = Modifier
            .tvChalkFocusable(
                cornerRadius = 999.dp,
                focusedScale = 1.06f,
                focusedLiftDp = 1.dp,
                focusedBg = if (selected) palette.chalk else palette.chalk.copy(alpha = 0.16f),
                unfocusedBg = if (selected) palette.chalk else palette.bg.copy(alpha = 0.55f),
                unfocusedBorder = if (selected) palette.chalk else palette.border,
                focusedBorder = palette.yellow,
                dashed = !selected,
                onClick = onClick
            )
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(12.dp)
                .clip(CircleShape)
                .background(Color(spec.bgHex))
                .border(1.5.dp, Color(spec.yellowHex), CircleShape)
        )
        Text(
            text = spec.name,
            color = if (selected) palette.bg else palette.chalk,
            fontFamily = ChalkFonts.Body,
            fontSize = 11.sp
        )
    }
}

@Composable
private fun QuickActionTile(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalChalkPalette.current
    Row(
        modifier = modifier
            .tvChalkFocusable(
                cornerRadius = 12.dp,
                focusedScale = 1.04f,
                focusedLiftDp = 1.dp,
                focusedBg = palette.chalk.copy(alpha = 0.16f),
                unfocusedBg = palette.bg.copy(alpha = 0.55f),
                onClick = onClick
            )
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(icon, contentDescription = null, tint = palette.chalk, modifier = Modifier.size(16.dp))
        Text(label, color = palette.chalk, fontFamily = ChalkFonts.Body, fontSize = 13.sp)
    }
}

@Composable
private fun DrawerChip(label: String, selected: Boolean, onClick: () -> Unit) {
    val palette = LocalChalkPalette.current
    Box(
        modifier = Modifier
            .tvChalkFocusable(
                cornerRadius = 999.dp,
                focusedScale = 1.06f,
                focusedLiftDp = 1.dp,
                focusedBg = if (selected) palette.chalk else palette.chalk.copy(alpha = 0.16f),
                unfocusedBg = if (selected) palette.chalk else palette.bg.copy(alpha = 0.55f),
                unfocusedBorder = if (selected) palette.chalk else palette.border,
                focusedBorder = palette.yellow,
                dashed = !selected,
                onClick = onClick
            )
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Text(
            text = label,
            color = if (selected) palette.bg else palette.chalk,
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
    val palette = LocalChalkPalette.current
    val trackColor by animateColorAsState(
        targetValue = if (checked) palette.yellow else palette.chalk.copy(alpha = 0.24f),
        animationSpec = tween(220, easing = FastOutSlowInEasing),
        label = "toggleTrack"
    )
    val knobOffset by animateDpAsState(
        targetValue = if (checked) 16.dp else 0.dp,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 420f),
        label = "toggleKnob"
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .tvChalkFocusable(
                cornerRadius = 12.dp,
                focusedScale = 1.02f,
                focusedLiftDp = 1.dp,
                focusedBg = palette.chalk.copy(alpha = 0.12f),
                unfocusedBg = palette.bg.copy(alpha = 0.45f),
                onClick = { onToggle(!checked) }
            )
            .padding(horizontal = 12.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
            Text(title, color = palette.chalk, fontFamily = ChalkFonts.Body, fontSize = 13.sp)
            Text(subtitle, color = palette.chalkMuted, fontFamily = ChalkFonts.Body, fontSize = 10.sp)
        }
        Box(
            modifier = Modifier
                .width(36.dp)
                .height(20.dp)
                .clip(CircleShape)
                .background(trackColor)
                .padding(3.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Box(
                modifier = Modifier
                    .offset(x = knobOffset)
                    .size(14.dp)
                    .clip(CircleShape)
                    .background(palette.bg)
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
    val palette = LocalChalkPalette.current
    Box(
        modifier = modifier
            .tvChalkFocusable(
                cornerRadius = 12.dp,
                focusedScale = 1.04f,
                focusedLiftDp = 1.dp,
                focusedBg = if (highlight) palette.yellow else palette.chalk.copy(alpha = 0.22f),
                unfocusedBg = if (highlight) palette.yellow.copy(alpha = 0.88f) else palette.bg.copy(alpha = 0.55f),
                unfocusedBorder = if (highlight) Color.Transparent else palette.border,
                dashed = !highlight,
                onClick = onClick
            )
            .padding(vertical = 9.dp, horizontal = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = if (highlight) palette.bg else palette.chalk,
            fontFamily = ChalkFonts.Body,
            fontSize = 12.sp
        )
    }
}

package com.cinemaglass.launcher.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Input
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.DisplaySettings
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SettingsInputHdmi
import androidx.compose.material.icons.rounded.Tv
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cinemaglass.launcher.model.TvInputItem
import com.cinemaglass.launcher.ui.theme.ChalkBadge
import com.cinemaglass.launcher.ui.theme.ChalkFonts
import com.cinemaglass.launcher.ui.theme.ChalkUnderline
import com.cinemaglass.launcher.ui.theme.LocalChalkPalette
import com.cinemaglass.launcher.ui.theme.dashedChalkBorder
import com.cinemaglass.launcher.ui.theme.tvChalkFocusable

@Composable
fun InputsView(
    inputs: List<TvInputItem>,
    onLaunchInput: (TvInputItem) -> Unit,
    onOpenDisplay: () -> Unit,
    onOpenBluetooth: () -> Unit,
    onOpenWifi: () -> Unit,
    onOpenTvSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalChalkPalette.current
    Column(
        modifier = modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(24.dp))
            .background(palette.panel.copy(alpha = if (palette.isLight) 0.90f else 0.84f))
            .dashedChalkBorder(
                color = palette.border,
                cornerRadius = 24.dp,
                strokeWidth = 1.5.dp
            )
            .padding(horizontal = 26.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Inputs & TV",
                    color = palette.chalk,
                    fontFamily = ChalkFonts.Title,
                    fontSize = 30.sp,
                    lineHeight = 32.sp
                )
                ChalkBadge(text = "HISENSE 75\" QD6", accentColor = palette.blue)
            }
            Spacer(modifier = Modifier.height(3.dp))
            ChalkUnderline(color = palette.yellow, width = 62.dp, height = 2.5.dp)
            Spacer(modifier = Modifier.height(16.dp))

            if (inputs.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .clip(RoundedCornerShape(18.dp))
                        .background(palette.bg.copy(alpha = 0.45f))
                        .dashedChalkBorder(
                            color = palette.border.copy(alpha = 0.7f),
                            cornerRadius = 18.dp,
                            strokeWidth = 1.dp
                        )
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Rounded.SettingsInputHdmi,
                            contentDescription = null,
                            tint = palette.chalkMuted,
                            modifier = Modifier.size(38.dp)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "No passthrough HDMI or AV inputs reported",
                            color = palette.chalk,
                            fontFamily = ChalkFonts.Title,
                            fontSize = 22.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Connect a device or switch sources via your Hisense Input key or TV Settings below.",
                            color = palette.chalkMuted,
                            fontFamily = ChalkFonts.Body,
                            fontSize = 13.sp
                        )
                    }
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(4),
                    contentPadding = PaddingValues(top = 4.dp, bottom = 12.dp, start = 2.dp, end = 2.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(inputs, key = { it.id }) { input ->
                        val accent = when (input.typeLabel) {
                            "HDMI" -> palette.blue
                            "AV" -> palette.yellow
                            "TUNER" -> palette.pink
                            else -> palette.chalk
                        }
                        val icon = when (input.typeLabel) {
                            "HDMI" -> Icons.Rounded.SettingsInputHdmi
                            "TUNER" -> Icons.Rounded.Tv
                            else -> Icons.AutoMirrored.Rounded.Input
                        }
                        Column(
                            modifier = Modifier
                                .animateItem()
                                .fillMaxWidth()
                                .tvChalkFocusable(
                                    cornerRadius = 16.dp,
                                    focusedScale = 1.05f,
                                    focusedLiftDp = 3.dp,
                                    focusedBg = palette.chalk.copy(alpha = 0.14f),
                                    unfocusedBg = palette.bg.copy(alpha = 0.72f),
                                    unfocusedBorder = palette.border,
                                    focusedBorder = palette.yellow,
                                    onClick = { onLaunchInput(input) }
                                )
                                .padding(horizontal = 18.dp, vertical = 18.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(26.dp))
                                ChalkBadge(text = input.typeLabel, accentColor = accent)
                            }
                            Text(
                                text = input.label,
                                color = palette.chalk,
                                fontFamily = ChalkFonts.Title,
                                fontSize = 24.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Press OK to switch",
                                color = palette.chalkMuted,
                                fontFamily = ChalkFonts.Body,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = "DISPLAY, AUDIO & HARDWARE SHORTCUTS",
            color = palette.chalkMuted,
            fontFamily = ChalkFonts.Body,
            fontSize = 11.sp,
            letterSpacing = 1.2.sp
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            HardwareShortcutCard("Picture & Display", "QD6 Dolby Vision & brightness", Icons.Rounded.DisplaySettings, palette.yellow, onOpenDisplay, Modifier.weight(1f))
            HardwareShortcutCard("Bluetooth Audio", "Headphones, remotes & speakers", Icons.Rounded.Bluetooth, palette.blue, onOpenBluetooth, Modifier.weight(1f))
            HardwareShortcutCard("Network & Wi-Fi", "Cast, AirPlay & connectivity", Icons.Rounded.Wifi, palette.pink, onOpenWifi, Modifier.weight(1f))
            HardwareShortcutCard("All TV Settings", "Full Google TV system panel", Icons.Rounded.Settings, palette.chalk, onOpenTvSettings, Modifier.weight(1f))
        }
    }
}

@Composable
private fun HardwareShortcutCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalChalkPalette.current
    Row(
        modifier = modifier
            .tvChalkFocusable(
                cornerRadius = 14.dp,
                focusedScale = 1.04f,
                focusedLiftDp = 2.dp,
                focusedBg = palette.chalk.copy(alpha = 0.14f),
                unfocusedBg = palette.bg.copy(alpha = 0.60f),
                unfocusedBorder = palette.border,
                focusedBorder = palette.yellow,
                onClick = onClick
            )
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
        Column {
            Text(
                text = title,
                color = palette.chalk,
                fontFamily = ChalkFonts.Body,
                fontSize = 14.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                color = palette.chalkMuted,
                fontFamily = ChalkFonts.Body,
                fontSize = 10.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

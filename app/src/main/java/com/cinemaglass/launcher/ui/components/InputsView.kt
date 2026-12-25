package com.cinemaglass.launcher.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cinemaglass.launcher.model.TvInputItem
import com.cinemaglass.launcher.ui.theme.ChalkColors
import com.cinemaglass.launcher.ui.theme.ChalkFonts
import com.cinemaglass.launcher.ui.theme.ChalkUnderline
import com.cinemaglass.launcher.ui.theme.tvFastFocusable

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
    val panelShape = RoundedCornerShape(22.dp)
    Column(
        modifier = modifier
            .fillMaxSize()
            .clip(panelShape)
            .background(ChalkColors.Panel, panelShape)
            .border(1.dp, ChalkColors.Border, panelShape)
            .padding(horizontal = 24.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Inputs",
                color = ChalkColors.Chalk,
                fontFamily = ChalkFonts.Title,
                fontSize = 30.sp,
                lineHeight = 32.sp
            )
            ChalkUnderline(width = 52.dp, height = 2.5.dp)
            Spacer(modifier = Modifier.height(16.dp))

            if (inputs.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .background(ChalkColors.TileBg)
                        .border(1.dp, ChalkColors.Border, RoundedCornerShape(16.dp))
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Rounded.SettingsInputHdmi,
                            contentDescription = null,
                            tint = ChalkColors.ChalkMuted,
                            modifier = Modifier.size(38.dp)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "No passthrough inputs reported",
                            color = ChalkColors.Chalk,
                            fontFamily = ChalkFonts.Title,
                            fontSize = 22.sp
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
                        val icon = when (input.typeLabel) {
                            "HDMI" -> Icons.Rounded.SettingsInputHdmi
                            "TUNER" -> Icons.Rounded.Tv
                            else -> Icons.AutoMirrored.Rounded.Input
                        }
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .tvFastFocusable(
                                    cornerRadius = 14.dp,
                                    focusedScale = 1.05f,
                                    focusedBg = Color(0x28E6ECFB),
                                    unfocusedBg = ChalkColors.TileBg,
                                    focusedBorder = ChalkColors.Accent,
                                    onClick = { onLaunchInput(input) }
                                )
                                .padding(horizontal = 18.dp, vertical = 18.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(icon, contentDescription = null, tint = ChalkColors.AccentBlue, modifier = Modifier.size(24.dp))
                                Text(input.typeLabel, color = ChalkColors.ChalkMuted, fontFamily = ChalkFonts.Body, fontSize = 11.sp)
                            }
                            Text(
                                text = input.label,
                                color = ChalkColors.Chalk,
                                fontFamily = ChalkFonts.Title,
                                fontSize = 24.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ShortcutCard("Picture", Icons.Rounded.DisplaySettings, onOpenDisplay, Modifier.weight(1f))
            ShortcutCard("Bluetooth", Icons.Rounded.Bluetooth, onOpenBluetooth, Modifier.weight(1f))
            ShortcutCard("Wi-Fi", Icons.Rounded.Wifi, onOpenWifi, Modifier.weight(1f))
            ShortcutCard("TV Settings", Icons.Rounded.Settings, onOpenTvSettings, Modifier.weight(1f))
        }
    }
}

@Composable
private fun ShortcutCard(
    title: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .tvFastFocusable(
                cornerRadius = 14.dp,
                focusedScale = 1.04f,
                focusedBg = Color(0x28E6ECFB),
                unfocusedBg = ChalkColors.TileBg,
                focusedBorder = ChalkColors.Accent,
                onClick = onClick
            )
            .padding(horizontal = 14.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(icon, contentDescription = null, tint = ChalkColors.Chalk, modifier = Modifier.size(20.dp))
        Text(
            text = title,
            color = ChalkColors.Chalk,
            fontFamily = ChalkFonts.Body,
            fontSize = 14.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

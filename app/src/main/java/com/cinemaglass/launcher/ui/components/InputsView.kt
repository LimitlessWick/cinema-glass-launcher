package com.cinemaglass.launcher.ui.components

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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cinemaglass.launcher.model.TvInputItem
import com.cinemaglass.launcher.ui.theme.GlassColors
import com.cinemaglass.launcher.ui.theme.liquidGlassSurface
import com.cinemaglass.launcher.ui.theme.tvGlassFocusable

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
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Inputs",
                color = GlassColors.TextPrimary,
                fontFamily = FontFamily.SansSerif,
                fontSize = 28.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = (-0.5).sp
            )
            Spacer(modifier = Modifier.height(18.dp))

            if (inputs.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .liquidGlassSurface(RoundedCornerShape(24.dp), GlassColors.TileBg)
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Rounded.SettingsInputHdmi,
                            contentDescription = null,
                            tint = GlassColors.TextSecondary,
                            modifier = Modifier.size(38.dp)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "No passthrough inputs reported",
                            color = GlassColors.TextPrimary,
                            fontFamily = FontFamily.SansSerif,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(4),
                    contentPadding = PaddingValues(top = 6.dp, bottom = 12.dp, start = 4.dp, end = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp),
                    horizontalArrangement = Arrangement.spacedBy(18.dp),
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
                                .tvGlassFocusable(
                                    cornerRadius = 22.dp,
                                    focusedScale = 1.06f,
                                    focusedBg = GlassColors.TileFocusedBg,
                                    unfocusedBg = GlassColors.TileBg,
                                    onClick = { onLaunchInput(input) }
                                )
                                .padding(horizontal = 20.dp, vertical = 22.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(icon, contentDescription = null, tint = GlassColors.AppleBlue, modifier = Modifier.size(26.dp))
                                Text(input.typeLabel, color = GlassColors.TextSecondary, fontFamily = FontFamily.SansSerif, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                            }
                            Text(
                                text = input.label,
                                color = GlassColors.TextPrimary,
                                fontFamily = FontFamily.SansSerif,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            InputShortcutSquircle("Picture", "Display & Vision", Icons.Rounded.DisplaySettings, onOpenDisplay, Modifier.weight(1f))
            InputShortcutSquircle("Bluetooth", "Audio & Remotes", Icons.Rounded.Bluetooth, onOpenBluetooth, Modifier.weight(1f))
            InputShortcutSquircle("Wi-Fi", "Network", Icons.Rounded.Wifi, onOpenWifi, Modifier.weight(1f))
            InputShortcutSquircle("All Settings", "Google TV", Icons.Rounded.Settings, onOpenTvSettings, Modifier.weight(1f))
        }
    }
}

@Composable
private fun InputShortcutSquircle(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .tvGlassFocusable(
                cornerRadius = 20.dp,
                focusedScale = 1.04f,
                focusedBg = GlassColors.TileFocusedBg,
                unfocusedBg = GlassColors.TileBg,
                onClick = onClick
            )
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(icon, contentDescription = null, tint = GlassColors.TextPrimary, modifier = Modifier.size(20.dp))
        Column {
            Text(
                text = title,
                color = GlassColors.TextPrimary,
                fontFamily = FontFamily.SansSerif,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                color = GlassColors.TextSecondary,
                fontFamily = FontFamily.SansSerif,
                fontSize = 11.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

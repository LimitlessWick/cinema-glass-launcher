package com.cinemaglass.launcher.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SettingsEthernet
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.cinemaglass.launcher.model.LauncherTab
import com.cinemaglass.launcher.model.NetworkStatus
import com.cinemaglass.launcher.ui.theme.ChalkColors
import com.cinemaglass.launcher.ui.theme.ChalkFonts
import com.cinemaglass.launcher.ui.theme.ChalkUnderline
import com.cinemaglass.launcher.ui.theme.tvFastFocusable
import kotlinx.coroutines.flow.StateFlow

@Composable
fun TopNavBar(
    activeTab: LauncherTab,
    networkStatus: NetworkStatus,
    clockFlow: StateFlow<String>,
    updateAvailable: Boolean,
    onSelectTab: (LauncherTab) -> Unit,
    onOpenSearch: () -> Unit,
    onOpenWifi: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val barShape = RoundedCornerShape(999.dp)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp)
            .clip(barShape)
            .background(ChalkColors.Panel, barShape)
            .border(1.dp, ChalkColors.Border, barShape)
            .padding(horizontal = 22.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        // Left: Clean ChalkTV wordmark
        Column(
            modifier = Modifier.width(136.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Text(
                text = "ChalkTV",
                color = ChalkColors.Chalk,
                fontFamily = ChalkFonts.Title,
                fontSize = 22.sp,
                lineHeight = 22.sp
            )
            ChalkUnderline(width = 46.dp, height = 2.5.dp)
        }

        // Center: Search icon + 5 lightweight tabs
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .tvFastFocusable(
                        isCircle = true,
                        focusedScale = 1.08f,
                        focusedBg = Color(0x22E6ECFB),
                        unfocusedBorder = Color.Transparent,
                        onClick = onOpenSearch
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = "Search",
                    tint = ChalkColors.Chalk,
                    modifier = Modifier.size(18.dp)
                )
            }

            LauncherTab.entries.forEach { tab ->
                val isSelected = tab == activeTab
                val underlineW by animateDpAsState(
                    targetValue = if (isSelected) 26.dp else 0.dp,
                    animationSpec = tween(durationMillis = 100, easing = FastOutSlowInEasing),
                    label = "tabUnderline"
                )
                Box(
                    modifier = Modifier
                        .tvFastFocusable(
                            cornerRadius = 999.dp,
                            focusedScale = 1.04f,
                            focusedBg = Color(0x1FE6ECFB),
                            unfocusedBorder = Color.Transparent,
                            onClick = { onSelectTab(tab) }
                        )
                        .padding(horizontal = 13.dp, vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = tab.label,
                            color = if (isSelected) ChalkColors.Chalk else ChalkColors.ChalkMuted,
                            fontFamily = ChalkFonts.Body,
                            fontSize = 15.sp
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        if (underlineW > 0.dp) {
                            ChalkUnderline(width = underlineW, height = 2.5.dp)
                        } else {
                            Spacer(modifier = Modifier.height(2.5.dp))
                        }
                    }
                }
            }
        }

        // Right: Optional Update pill, Network, Settings, isolated Clock
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.width(if (updateAvailable) 252.dp else 184.dp)
        ) {
            Spacer(modifier = Modifier.weight(1f))
            if (updateAvailable) {
                Box(
                    modifier = Modifier
                        .tvFastFocusable(
                            cornerRadius = 999.dp,
                            focusedScale = 1.06f,
                            focusedBg = ChalkColors.Chalk,
                            unfocusedBg = ChalkColors.Accent,
                            unfocusedBorder = Color.Transparent,
                            focusedBorder = ChalkColors.Chalk,
                            onClick = onOpenSettings
                        )
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "Update",
                        color = ChalkColors.Bg,
                        fontFamily = ChalkFonts.Body,
                        fontSize = 12.sp
                    )
                }
            }

            val netIcon = when (networkStatus) {
                NetworkStatus.WIFI -> Icons.Rounded.Wifi
                NetworkStatus.ETHERNET -> Icons.Rounded.SettingsEthernet
                NetworkStatus.OFFLINE -> Icons.Rounded.WifiOff
            }
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .tvFastFocusable(
                        isCircle = true,
                        focusedScale = 1.08f,
                        focusedBg = Color(0x22E6ECFB),
                        unfocusedBorder = Color.Transparent,
                        onClick = onOpenWifi
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = netIcon,
                    contentDescription = "Network",
                    tint = if (networkStatus == NetworkStatus.OFFLINE) ChalkColors.Danger else ChalkColors.Chalk,
                    modifier = Modifier.size(17.dp)
                )
            }

            Box(
                modifier = Modifier
                    .size(32.dp)
                    .tvFastFocusable(
                        isCircle = true,
                        focusedScale = 1.08f,
                        focusedBg = Color(0x22E6ECFB),
                        unfocusedBorder = Color.Transparent,
                        onClick = onOpenSettings
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Settings,
                    contentDescription = "Quick Settings",
                    tint = ChalkColors.Chalk,
                    modifier = Modifier.size(17.dp)
                )
            }

            ClockDisplay(clockFlow = clockFlow)
        }
    }
}

@Composable
private fun ClockDisplay(clockFlow: StateFlow<String>) {
    val clockText by clockFlow.collectAsStateWithLifecycle()
    Text(
        text = clockText,
        color = ChalkColors.Chalk,
        fontFamily = ChalkFonts.Body,
        fontSize = 14.sp,
        modifier = Modifier.padding(start = 4.dp)
    )
}

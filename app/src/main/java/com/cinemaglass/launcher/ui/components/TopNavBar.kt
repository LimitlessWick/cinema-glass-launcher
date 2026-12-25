package com.cinemaglass.launcher.ui.components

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
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cinemaglass.launcher.model.LauncherTab
import com.cinemaglass.launcher.model.NetworkStatus
import com.cinemaglass.launcher.ui.theme.CinemaColors
import com.cinemaglass.launcher.ui.theme.tvGlassFocusable

@Composable
fun TopNavBar(
    activeTab: LauncherTab,
    networkStatus: NetworkStatus,
    clockText: String,
    showBrandWordmark: Boolean,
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
            .height(50.dp)
            .clip(barShape)
            .background(CinemaColors.FrostedBar, barShape)
            .border(1.dp, CinemaColors.Hairline, barShape)
            .padding(horizontal = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        // Left: Subtle Cinema Glass wordmark
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.width(150.dp)
        ) {
            if (showBrandWordmark) {
                Text(
                    text = "Cinema Glass",
                    color = CinemaColors.Ivory.copy(alpha = 0.90f),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 0.3.sp
                )
            }
        }

        // Center: Search icon + Home / Apps / Library tabs
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .tvGlassFocusable(
                        shape = CircleShape,
                        focusedScale = 1.1f,
                        focusedBg = Color(0x33FFFFFF),
                        unfocusedBorder = Color.Transparent,
                        onClick = onOpenSearch
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = "Search",
                    tint = CinemaColors.Ivory.copy(alpha = 0.86f),
                    modifier = Modifier.size(18.dp)
                )
            }

            LauncherTab.entries.forEach { tab ->
                val isSelected = tab == activeTab
                Box(
                    modifier = Modifier
                        .tvGlassFocusable(
                            shape = RoundedCornerShape(999.dp),
                            focusedScale = 1.06f,
                            focusedBg = Color(0x28FFFFFF),
                            unfocusedBorder = Color.Transparent,
                            onClick = { onSelectTab(tab) }
                        )
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = tab.label,
                            color = if (isSelected) CinemaColors.Ivory else CinemaColors.IvoryMuted,
                            fontSize = 14.sp,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                            letterSpacing = 0.2.sp
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Box(
                            modifier = Modifier
                                .width(if (isSelected) 24.dp else 0.dp)
                                .height(2.dp)
                                .background(
                                    if (isSelected) CinemaColors.Ivory else Color.Transparent,
                                    CircleShape
                                )
                        )
                    }
                }
            }
        }

        // Right: Optional Update pill, Network status, Settings gear, live clock
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.width(if (updateAvailable) 250.dp else 190.dp)
        ) {
            Spacer(modifier = Modifier.weight(1f))
            if (updateAvailable) {
                Box(
                    modifier = Modifier
                        .tvGlassFocusable(
                            shape = RoundedCornerShape(999.dp),
                            focusedScale = 1.08f,
                            focusedBg = CinemaColors.WarmAmber,
                            unfocusedBg = CinemaColors.WarmAmber.copy(alpha = 0.28f),
                            unfocusedBorder = CinemaColors.WarmAmber.copy(alpha = 0.72f),
                            onClick = onOpenSettings
                        )
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "Update",
                        color = CinemaColors.Ivory,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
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
                    .tvGlassFocusable(
                        shape = CircleShape,
                        focusedScale = 1.1f,
                        focusedBg = Color(0x33FFFFFF),
                        unfocusedBorder = Color.Transparent,
                        onClick = onOpenWifi
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = netIcon,
                    contentDescription = "Network",
                    tint = if (networkStatus == NetworkStatus.OFFLINE) {
                        Color(0xFFE57373)
                    } else {
                        CinemaColors.Ivory.copy(alpha = 0.85f)
                    },
                    modifier = Modifier.size(17.dp)
                )
            }

            Box(
                modifier = Modifier
                    .size(32.dp)
                    .tvGlassFocusable(
                        shape = CircleShape,
                        focusedScale = 1.1f,
                        focusedBg = Color(0x33FFFFFF),
                        unfocusedBorder = Color.Transparent,
                        onClick = onOpenSettings
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Settings,
                    contentDescription = "Quick Settings",
                    tint = CinemaColors.Ivory.copy(alpha = 0.85f),
                    modifier = Modifier.size(17.dp)
                )
            }

            Text(
                text = clockText,
                color = CinemaColors.Ivory.copy(alpha = 0.92f),
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                letterSpacing = 0.3.sp,
                modifier = Modifier.padding(start = 4.dp)
            )
        }
    }
}

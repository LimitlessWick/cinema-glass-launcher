package com.cinemaglass.launcher.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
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
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cinemaglass.launcher.model.LauncherTab
import com.cinemaglass.launcher.model.NetworkStatus
import com.cinemaglass.launcher.ui.theme.ChalkFonts
import com.cinemaglass.launcher.ui.theme.ChalkUnderline
import com.cinemaglass.launcher.ui.theme.LocalChalkPalette
import com.cinemaglass.launcher.ui.theme.dashedChalkBorder
import com.cinemaglass.launcher.ui.theme.tvChalkFocusable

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
    val palette = LocalChalkPalette.current
    val density = LocalDensity.current
    val tabBounds = remember { mutableStateMapOf<LauncherTab, Pair<Float, Float>>() }
    val activeBounds = tabBounds[activeTab]

    val indicatorX by animateDpAsState(
        targetValue = with(density) { ((activeBounds?.first ?: 0f) + 12f).toDp() },
        animationSpec = spring(dampingRatio = 0.78f, stiffness = 360f),
        label = "tabIndicatorX"
    )
    val indicatorW by animateDpAsState(
        targetValue = with(density) { ((activeBounds?.second ?: 0f) - 24f).coerceAtLeast(0f).toDp() },
        animationSpec = spring(dampingRatio = 0.78f, stiffness = 360f),
        label = "tabIndicatorW"
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(54.dp)
            .clip(RoundedCornerShape(999.dp))
            .background(palette.panel.copy(alpha = if (palette.isLight) 0.90f else 0.82f))
            .dashedChalkBorder(
                color = palette.border,
                cornerRadius = 999.dp,
                strokeWidth = 1.5.dp
            )
            .padding(horizontal = 22.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        // Left: Pure ChalkTV wordmark with angled yellow underline (no mascot)
        Box(
            modifier = Modifier.width(142.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            if (showBrandWordmark) {
                Column(horizontalAlignment = Alignment.Start) {
                    Text(
                        text = "ChalkTV",
                        color = palette.chalk,
                        fontFamily = ChalkFonts.Title,
                        fontSize = 22.sp,
                        lineHeight = 22.sp,
                        letterSpacing = 0.4.sp
                    )
                    ChalkUnderline(
                        color = palette.yellow,
                        width = 48.dp,
                        height = 2.5.dp,
                        angleDeg = -1.2f
                    )
                }
            }
        }

        // Center: Search icon + 5 tabs with physically gliding angled chalk underline
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .tvChalkFocusable(
                        isCircle = true,
                        focusedScale = 1.1f,
                        focusedLiftDp = 1.dp,
                        focusedBg = palette.chalk.copy(alpha = 0.14f),
                        unfocusedBorder = Color.Transparent,
                        onClick = onOpenSearch
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = "Search",
                    tint = palette.chalk.copy(alpha = 0.9f),
                    modifier = Modifier.size(18.dp)
                )
            }

            Box(contentAlignment = Alignment.BottomStart) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    LauncherTab.entries.forEach { tab ->
                        val isSelected = tab == activeTab
                        val labelColor by animateColorAsState(
                            targetValue = if (isSelected) palette.chalk else palette.chalkMuted,
                            animationSpec = tween(220, easing = FastOutSlowInEasing),
                            label = "tabColor_${tab.name}"
                        )
                        Box(
                            modifier = Modifier
                                .onGloballyPositioned { coords ->
                                    tabBounds[tab] = coords.positionInParent().x to coords.size.width.toFloat()
                                }
                                .tvChalkFocusable(
                                    cornerRadius = 999.dp,
                                    focusedScale = 1.05f,
                                    focusedLiftDp = 1.dp,
                                    focusedBg = palette.chalk.copy(alpha = 0.12f),
                                    unfocusedBorder = Color.Transparent,
                                    onClick = { onSelectTab(tab) }
                                )
                                .padding(horizontal = 13.dp, vertical = 7.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = tab.label,
                                color = labelColor,
                                fontFamily = ChalkFonts.Body,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Normal,
                                letterSpacing = 0.3.sp
                            )
                        }
                    }
                }
                if (activeBounds != null && indicatorW > 2.dp) {
                    ChalkUnderline(
                        color = palette.yellow,
                        width = indicatorW,
                        height = 2.8.dp,
                        angleDeg = -0.8f,
                        modifier = Modifier
                            .offset(x = indicatorX, y = 2.dp)
                    )
                }
            }
        }

        // Right: Optional Update badge, Network icon, Settings gear, Clock
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.width(if (updateAvailable) 256.dp else 188.dp)
        ) {
            Spacer(modifier = Modifier.weight(1f))
            AnimatedVisibility(
                visible = updateAvailable,
                enter = fadeIn(tween(220)) + scaleIn(tween(220), initialScale = 0.86f),
                exit = fadeOut(tween(180)) + scaleOut(tween(180), targetScale = 0.86f)
            ) {
                Box(
                    modifier = Modifier
                        .tvChalkFocusable(
                            cornerRadius = 999.dp,
                            focusedScale = 1.08f,
                            focusedLiftDp = 1.dp,
                            focusedBg = palette.yellow,
                            unfocusedBg = palette.yellow.copy(alpha = 0.22f),
                            unfocusedBorder = palette.yellow.copy(alpha = 0.78f),
                            onClick = onOpenSettings
                        )
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "Update",
                        color = palette.chalk,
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
                    .tvChalkFocusable(
                        isCircle = true,
                        focusedScale = 1.1f,
                        focusedLiftDp = 1.dp,
                        focusedBg = palette.chalk.copy(alpha = 0.14f),
                        unfocusedBorder = Color.Transparent,
                        onClick = onOpenWifi
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = netIcon,
                    contentDescription = "Network",
                    tint = if (networkStatus == NetworkStatus.OFFLINE) palette.pink else palette.chalk.copy(alpha = 0.88f),
                    modifier = Modifier.size(17.dp)
                )
            }

            Box(
                modifier = Modifier
                    .size(32.dp)
                    .tvChalkFocusable(
                        isCircle = true,
                        focusedScale = 1.1f,
                        focusedLiftDp = 1.dp,
                        focusedBg = palette.chalk.copy(alpha = 0.14f),
                        unfocusedBorder = Color.Transparent,
                        onClick = onOpenSettings
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Settings,
                    contentDescription = "Quick Settings",
                    tint = palette.chalk.copy(alpha = 0.88f),
                    modifier = Modifier.size(17.dp)
                )
            }

            Text(
                text = clockText,
                color = palette.chalk,
                fontFamily = ChalkFonts.Body,
                fontSize = 14.sp,
                letterSpacing = 0.4.sp,
                modifier = Modifier.padding(start = 4.dp)
            )
        }
    }
}

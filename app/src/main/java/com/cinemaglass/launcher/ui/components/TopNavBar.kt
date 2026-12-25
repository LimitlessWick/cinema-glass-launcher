package com.cinemaglass.launcher.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.cinemaglass.launcher.model.LauncherTab
import com.cinemaglass.launcher.ui.theme.GlassColors
import com.cinemaglass.launcher.ui.theme.liquidGlassSurface
import com.cinemaglass.launcher.ui.theme.tvGlassFocusable
import kotlinx.coroutines.flow.StateFlow

@Composable
fun TopNavBar(
    activeTab: LauncherTab,
    clockFlow: StateFlow<String>,
    updateAvailable: Boolean,
    onSelectTab: (LauncherTab) -> Unit,
    onOpenSearch: () -> Unit,
    onVoiceSearch: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier
                .height(46.dp)
                .liquidGlassSurface(CircleShape, GlassColors.PillBg)
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            // Search circle
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .tvGlassFocusable(
                        isCircle = true,
                        focusedScale = 1.08f,
                        focusedBg = Color(0x30FFFFFF),
                        showUnfocusedBorder = false,
                        showFocusSheen = false,
                        onClick = onOpenSearch
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = "Search",
                    tint = GlassColors.TextPrimary.copy(alpha = 0.90f),
                    modifier = Modifier.size(17.dp)
                )
            }

            // 5 Apple tvOS Liquid Glass tabs
            LauncherTab.entries.forEach { tab ->
                val isSelected = tab == activeTab
                Box(
                    modifier = Modifier
                        .height(34.dp)
                        .tvGlassFocusable(
                            cornerRadius = 999.dp,
                            focusedScale = 1.04f,
                            focusedBg = if (isSelected) GlassColors.ActivePill else Color(0x28FFFFFF),
                            unfocusedBg = if (isSelected) GlassColors.ActivePill else Color.Transparent,
                            showUnfocusedBorder = false,
                            showFocusSheen = false,
                            onClick = { onSelectTab(tab) }
                        )
                        .padding(horizontal = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = tab.label,
                        color = if (isSelected) GlassColors.TextOnLight else GlassColors.TextSecondary,
                        fontFamily = FontFamily.SansSerif,
                        fontSize = 13.sp,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium
                    )
                }
            }

            // Hairline divider
            Box(
                modifier = Modifier
                    .padding(horizontal = 4.dp)
                    .width(1.dp)
                    .height(18.dp)
                    .background(Color(0x2EFFFFFF))
            )

            // Optional Apple Blue Update pill
            if (updateAvailable) {
                Box(
                    modifier = Modifier
                        .height(28.dp)
                        .tvGlassFocusable(
                            cornerRadius = 999.dp,
                            focusedScale = 1.06f,
                            focusedBg = Color(0xFF3A9BFF),
                            unfocusedBg = GlassColors.AppleBlue,
                            showUnfocusedBorder = false,
                            showFocusSheen = false,
                            onClick = onOpenSettings
                        )
                        .padding(horizontal = 11.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Update",
                        color = Color.White,
                        fontFamily = FontFamily.SansSerif,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            // Hey Google mic orb
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .tvGlassFocusable(
                        isCircle = true,
                        focusedScale = 1.08f,
                        focusedBg = Color(0x30FFFFFF),
                        showUnfocusedBorder = false,
                        showFocusSheen = false,
                        onClick = onVoiceSearch
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Mic,
                    contentDescription = "Hey Google",
                    tint = GlassColors.TextPrimary.copy(alpha = 0.90f),
                    modifier = Modifier.size(16.dp)
                )
            }

            // Control Center button
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .tvGlassFocusable(
                        isCircle = true,
                        focusedScale = 1.08f,
                        focusedBg = Color(0x30FFFFFF),
                        showUnfocusedBorder = false,
                        showFocusSheen = false,
                        onClick = onOpenSettings
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Tune,
                    contentDescription = "Control Center",
                    tint = GlassColors.TextPrimary.copy(alpha = 0.90f),
                    modifier = Modifier.size(16.dp)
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
        color = GlassColors.TextPrimary.copy(alpha = 0.92f),
        style = TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            fontFeatureSettings = "tnum"
        ),
        modifier = Modifier.padding(start = 4.dp, end = 8.dp)
    )
}

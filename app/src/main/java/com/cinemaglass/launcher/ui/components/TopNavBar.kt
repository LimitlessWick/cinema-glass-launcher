package com.cinemaglass.launcher.ui.components

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Thunderstorm
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.focusTarget
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import android.view.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.cinemaglass.launcher.model.LauncherTab
import com.cinemaglass.launcher.model.WeatherCondition
import com.cinemaglass.launcher.model.WeatherInfo
import com.cinemaglass.launcher.ui.theme.GlassColors
import com.cinemaglass.launcher.ui.theme.liquidGlassSurface
import com.cinemaglass.launcher.ui.theme.tvGlassFocusable
import kotlinx.coroutines.flow.StateFlow

private val AppleFluidEasing = CubicBezierEasing(0.22f, 1.0f, 0.36f, 1.0f)

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun TopNavBar(
    activeTab: LauncherTab,
    autoSwitchTabs: Boolean,
    clockFlow: StateFlow<String>,
    weatherFlow: StateFlow<WeatherInfo?>,
    showWeather: Boolean,
    updateAvailable: Boolean,
    onSelectTab: (LauncherTab, Boolean) -> Unit,
    onOpenSearch: () -> Unit,
    onVoiceSearch: () -> Unit,
    onOpenSettings: () -> Unit,
    onMoveDown: (() -> Boolean)? = null,
    modifier: Modifier = Modifier
) {
    val showClock = activeTab != LauncherTab.HOME
    val tabRequesters = remember { LauncherTab.entries.associateWith { FocusRequester() } }
    val tabBounds = remember { mutableStateMapOf<LauncherTab, Pair<Float, Float>>() }

    val activeBounds = tabBounds[activeTab]
    val capsuleXState = animateFloatAsState(
        targetValue = activeBounds?.first ?: 0f,
        animationSpec = tween(durationMillis = 190, easing = AppleFluidEasing),
        label = "tabCapsuleX"
    )
    val capsuleWState = animateFloatAsState(
        targetValue = activeBounds?.second ?: 0f,
        animationSpec = tween(durationMillis = 190, easing = AppleFluidEasing),
        label = "tabCapsuleW"
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .onPreviewKeyEvent { ev ->
                if (ev.type == KeyEventType.KeyDown &&
                    ev.nativeKeyEvent.keyCode == KeyEvent.KEYCODE_DPAD_DOWN &&
                    onMoveDown != null
                ) {
                    onMoveDown()
                } else {
                    false
                }
            },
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
                    .size(34.dp)
                    .tvGlassFocusable(
                        isCircle = true,
                        focusedScale = 1.05f,
                        focusedBg = Color(0x30FFFFFF),
                        showUnfocusedBorder = false,
                        showFocusBorder = false,
                        showFocusSheen = false,
                        focusDurationMs = 120,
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

            // 5 Apple tvOS Liquid Glass tabs with draw-phase fluid capsule (0 recompositions per frame)
            Box(
                contentAlignment = Alignment.CenterStart,
                modifier = Modifier.drawBehind {
                    val w = capsuleWState.value
                    if (w > 1f) {
                        val r = size.height / 2f
                        drawRoundRect(
                            color = GlassColors.ActivePill,
                            topLeft = Offset(capsuleXState.value, 0f),
                            size = Size(w, size.height),
                            cornerRadius = CornerRadius(r, r)
                        )
                    }
                }
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier
                        .focusProperties {
                            canFocus = false
                            enter = { direction ->
                                when (direction) {
                                    FocusDirection.Right -> tabRequesters[LauncherTab.HOME] ?: FocusRequester.Default
                                    FocusDirection.Left -> tabRequesters[LauncherTab.LIBRARY] ?: FocusRequester.Default
                                    else -> tabRequesters[activeTab] ?: FocusRequester.Default
                                }
                            }
                        }
                        .focusTarget()
                ) {
                    LauncherTab.entries.forEach { tab ->
                        val isSelected = tab == activeTab
                        Box(
                            modifier = Modifier
                                .height(34.dp)
                                .onGloballyPositioned { coords ->
                                    val x = coords.positionInParent().x
                                    val w = coords.size.width.toFloat()
                                    val prev = tabBounds[tab]
                                    if (prev == null || prev.first != x || prev.second != w) {
                                        tabBounds[tab] = x to w
                                    }
                                }
                                .focusRequester(tabRequesters.getValue(tab))
                                .tvGlassFocusable(
                                    cornerRadius = 999.dp,
                                    focusedScale = 1.0f,
                                    focusedBg = if (isSelected) Color.Transparent else Color(0x1EFFFFFF),
                                    unfocusedBg = Color.Transparent,
                                    showUnfocusedBorder = false,
                                    showFocusBorder = false,
                                    showFocusSheen = false,
                                    onFocused = if (autoSwitchTabs && !isSelected) {
                                        { onSelectTab(tab, false) }
                                    } else null,
                                    onClick = { onSelectTab(tab, true) }
                                )
                                .padding(horizontal = 16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            // Fixed SemiBold weight prevents label width shifts & capsule stutter mid-slide
                            Text(
                                text = tab.label,
                                color = if (isSelected) GlassColors.TextOnLight else GlassColors.TextSecondary,
                                fontFamily = FontFamily.SansSerif,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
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
                            focusedScale = 1.05f,
                            focusedBg = Color(0xFF3A9BFF),
                            unfocusedBg = GlassColors.AppleBlue,
                            showUnfocusedBorder = false,
                            showFocusBorder = false,
                            showFocusSheen = false,
                            focusDurationMs = 120,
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
                    .size(34.dp)
                    .tvGlassFocusable(
                        isCircle = true,
                        focusedScale = 1.05f,
                        focusedBg = Color(0x30FFFFFF),
                        showUnfocusedBorder = false,
                        showFocusBorder = false,
                        showFocusSheen = false,
                        focusDurationMs = 120,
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
                    .size(34.dp)
                    .tvGlassFocusable(
                        isCircle = true,
                        focusedScale = 1.05f,
                        focusedBg = Color(0x30FFFFFF),
                        showUnfocusedBorder = false,
                        showFocusBorder = false,
                        showFocusSheen = false,
                        focusDurationMs = 120,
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

            if (showWeather) {
                WeatherDisplay(weatherFlow = weatherFlow, showTrailingDot = showClock)
            }

            if (showClock) {
                ClockDisplay(clockFlow = clockFlow)
            }
        }
    }
}

@Composable
private fun WeatherDisplay(weatherFlow: StateFlow<WeatherInfo?>, showTrailingDot: Boolean) {
    val weather by weatherFlow.collectAsStateWithLifecycle()
    val info = weather ?: return
    val icon = when (info.condition) {
        WeatherCondition.CLEAR_DAY -> Icons.Rounded.WbSunny
        WeatherCondition.CLEAR_NIGHT -> Icons.Rounded.NightsStay
        WeatherCondition.PARTLY_CLOUDY,
        WeatherCondition.CLOUDY -> Icons.Rounded.Cloud
        WeatherCondition.RAIN -> Icons.Rounded.WaterDrop
        WeatherCondition.SNOW -> Icons.Rounded.AcUnit
        WeatherCondition.STORM -> Icons.Rounded.Thunderstorm
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier.padding(start = 4.dp, end = if (showTrailingDot) 0.dp else 8.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = GlassColors.TextPrimary.copy(alpha = 0.86f),
            modifier = Modifier.size(14.dp)
        )
        Text(
            text = "${info.tempF}°",
            color = GlassColors.TextPrimary.copy(alpha = 0.88f),
            style = TextStyle(
                fontFamily = FontFamily.SansSerif,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                fontFeatureSettings = "tnum"
            )
        )
        if (showTrailingDot) {
            Text(
                text = "·",
                color = GlassColors.TextSecondary.copy(alpha = 0.65f),
                fontFamily = FontFamily.SansSerif,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(start = 2.dp)
            )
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

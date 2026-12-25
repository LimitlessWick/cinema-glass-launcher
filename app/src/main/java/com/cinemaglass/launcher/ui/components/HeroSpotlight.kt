package com.cinemaglass.launcher.ui.components

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.cinemaglass.launcher.model.TvApp
import com.cinemaglass.launcher.ui.theme.GlassColors
import com.cinemaglass.launcher.ui.theme.tvGlassFocusable
import kotlinx.coroutines.flow.StateFlow

@Composable
fun HeroSpotlight(
    focusedAppFlow: StateFlow<TvApp?>,
    fallbackApp: TvApp?,
    onLaunchApp: (TvApp) -> Unit,
    onOpenAppOptions: (TvApp) -> Unit,
    onOpenApps: () -> Unit,
    modifier: Modifier = Modifier
) {
    val focusedApp by focusedAppFlow.collectAsStateWithLifecycle()
    val activeApp = focusedApp ?: fallbackApp

    Column(
        modifier = modifier
            .fillMaxWidth(0.56f)
            .padding(start = 6.dp),
        verticalArrangement = Arrangement.Center
    ) {
        if (activeApp != null) {
            Crossfade(
                targetState = activeApp.label,
                animationSpec = tween(durationMillis = 90, easing = FastOutSlowInEasing),
                label = "spotlightTitle"
            ) { title ->
                Text(
                    text = title,
                    color = GlassColors.TextPrimary,
                    fontFamily = FontFamily.SansSerif,
                    fontSize = 56.sp,
                    lineHeight = 60.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = (-1.0).sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .height(42.dp)
                        .tvGlassFocusable(
                            cornerRadius = 999.dp,
                            focusedScale = 1.06f,
                            focusedBg = Color.White,
                            unfocusedBg = GlassColors.ActivePill,
                            showUnfocusedBorder = false,
                            showFocusSheen = false,
                            onClick = { onLaunchApp(activeApp) }
                        )
                        .padding(horizontal = 24.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        tint = GlassColors.TextOnLight,
                        modifier = Modifier.size(19.dp)
                    )
                    Text(
                        text = "Open",
                        color = GlassColors.TextOnLight,
                        fontFamily = FontFamily.SansSerif,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .tvGlassFocusable(
                            isCircle = true,
                            focusedScale = 1.08f,
                            focusedBg = Color(0x40FFFFFF),
                            unfocusedBg = GlassColors.PillBg,
                            onClick = { onOpenAppOptions(activeApp) }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MoreHoriz,
                        contentDescription = "Options",
                        tint = GlassColors.TextPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        } else {
            Text(
                text = "Welcome",
                color = GlassColors.TextPrimary,
                fontFamily = FontFamily.SansSerif,
                fontSize = 56.sp,
                lineHeight = 60.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = (-1.0).sp
            )
            Spacer(modifier = Modifier.height(16.dp))
            Box(
                modifier = Modifier
                    .height(42.dp)
                    .tvGlassFocusable(
                        cornerRadius = 999.dp,
                        focusedBg = Color.White,
                        unfocusedBg = GlassColors.ActivePill,
                        showUnfocusedBorder = false,
                        showFocusSheen = false,
                        onClick = onOpenApps
                    )
                    .padding(horizontal = 24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Browse Apps",
                    color = GlassColors.TextOnLight,
                    fontFamily = FontFamily.SansSerif,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

package com.cinemaglass.launcher.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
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
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cinemaglass.launcher.model.BackdropTheme
import com.cinemaglass.launcher.model.TvApp
import com.cinemaglass.launcher.ui.theme.ChalkBadge
import com.cinemaglass.launcher.ui.theme.ChalkFonts
import com.cinemaglass.launcher.ui.theme.ChalkUnderline
import com.cinemaglass.launcher.ui.theme.LocalChalkPalette
import com.cinemaglass.launcher.ui.theme.tvChalkFocusable

@Composable
fun HeroSpotlight(
    focusedApp: TvApp?,
    isPinned: Boolean,
    theme: BackdropTheme,
    onLaunchApp: (TvApp) -> Unit,
    onOpenAppOptions: (TvApp) -> Unit,
    onOpenApps: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalChalkPalette.current
    val spotlightKey = focusedApp?.packageName ?: "empty:${theme.id}"

    AnimatedContent(
        targetState = spotlightKey,
        transitionSpec = {
            (slideInVertically(tween(250, easing = FastOutSlowInEasing)) { 18 } +
                fadeIn(tween(230, easing = FastOutSlowInEasing))) togetherWith
                (slideOutVertically(tween(150, easing = FastOutSlowInEasing)) { -12 } +
                    fadeOut(tween(140, easing = FastOutSlowInEasing)))
        },
        modifier = modifier.fillMaxWidth(0.60f),
        label = "heroSpotlightSwap"
    ) { _ ->
        Column(verticalArrangement = Arrangement.Center) {
            if (focusedApp != null) {
                Text(
                    text = "APP SPOTLIGHT  ·  HISENSE 75\" QD6",
                    color = palette.chalkMuted,
                    fontFamily = ChalkFonts.Body,
                    fontSize = 12.sp,
                    letterSpacing = 1.4.sp
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = focusedApp.label,
                    color = palette.chalk,
                    fontFamily = ChalkFonts.Title,
                    fontSize = 54.sp,
                    lineHeight = 56.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(6.dp))
                ChalkUnderline(
                    color = palette.yellow,
                    width = 82.dp,
                    height = 3.5.dp,
                    angleDeg = -0.9f
                )
                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ChalkBadge(text = "4K", accentColor = palette.blue)
                    ChalkBadge(
                        text = if (focusedApp.isLeanback) "TV APP" else "SIDELOADED",
                        accentColor = palette.yellow
                    )
                    ChalkBadge(
                        text = if (isPinned) "PINNED" else "READY",
                        accentColor = palette.pink
                    )
                }
                Spacer(modifier = Modifier.height(20.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier
                            .tvChalkFocusable(
                                cornerRadius = 999.dp,
                                focusedScale = 1.07f,
                                focusedBg = palette.chalk,
                                unfocusedBg = palette.chalk.copy(alpha = 0.92f),
                                unfocusedBorder = Color.Transparent,
                                focusedBorder = palette.yellow,
                                dashed = false,
                                onClick = { onLaunchApp(focusedApp) }
                            )
                            .padding(horizontal = 24.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            tint = palette.bg,
                            modifier = Modifier.size(19.dp)
                        )
                        Text(
                            text = "Open",
                            color = palette.bg,
                            fontFamily = ChalkFonts.Body,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    Row(
                        modifier = Modifier
                            .tvChalkFocusable(
                                cornerRadius = 999.dp,
                                focusedScale = 1.06f,
                                focusedBg = palette.panel.copy(alpha = 0.85f),
                                unfocusedBg = palette.panel.copy(alpha = 0.56f),
                                onClick = { onOpenAppOptions(focusedApp) }
                            )
                            .padding(horizontal = 20.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Tune,
                            contentDescription = null,
                            tint = palette.chalk,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Options",
                            color = palette.chalk,
                            fontFamily = ChalkFonts.Body,
                            fontSize = 15.sp
                        )
                    }

                    Box(
                        modifier = Modifier
                            .tvChalkFocusable(
                                cornerRadius = 999.dp,
                                focusedScale = 1.06f,
                                focusedBg = palette.panel.copy(alpha = 0.85f),
                                unfocusedBg = palette.panel.copy(alpha = 0.42f),
                                onClick = onOpenApps
                            )
                            .padding(horizontal = 20.dp, vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "All Apps",
                            color = palette.chalk.copy(alpha = 0.92f),
                            fontFamily = ChalkFonts.Body,
                            fontSize = 15.sp
                        )
                    }
                }
            } else {
                Text(
                    text = "${theme.name.uppercase()}  ·  CHALKTV",
                    color = palette.chalkMuted,
                    fontFamily = ChalkFonts.Body,
                    fontSize = 12.sp,
                    letterSpacing = 1.4.sp
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Welcome Home",
                    color = palette.chalk,
                    fontFamily = ChalkFonts.Title,
                    fontSize = 54.sp,
                    lineHeight = 56.sp
                )
                Spacer(modifier = Modifier.height(6.dp))
                ChalkUnderline(color = palette.yellow, width = 82.dp, height = 3.5.dp)
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "Clean, quiet, and built for your Hisense 75\" QD6",
                    color = palette.chalkMuted,
                    fontFamily = ChalkFonts.Body,
                    fontSize = 15.sp
                )
                Spacer(modifier = Modifier.height(20.dp))
                Box(
                    modifier = Modifier
                        .tvChalkFocusable(
                            cornerRadius = 999.dp,
                            focusedBg = palette.chalk,
                            unfocusedBg = palette.chalk.copy(alpha = 0.92f),
                            unfocusedBorder = Color.Transparent,
                            dashed = false,
                            onClick = onOpenApps
                        )
                        .padding(horizontal = 24.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = "Browse Apps",
                        color = palette.bg,
                        fontFamily = ChalkFonts.Body,
                        fontSize = 15.sp
                    )
                }
            }
        }
    }
}

package com.cinemaglass.launcher.ui.components

import androidx.compose.foundation.background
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
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cinemaglass.launcher.model.BackdropTheme
import com.cinemaglass.launcher.model.TvApp
import com.cinemaglass.launcher.model.WatchNextItem
import com.cinemaglass.launcher.ui.theme.CinemaColors
import com.cinemaglass.launcher.ui.theme.CinemaFonts
import com.cinemaglass.launcher.ui.theme.tvGlassFocusable

@Composable
fun HeroSpotlight(
    watchNext: WatchNextItem?,
    focusedApp: TvApp?,
    theme: BackdropTheme,
    onResumeWatchNext: (WatchNextItem) -> Unit,
    onOpenDetails: (WatchNextItem) -> Unit,
    onLaunchApp: (TvApp) -> Unit,
    onOpenApps: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth(0.58f),
        verticalArrangement = Arrangement.Center
    ) {
        when {
            watchNext != null -> {
                val eyebrow = buildString {
                    append("CONTINUE WATCHING")
                    if (watchNext.providerLabel.isNotBlank()) {
                        append("  ·  ")
                        append(watchNext.providerLabel.uppercase())
                    }
                }
                Text(
                    text = eyebrow,
                    color = CinemaColors.Ivory.copy(alpha = 0.65f),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 1.6.sp
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = watchNext.title,
                    color = CinemaColors.Ivory,
                    fontFamily = CinemaFonts.DisplaySerif,
                    fontSize = 46.sp,
                    lineHeight = 50.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                val metaParts = buildList {
                    if (watchNext.subtitle.isNotBlank()) add(watchNext.subtitle)
                    if (watchNext.remainingLabel.isNotBlank()) add(watchNext.remainingLabel)
                    if (watchNext.videoQualityBadge.isNotBlank()) add(watchNext.videoQualityBadge)
                }
                if (metaParts.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = metaParts.joinToString("  ·  ").uppercase(),
                        color = CinemaColors.IvoryMuted,
                        fontSize = 12.sp,
                        letterSpacing = 1.1.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (watchNext.progressFraction > 0f) {
                    Spacer(modifier = Modifier.height(14.dp))
                    Box(
                        modifier = Modifier
                            .width(240.dp)
                            .height(3.dp)
                            .clip(CircleShape)
                            .background(Color(0x40FFFFFF))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(watchNext.progressFraction)
                                .height(3.dp)
                                .clip(CircleShape)
                                .background(CinemaColors.Ivory)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier
                            .tvGlassFocusable(
                                shape = RoundedCornerShape(999.dp),
                                focusedBg = Color(0x52FFFFFF),
                                unfocusedBg = CinemaColors.PillFill,
                                unfocusedBorder = Color(0x44FFFFFF),
                                onClick = { onResumeWatchNext(watchNext) }
                            )
                            .padding(horizontal = 22.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            tint = CinemaColors.Ivory,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Resume",
                            color = CinemaColors.Ivory,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    Box(
                        modifier = Modifier
                            .tvGlassFocusable(
                                shape = RoundedCornerShape(999.dp),
                                focusedBg = Color(0x38FFFFFF),
                                unfocusedBg = Color(0x380A0C10),
                                unfocusedBorder = Color(0x38FFFFFF),
                                onClick = { onOpenDetails(watchNext) }
                            )
                            .padding(horizontal = 20.dp, vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Details",
                            color = CinemaColors.Ivory.copy(alpha = 0.92f),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Normal
                        )
                    }
                }
            }

            focusedApp != null -> {
                Text(
                    text = if (focusedApp.isLeanback) "APP SPOTLIGHT  ·  GOOGLE TV" else "APP SPOTLIGHT  ·  SIDELOADED",
                    color = CinemaColors.Ivory.copy(alpha = 0.62f),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 1.6.sp
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = focusedApp.label,
                    color = CinemaColors.Ivory,
                    fontFamily = CinemaFonts.DisplaySerif,
                    fontSize = 46.sp,
                    lineHeight = 50.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "PRESS OK TO OPEN  ·  HOLD OK OR MENU FOR OPTIONS",
                    color = CinemaColors.IvoryMuted,
                    fontSize = 12.sp,
                    letterSpacing = 1.0.sp
                )
                Spacer(modifier = Modifier.height(18.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier
                            .tvGlassFocusable(
                                shape = RoundedCornerShape(999.dp),
                                focusedBg = Color(0x52FFFFFF),
                                unfocusedBg = CinemaColors.PillFill,
                                unfocusedBorder = Color(0x44FFFFFF),
                                onClick = { onLaunchApp(focusedApp) }
                            )
                            .padding(horizontal = 22.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            tint = CinemaColors.Ivory,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Open",
                            color = CinemaColors.Ivory,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    Box(
                        modifier = Modifier
                            .tvGlassFocusable(
                                shape = RoundedCornerShape(999.dp),
                                focusedBg = Color(0x38FFFFFF),
                                unfocusedBg = Color(0x380A0C10),
                                unfocusedBorder = Color(0x38FFFFFF),
                                onClick = onOpenApps
                            )
                            .padding(horizontal = 20.dp, vertical = 10.dp)
                    ) {
                        Text(
                            text = "All Apps",
                            color = CinemaColors.Ivory.copy(alpha = 0.9f),
                            fontSize = 14.sp
                        )
                    }
                }
            }

            else -> {
                Text(
                    text = "${theme.name.uppercase()}  ·  CINEMA GLASS",
                    color = CinemaColors.Ivory.copy(alpha = 0.62f),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 1.6.sp
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Welcome Home",
                    color = CinemaColors.Ivory,
                    fontFamily = CinemaFonts.DisplaySerif,
                    fontSize = 46.sp,
                    lineHeight = 50.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "YOUR APPS, WATCH NEXT & SETTINGS — ZERO CLUTTER",
                    color = CinemaColors.IvoryMuted,
                    fontSize = 12.sp,
                    letterSpacing = 1.1.sp
                )
                Spacer(modifier = Modifier.height(18.dp))
                Box(
                    modifier = Modifier
                        .tvGlassFocusable(
                            shape = RoundedCornerShape(999.dp),
                            focusedBg = Color(0x52FFFFFF),
                            unfocusedBg = CinemaColors.PillFill,
                            unfocusedBorder = Color(0x44FFFFFF),
                            onClick = onOpenApps
                        )
                        .padding(horizontal = 22.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = "Browse Apps",
                        color = CinemaColors.Ivory,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

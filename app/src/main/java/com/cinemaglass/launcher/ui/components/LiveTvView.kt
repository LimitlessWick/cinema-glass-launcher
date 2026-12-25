package com.cinemaglass.launcher.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.rounded.LiveTv
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Tv
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cinemaglass.launcher.model.TvApp
import com.cinemaglass.launcher.model.TvInputItem
import com.cinemaglass.launcher.ui.theme.ChalkBadge
import com.cinemaglass.launcher.ui.theme.ChalkFonts
import com.cinemaglass.launcher.ui.theme.ChalkUnderline
import com.cinemaglass.launcher.ui.theme.LocalChalkPalette
import com.cinemaglass.launcher.ui.theme.dashedChalkBorder
import com.cinemaglass.launcher.ui.theme.tvChalkFocusable

@Composable
fun LiveTvView(
    tunerInputs: List<TvInputItem>,
    liveApps: List<TvApp>,
    onOpenLiveTv: () -> Unit,
    onLaunchInput: (TvInputItem) -> Unit,
    onLaunchApp: (TvApp) -> Unit,
    onOpenStockGoogleTv: () -> Unit,
    onBrowseApps: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalChalkPalette.current
    Column(
        modifier = modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(24.dp))
            .background(palette.panel.copy(alpha = if (palette.isLight) 0.90f else 0.84f))
            .dashedChalkBorder(
                color = palette.border,
                cornerRadius = 24.dp,
                strokeWidth = 1.5.dp
            )
            .padding(horizontal = 26.dp, vertical = 20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Live TV",
                        color = palette.chalk,
                        fontFamily = ChalkFonts.Title,
                        fontSize = 30.sp,
                        lineHeight = 32.sp
                    )
                    ChalkBadge(text = "TUNER & CHANNELS", accentColor = palette.pink)
                }
                Spacer(modifier = Modifier.height(3.dp))
                ChalkUnderline(color = palette.yellow, width = 56.dp, height = 2.5.dp)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier
                        .tvChalkFocusable(
                            cornerRadius = 999.dp,
                            focusedBg = palette.chalk,
                            unfocusedBg = palette.chalk.copy(alpha = 0.92f),
                            unfocusedBorder = Color.Transparent,
                            focusedBorder = palette.yellow,
                            dashed = false,
                            onClick = onOpenLiveTv
                        )
                        .padding(horizontal = 18.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = palette.bg, modifier = Modifier.size(18.dp))
                    Text("Watch Live TV", color = palette.bg, fontFamily = ChalkFonts.Body, fontSize = 14.sp)
                }
                Box(
                    modifier = Modifier
                        .tvChalkFocusable(
                            cornerRadius = 999.dp,
                            focusedBg = palette.chalk.copy(alpha = 0.16f),
                            unfocusedBg = palette.panel.copy(alpha = 0.65f),
                            onClick = onOpenStockGoogleTv
                        )
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Google TV Live", color = palette.chalk, fontFamily = ChalkFonts.Body, fontSize = 14.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (tunerInputs.isNotEmpty()) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                tunerInputs.forEach { tuner ->
                    Row(
                        modifier = Modifier
                            .tvChalkFocusable(
                                cornerRadius = 14.dp,
                                focusedScale = 1.05f,
                                focusedBg = palette.chalk.copy(alpha = 0.14f),
                                unfocusedBg = palette.bg.copy(alpha = 0.68f),
                                onClick = { onLaunchInput(tuner) }
                            )
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Rounded.Tv, contentDescription = null, tint = palette.blue, modifier = Modifier.size(20.dp))
                        Column {
                            Text(tuner.label, color = palette.chalk, fontFamily = ChalkFonts.Body, fontSize = 14.sp)
                            Text("Hardware Tuner", color = palette.chalkMuted, fontFamily = ChalkFonts.Body, fontSize = 11.sp)
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        if (liveApps.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Rounded.LiveTv,
                        contentDescription = null,
                        tint = palette.chalkMuted,
                        modifier = Modifier.size(42.dp)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "No Live TV streaming apps detected yet.",
                        color = palette.chalk,
                        fontFamily = ChalkFonts.Title,
                        fontSize = 24.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Use Watch Live TV for Google TV's 800+ free channels, or install apps like YouTube TV, Pluto, Tubi, or Plex.",
                        color = palette.chalkMuted,
                        fontFamily = ChalkFonts.Body,
                        fontSize = 13.sp
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Box(
                        modifier = Modifier
                            .tvChalkFocusable(
                                cornerRadius = 999.dp,
                                focusedBg = palette.chalk.copy(alpha = 0.16f),
                                unfocusedBg = palette.panel.copy(alpha = 0.65f),
                                onClick = onBrowseApps
                            )
                            .padding(horizontal = 20.dp, vertical = 8.dp)
                    ) {
                        Text("Open All Apps", color = palette.chalk, fontFamily = ChalkFonts.Body, fontSize = 14.sp)
                    }
                }
            }
        } else {
            Text(
                text = "INSTALLED LIVE CHANNELS & STREAMING",
                color = palette.chalkMuted,
                fontFamily = ChalkFonts.Body,
                fontSize = 11.sp,
                letterSpacing = 1.2.sp
            )
            Spacer(modifier = Modifier.height(10.dp))
            LazyVerticalGrid(
                columns = GridCells.Fixed(4),
                contentPadding = PaddingValues(bottom = 12.dp, top = 4.dp, start = 2.dp, end = 2.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(liveApps, key = { it.packageName }) { app ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.animateItem()
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(16f / 9f)
                                .tvChalkFocusable(
                                    cornerRadius = 14.dp,
                                    focusedScale = 1.07f,
                                    unfocusedBg = if (palette.isLight) Color(0xCCFFFFFF) else palette.bg.copy(alpha = 0.86f),
                                    unfocusedBorder = palette.border.copy(alpha = 0.65f),
                                    focusedBorder = palette.yellow,
                                    onClick = { onLaunchApp(app) }
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Color(app.accentColor).copy(alpha = if (palette.isLight) 0.10f else 0.16f))
                            )
                            when {
                                app.tvBanner != null -> Image(
                                    bitmap = app.tvBanner.asImageBitmap(),
                                    contentDescription = app.label,
                                    contentScale = ContentScale.Fit,
                                    filterQuality = FilterQuality.High,
                                    modifier = Modifier.fillMaxSize()
                                )
                                app.squareIcon != null -> Image(
                                    bitmap = app.squareIcon.asImageBitmap(),
                                    contentDescription = app.label,
                                    contentScale = ContentScale.Fit,
                                    filterQuality = FilterQuality.High,
                                    modifier = Modifier.fillMaxSize().padding(14.dp)
                                )
                                else -> Text(
                                    text = app.label.take(2).uppercase(),
                                    color = palette.chalk,
                                    fontFamily = ChalkFonts.Title,
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = app.label,
                            color = palette.chalk,
                            fontFamily = ChalkFonts.Body,
                            fontSize = 13.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

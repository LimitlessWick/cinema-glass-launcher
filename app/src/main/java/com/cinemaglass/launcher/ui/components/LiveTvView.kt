package com.cinemaglass.launcher.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cinemaglass.launcher.model.TvApp
import com.cinemaglass.launcher.model.TvInputItem
import com.cinemaglass.launcher.ui.theme.ChalkColors
import com.cinemaglass.launcher.ui.theme.ChalkFonts
import com.cinemaglass.launcher.ui.theme.ChalkUnderline
import com.cinemaglass.launcher.ui.theme.tvFastFocusable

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
    val panelShape = RoundedCornerShape(22.dp)
    Column(
        modifier = modifier
            .fillMaxSize()
            .clip(panelShape)
            .background(ChalkColors.Panel, panelShape)
            .border(1.dp, ChalkColors.Border, panelShape)
            .padding(horizontal = 24.dp, vertical = 18.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = "Live TV",
                    color = ChalkColors.Chalk,
                    fontFamily = ChalkFonts.Title,
                    fontSize = 30.sp,
                    lineHeight = 32.sp
                )
                ChalkUnderline(width = 52.dp, height = 2.5.dp)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier
                        .tvFastFocusable(
                            cornerRadius = 999.dp,
                            focusedBg = Color.White,
                            unfocusedBg = ChalkColors.Chalk,
                            unfocusedBorder = Color.Transparent,
                            focusedBorder = ChalkColors.Accent,
                            onClick = onOpenLiveTv
                        )
                        .padding(horizontal = 18.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = ChalkColors.Bg, modifier = Modifier.size(18.dp))
                    Text("Watch Live TV", color = ChalkColors.Bg, fontFamily = ChalkFonts.Body, fontSize = 14.sp)
                }
                Box(
                    modifier = Modifier
                        .tvFastFocusable(
                            cornerRadius = 999.dp,
                            focusedBg = Color(0x28E6ECFB),
                            unfocusedBg = ChalkColors.TileBg,
                            onClick = onOpenStockGoogleTv
                        )
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Google TV Live", color = ChalkColors.Chalk, fontFamily = ChalkFonts.Body, fontSize = 14.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (tunerInputs.isNotEmpty()) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                tunerInputs.forEach { tuner ->
                    Row(
                        modifier = Modifier
                            .tvFastFocusable(
                                cornerRadius = 14.dp,
                                focusedScale = 1.04f,
                                focusedBg = Color(0x28E6ECFB),
                                unfocusedBg = ChalkColors.TileBg,
                                onClick = { onLaunchInput(tuner) }
                            )
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Rounded.Tv, contentDescription = null, tint = ChalkColors.AccentBlue, modifier = Modifier.size(20.dp))
                        Text(tuner.label, color = ChalkColors.Chalk, fontFamily = ChalkFonts.Body, fontSize = 14.sp)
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
                        tint = ChalkColors.ChalkMuted,
                        modifier = Modifier.size(40.dp)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "No Live TV apps detected",
                        color = ChalkColors.Chalk,
                        fontFamily = ChalkFonts.Title,
                        fontSize = 24.sp
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Box(
                        modifier = Modifier
                            .tvFastFocusable(
                                cornerRadius = 999.dp,
                                focusedBg = Color(0x28E6ECFB),
                                unfocusedBg = ChalkColors.TileBg,
                                onClick = onBrowseApps
                            )
                            .padding(horizontal = 20.dp, vertical = 8.dp)
                    ) {
                        Text("Open All Apps", color = ChalkColors.Chalk, fontFamily = ChalkFonts.Body, fontSize = 14.sp)
                    }
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(4),
                contentPadding = PaddingValues(bottom = 12.dp, top = 4.dp, start = 2.dp, end = 2.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(liveApps, key = { it.packageName }) { app ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(16f / 9f)
                                .tvFastFocusable(
                                    cornerRadius = 14.dp,
                                    focusedScale = 1.06f,
                                    unfocusedBg = ChalkColors.TileBg,
                                    focusedBorder = ChalkColors.Accent,
                                    onClick = { onLaunchApp(app) }
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            when {
                                app.tvBanner != null -> Image(
                                    bitmap = app.tvBanner,
                                    contentDescription = app.label,
                                    contentScale = ContentScale.Fit,
                                    filterQuality = FilterQuality.Medium,
                                    modifier = Modifier.fillMaxSize()
                                )
                                app.squareIcon != null -> Image(
                                    bitmap = app.squareIcon,
                                    contentDescription = app.label,
                                    contentScale = ContentScale.Fit,
                                    filterQuality = FilterQuality.Medium,
                                    modifier = Modifier.fillMaxSize().padding(14.dp)
                                )
                                else -> Text(
                                    text = app.label.take(2).uppercase(),
                                    color = ChalkColors.Chalk,
                                    fontFamily = ChalkFonts.Title,
                                    fontSize = 24.sp
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = app.label,
                            color = ChalkColors.Chalk,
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

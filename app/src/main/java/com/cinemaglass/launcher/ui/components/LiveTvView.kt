package com.cinemaglass.launcher.ui.components

import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.LiveTv
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Tv
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cinemaglass.launcher.model.TvApp
import com.cinemaglass.launcher.model.TvInputItem
import com.cinemaglass.launcher.ui.theme.GlassColors
import com.cinemaglass.launcher.ui.theme.tvGlassFocusable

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
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 8.dp, vertical = 6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Live",
                color = GlassColors.TextPrimary,
                fontFamily = FontFamily.SansSerif,
                fontSize = 28.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = (-0.5).sp
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier
                        .height(38.dp)
                        .tvGlassFocusable(
                            cornerRadius = 999.dp,
                            focusedScale = 1.05f,
                            focusedBg = Color.White,
                            unfocusedBg = GlassColors.ActivePill,
                            showUnfocusedBorder = false,
                            showFocusSheen = false,
                            onClick = onOpenLiveTv
                        )
                        .padding(horizontal = 18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = GlassColors.TextOnLight, modifier = Modifier.size(17.dp))
                    Text("Watch Live TV", color = GlassColors.TextOnLight, fontFamily = FontFamily.SansSerif, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
                Box(
                    modifier = Modifier
                        .height(38.dp)
                        .tvGlassFocusable(
                            cornerRadius = 999.dp,
                            focusedScale = 1.05f,
                            focusedBg = Color(0x36FFFFFF),
                            unfocusedBg = GlassColors.PillBg,
                            showFocusSheen = false,
                            onClick = onOpenStockGoogleTv
                        )
                        .padding(horizontal = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Google TV Live", color = GlassColors.TextPrimary, fontFamily = FontFamily.SansSerif, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        if (tunerInputs.isNotEmpty()) {
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                tunerInputs.forEach { tuner ->
                    Row(
                        modifier = Modifier
                            .tvGlassFocusable(
                                cornerRadius = 18.dp,
                                focusedScale = 1.05f,
                                focusedBg = GlassColors.TileFocusedBg,
                                unfocusedBg = GlassColors.TileBg,
                                onClick = { onLaunchInput(tuner) }
                            )
                            .padding(horizontal = 18.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Rounded.Tv, contentDescription = null, tint = GlassColors.AppleBlue, modifier = Modifier.size(20.dp))
                        Text(tuner.label, color = GlassColors.TextPrimary, fontFamily = FontFamily.SansSerif, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }
            Spacer(modifier = Modifier.height(18.dp))
        }

        if (liveApps.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Rounded.LiveTv,
                        contentDescription = null,
                        tint = GlassColors.TextSecondary,
                        modifier = Modifier.size(40.dp)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "No Live TV apps installed",
                        color = GlassColors.TextPrimary,
                        fontFamily = FontFamily.SansSerif,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Box(
                        modifier = Modifier
                            .height(38.dp)
                            .tvGlassFocusable(
                                cornerRadius = 999.dp,
                                focusedBg = Color(0x36FFFFFF),
                                unfocusedBg = GlassColors.PillBg,
                                showFocusSheen = false,
                                onClick = onBrowseApps
                            )
                            .padding(horizontal = 20.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Open Apps", color = GlassColors.TextPrimary, fontFamily = FontFamily.SansSerif, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(4),
                contentPadding = PaddingValues(bottom = 16.dp, top = 6.dp, start = 4.dp, end = 4.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp),
                horizontalArrangement = Arrangement.spacedBy(18.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(liveApps, key = { it.packageName }) { app ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(16f / 9f)
                                .tvGlassFocusable(
                                    cornerRadius = 18.dp,
                                    focusedScale = 1.07f,
                                    unfocusedBg = GlassColors.TileBg,
                                    showFocusSheen = true,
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
                                    color = GlassColors.TextPrimary,
                                    fontFamily = FontFamily.SansSerif,
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(7.dp))
                        Text(
                            text = app.label,
                            color = GlassColors.TextPrimary.copy(alpha = 0.88f),
                            fontFamily = FontFamily.SansSerif,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

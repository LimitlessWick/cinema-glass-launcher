package com.cinemaglass.launcher.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cinemaglass.launcher.model.DockStyle
import com.cinemaglass.launcher.model.TvApp
import com.cinemaglass.launcher.ui.theme.ChalkColors
import com.cinemaglass.launcher.ui.theme.ChalkFonts
import com.cinemaglass.launcher.ui.theme.tvFastFocusable

@Composable
fun AppDock(
    apps: List<TvApp>,
    dockStyle: DockStyle,
    firstTileFocusRequester: FocusRequester?,
    onFocusApp: (TvApp) -> Unit,
    onLaunchApp: (TvApp) -> Unit,
    onOpenAppOptions: (TvApp) -> Unit,
    onOpenAllApps: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tileW by animateDpAsState(
        targetValue = if (dockStyle == DockStyle.BANNERS) 118.dp else 68.dp,
        animationSpec = tween(durationMillis = 120, easing = FastOutSlowInEasing),
        label = "dockTileW"
    )
    val tileH by animateDpAsState(
        targetValue = if (dockStyle == DockStyle.BANNERS) 66.dp else 68.dp,
        animationSpec = tween(durationMillis = 120, easing = FastOutSlowInEasing),
        label = "dockTileH"
    )
    val tileCorner = if (dockStyle == DockStyle.BANNERS) 14.dp else 16.dp
    val dockShape = RoundedCornerShape(24.dp)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(bottom = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .clip(dockShape)
                .background(ChalkColors.Panel, dockShape)
                .border(1.dp, ChalkColors.Border, dockShape)
        ) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                itemsIndexed(apps, key = { _, app -> app.packageName }) { index, app ->
                    val tileMod = Modifier
                        .size(width = tileW, height = tileH)
                        .let { m ->
                            if (index == 0 && firstTileFocusRequester != null) {
                                m.focusRequester(firstTileFocusRequester)
                            } else m
                        }
                        .tvFastFocusable(
                            cornerRadius = tileCorner,
                            focusedScale = 1.10f,
                            unfocusedBg = ChalkColors.TileBg,
                            unfocusedBorder = ChalkColors.Border,
                            focusedBorder = ChalkColors.Accent,
                            onFocused = { onFocusApp(app) },
                            onLongClick = { onOpenAppOptions(app) },
                            onClick = { onLaunchApp(app) }
                        )

                    Box(modifier = tileMod, contentAlignment = Alignment.Center) {
                        DockTileArtwork(app = app, dockStyle = dockStyle)
                    }
                }

                item(key = "all_apps_tile") {
                    Box(
                        modifier = Modifier
                            .size(width = tileH, height = tileH)
                            .let { m ->
                                if (apps.isEmpty() && firstTileFocusRequester != null) {
                                    m.focusRequester(firstTileFocusRequester)
                                } else m
                            }
                            .tvFastFocusable(
                                cornerRadius = tileCorner,
                                focusedScale = 1.10f,
                                focusedBg = Color(0x33E6ECFB),
                                unfocusedBg = Color(0x1AE6ECFB),
                                unfocusedBorder = ChalkColors.Border,
                                focusedBorder = ChalkColors.Accent,
                                onClick = onOpenAllApps
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Apps,
                            contentDescription = "All Apps",
                            tint = ChalkColors.Chalk,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DockTileArtwork(app: TvApp, dockStyle: DockStyle) {
    if (dockStyle == DockStyle.BANNERS) {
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
                modifier = Modifier.fillMaxSize().padding(8.dp)
            )
            else -> AppFallbackMonogram(app.label)
        }
    } else {
        when {
            app.squareIcon != null && app.isFullBleedSquare -> Image(
                bitmap = app.squareIcon,
                contentDescription = app.label,
                contentScale = ContentScale.Crop,
                filterQuality = FilterQuality.Medium,
                modifier = Modifier.fillMaxSize()
            )
            app.squareIcon != null -> Image(
                bitmap = app.squareIcon,
                contentDescription = app.label,
                contentScale = ContentScale.Fit,
                filterQuality = FilterQuality.Medium,
                modifier = Modifier.fillMaxSize().padding(8.dp)
            )
            app.tvBanner != null -> Image(
                bitmap = app.tvBanner,
                contentDescription = app.label,
                contentScale = ContentScale.Fit,
                filterQuality = FilterQuality.Medium,
                modifier = Modifier.fillMaxSize().padding(4.dp)
            )
            else -> AppFallbackMonogram(app.label)
        }
    }
}

@Composable
private fun AppFallbackMonogram(label: String) {
    Text(
        text = label.take(2).uppercase(),
        color = ChalkColors.Chalk,
        fontFamily = ChalkFonts.Title,
        fontSize = 20.sp
    )
}

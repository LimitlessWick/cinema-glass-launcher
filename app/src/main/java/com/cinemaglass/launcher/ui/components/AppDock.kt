package com.cinemaglass.launcher.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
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
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cinemaglass.launcher.model.DockStyle
import com.cinemaglass.launcher.model.TvApp
import com.cinemaglass.launcher.ui.theme.GlassColors
import com.cinemaglass.launcher.ui.theme.liquidGlassSurface
import com.cinemaglass.launcher.ui.theme.tvGlassFocusable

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
        targetValue = if (dockStyle == DockStyle.BANNERS) 116.dp else 68.dp,
        animationSpec = tween(durationMillis = 120, easing = FastOutSlowInEasing),
        label = "dockTileW"
    )
    val tileH by animateDpAsState(
        targetValue = if (dockStyle == DockStyle.BANNERS) 66.dp else 68.dp,
        animationSpec = tween(durationMillis = 120, easing = FastOutSlowInEasing),
        label = "dockTileH"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(bottom = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier.liquidGlassSurface(
                shape = RoundedCornerShape(26.dp),
                bgColor = GlassColors.PillBg
            )
        ) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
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
                        .tvGlassFocusable(
                            cornerRadius = 15.dp,
                            focusedScale = 1.09f,
                            unfocusedBg = GlassColors.TileBg,
                            showFocusSheen = true,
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
                            .tvGlassFocusable(
                                cornerRadius = 15.dp,
                                focusedScale = 1.09f,
                                focusedBg = Color(0x36FFFFFF),
                                unfocusedBg = Color(0x1EFFFFFF),
                                showFocusSheen = true,
                                onClick = onOpenAllApps
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Apps,
                            contentDescription = "All Apps",
                            tint = GlassColors.TextPrimary,
                            modifier = Modifier.size(26.dp)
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
        color = GlassColors.TextPrimary,
        fontFamily = FontFamily.SansSerif,
        fontSize = 18.sp,
        fontWeight = FontWeight.SemiBold
    )
}

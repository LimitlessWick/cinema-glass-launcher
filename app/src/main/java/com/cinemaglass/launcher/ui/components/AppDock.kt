package com.cinemaglass.launcher.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cinemaglass.launcher.model.DockStyle
import com.cinemaglass.launcher.model.TvApp
import com.cinemaglass.launcher.ui.theme.CinemaColors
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
    var focusedLabel by remember { mutableStateOf<String?>(null) }

    val tileW = if (dockStyle == DockStyle.BANNERS) 116.dp else 68.dp
    val tileH = if (dockStyle == DockStyle.BANNERS) 65.dp else 68.dp
    val tileShape = RoundedCornerShape(if (dockStyle == DockStyle.BANNERS) 14.dp else 16.dp)

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Subtle floating label above the dock when navigating tiles
        AnimatedVisibility(
            visible = focusedLabel != null,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            Box(
                modifier = Modifier
                    .padding(bottom = 8.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(Color(0x990A0C10))
                    .border(1.dp, Color(0x26FFFFFF), RoundedCornerShape(999.dp))
                    .padding(horizontal = 14.dp, vertical = 4.dp)
            ) {
                Text(
                    text = focusedLabel.orEmpty(),
                    color = CinemaColors.Ivory.copy(alpha = 0.94f),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        val dockShape = RoundedCornerShape(24.dp)
        Box(
            modifier = Modifier
                .clip(dockShape)
                .background(CinemaColors.FrostedDock, dockShape)
                .border(1.dp, CinemaColors.Hairline, dockShape)
                .onFocusChanged { if (!it.hasFocus) focusedLabel = null }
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
                            shape = tileShape,
                            focusedScale = 1.12f,
                            unfocusedBg = Color(0xCC12151C),
                            unfocusedBorder = Color(0x22FFFFFF),
                            onFocused = {
                                focusedLabel = app.label
                                onFocusApp(app)
                            },
                            onLongClick = { onOpenAppOptions(app) },
                            onClick = { onLaunchApp(app) }
                        )

                    Box(modifier = tileMod, contentAlignment = Alignment.Center) {
                        // Subtle accent tint behind non-full-bleed icons
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color(app.accentColor).copy(alpha = 0.18f))
                        )
                        DockTileArtwork(app = app, dockStyle = dockStyle)
                    }
                }

                // Trailing 4-dot All Apps tile matching dock tile height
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
                                shape = tileShape,
                                focusedScale = 1.12f,
                                focusedBg = Color(0x40FFFFFF),
                                unfocusedBg = Color(0x24FFFFFF),
                                unfocusedBorder = Color(0x30FFFFFF),
                                onFocused = { focusedLabel = "All Apps" },
                                onClick = onOpenAllApps
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Apps,
                            contentDescription = "All Apps",
                            tint = CinemaColors.Ivory,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(2.dp))
    }
}

@Composable
private fun DockTileArtwork(app: TvApp, dockStyle: DockStyle) {
    if (dockStyle == DockStyle.BANNERS) {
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
                modifier = Modifier.fillMaxSize().padding(8.dp)
            )
            else -> AppFallbackMonogram(app.label)
        }
    } else {
        when {
            app.squareIcon != null && app.isFullBleedSquare -> Image(
                bitmap = app.squareIcon.asImageBitmap(),
                contentDescription = app.label,
                contentScale = ContentScale.Crop,
                filterQuality = FilterQuality.High,
                modifier = Modifier.fillMaxSize()
            )
            app.squareIcon != null -> Image(
                bitmap = app.squareIcon.asImageBitmap(),
                contentDescription = app.label,
                contentScale = ContentScale.Fit,
                filterQuality = FilterQuality.High,
                modifier = Modifier.fillMaxSize().padding(8.dp)
            )
            app.tvBanner != null -> Image(
                bitmap = app.tvBanner.asImageBitmap(),
                contentDescription = app.label,
                contentScale = ContentScale.Fit,
                filterQuality = FilterQuality.High,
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
        color = CinemaColors.Ivory,
        fontSize = 18.sp,
        fontWeight = FontWeight.Bold
    )
}

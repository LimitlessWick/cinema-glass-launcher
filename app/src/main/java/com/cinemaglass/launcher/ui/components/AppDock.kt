package com.cinemaglass.launcher.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import com.cinemaglass.launcher.ui.theme.ChalkFonts
import com.cinemaglass.launcher.ui.theme.LocalChalkPalette
import com.cinemaglass.launcher.ui.theme.dashedChalkBorder
import com.cinemaglass.launcher.ui.theme.tvChalkFocusable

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
    val palette = LocalChalkPalette.current
    var focusedLabel by remember { mutableStateOf<String?>(null) }

    val tileW by animateDpAsState(
        targetValue = if (dockStyle == DockStyle.BANNERS) 118.dp else 68.dp,
        animationSpec = spring(dampingRatio = 0.78f, stiffness = 340f),
        label = "dockTileW"
    )
    val tileH by animateDpAsState(
        targetValue = if (dockStyle == DockStyle.BANNERS) 66.dp else 68.dp,
        animationSpec = spring(dampingRatio = 0.78f, stiffness = 340f),
        label = "dockTileH"
    )
    val tileCorner by animateDpAsState(
        targetValue = if (dockStyle == DockStyle.BANNERS) 14.dp else 16.dp,
        animationSpec = spring(dampingRatio = 0.78f, stiffness = 340f),
        label = "dockTileCorner"
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Floating dashed-chalk label pill above the dock
        AnimatedVisibility(
            visible = focusedLabel != null,
            enter = fadeIn(tween(180)) + slideInVertically(tween(200)) { 10 },
            exit = fadeOut(tween(150)) + slideOutVertically(tween(150)) { 8 }
        ) {
            Box(
                modifier = Modifier
                    .padding(bottom = 10.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(palette.panel.copy(alpha = 0.88f))
                    .dashedChalkBorder(
                        color = palette.border,
                        cornerRadius = 999.dp,
                        strokeWidth = 1.dp,
                        dashDp = 5.dp,
                        gapDp = 3.5.dp
                    )
                    .padding(horizontal = 16.dp, vertical = 4.dp)
            ) {
                AnimatedContent(
                    targetState = focusedLabel.orEmpty(),
                    transitionSpec = {
                        fadeIn(tween(160, easing = FastOutSlowInEasing)) togetherWith
                            fadeOut(tween(110, easing = FastOutSlowInEasing))
                    },
                    label = "dockLabelText"
                ) { text ->
                    Text(
                        text = text,
                        color = palette.chalk,
                        fontFamily = ChalkFonts.Body,
                        fontSize = 13.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // Floating dashed-chalk dock container hovering in open chalkboard space (no ledge!)
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(26.dp))
                .background(palette.panel.copy(alpha = if (palette.isLight) 0.90f else 0.82f))
                .dashedChalkBorder(
                    color = palette.border,
                    cornerRadius = 26.dp,
                    strokeWidth = 1.5.dp
                )
                .onFocusChanged { if (!it.hasFocus) focusedLabel = null }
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
                        .tvChalkFocusable(
                            cornerRadius = tileCorner,
                            focusedScale = 1.12f,
                            focusedLiftDp = 4.dp,
                            unfocusedBg = if (palette.isLight) Color(0xCCFFFFFF) else palette.bg.copy(alpha = 0.86f),
                            unfocusedBorder = palette.border.copy(alpha = 0.55f),
                            focusedBorder = palette.yellow,
                            onFocused = {
                                focusedLabel = app.label
                                onFocusApp(app)
                            },
                            onLongClick = { onOpenAppOptions(app) },
                            onClick = { onLaunchApp(app) }
                        )

                    Box(modifier = tileMod, contentAlignment = Alignment.Center) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color(app.accentColor).copy(alpha = if (palette.isLight) 0.10f else 0.18f))
                        )
                        DockTileArtwork(app = app, dockStyle = dockStyle)
                    }
                }

                // Trailing All Apps tile
                item(key = "all_apps_tile") {
                    Box(
                        modifier = Modifier
                            .size(width = tileH, height = tileH)
                            .let { m ->
                                if (apps.isEmpty() && firstTileFocusRequester != null) {
                                    m.focusRequester(firstTileFocusRequester)
                                } else m
                            }
                            .tvChalkFocusable(
                                cornerRadius = tileCorner,
                                focusedScale = 1.12f,
                                focusedLiftDp = 4.dp,
                                focusedBg = palette.chalk.copy(alpha = 0.22f),
                                unfocusedBg = palette.chalk.copy(alpha = 0.10f),
                                unfocusedBorder = palette.border,
                                focusedBorder = palette.yellow,
                                onFocused = { focusedLabel = "All Apps" },
                                onClick = onOpenAllApps
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Apps,
                            contentDescription = "All Apps",
                            tint = palette.chalk,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
    }
}

@Composable
private fun DockTileArtwork(app: TvApp, dockStyle: DockStyle) {
    val palette = LocalChalkPalette.current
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
            else -> AppFallbackMonogram(app.label, palette.chalk)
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
            else -> AppFallbackMonogram(app.label, palette.chalk)
        }
    }
}

@Composable
private fun AppFallbackMonogram(label: String, tint: Color) {
    Text(
        text = label.take(2).uppercase(),
        color = tint,
        fontFamily = ChalkFonts.Title,
        fontSize = 20.sp,
        fontWeight = FontWeight.Bold
    )
}

package com.cinemaglass.launcher.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.graphicsLayer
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
    focusTargetPkgProvider: () -> String?,
    focusRequestTick: Long,
    reorderingPackage: String?,
    onFinishReorder: () -> Unit,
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

    val listState = rememberLazyListState()
    val tileRequesters = remember { mutableMapOf<String, FocusRequester>() }
    val allAppsRequester = remember { FocusRequester() }
    var activePkg by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(apps) {
        val validKeys = apps.map { it.packageName }.toSet()
        tileRequesters.keys.retainAll(validKeys)
    }

    LaunchedEffect(focusRequestTick) {
        if (focusRequestTick <= 0L) return@LaunchedEffect
        val targetPkg = reorderingPackage ?: focusTargetPkgProvider()
        val idx = if (targetPkg != null) apps.indexOfFirst { it.packageName == targetPkg } else -1
        if (idx >= 0) {
            val isVisible = listState.layoutInfo.visibleItemsInfo.any { it.index == idx }
            if (!isVisible) {
                runCatching { listState.scrollToItem(idx) }
            }
            val key = apps[idx].packageName
            runCatching { tileRequesters[key]?.requestFocus() }
        } else if (apps.isNotEmpty()) {
            runCatching { tileRequesters[apps.first().packageName]?.requestFocus() }
        } else {
            runCatching { allAppsRequester.requestFocus() }
        }
    }

    LaunchedEffect(reorderingPackage, apps) {
        val targetPkg = reorderingPackage ?: return@LaunchedEffect
        val idx = apps.indexOfFirst { it.packageName == targetPkg }
        if (idx >= 0) {
            runCatching { listState.animateScrollToItem(idx) }
            runCatching { tileRequesters[targetPkg]?.requestFocus() }
        }
    }

    val movingApp = if (reorderingPackage != null) {
        apps.firstOrNull { it.packageName == reorderingPackage }
    } else null

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(bottom = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        AnimatedVisibility(
            visible = movingApp != null,
            enter = fadeIn(tween(90)),
            exit = fadeOut(tween(80))
        ) {
            if (movingApp != null) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(GlassColors.AppleBlue.copy(alpha = 0.90f))
                            .padding(horizontal = 16.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "◀ ▶  Moving ${movingApp.label}  ·  OK to drop",
                            color = Color.White,
                            fontFamily = FontFamily.SansSerif,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }

        Box(
            modifier = Modifier.liquidGlassSurface(
                shape = RoundedCornerShape(26.dp),
                bgColor = GlassColors.PillBg
            )
        ) {
            LazyRow(
                state = listState,
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                itemsIndexed(apps, key = { _, app -> app.packageName }) { _, app ->
                    val isGrabbed = app.packageName == reorderingPackage
                    val isTileActive = app.packageName == activePkg || isGrabbed
                    val requester = tileRequesters.getOrPut(app.packageName) { FocusRequester() }
                    val haloAlpha by animateFloatAsState(
                        targetValue = if (isTileActive && app.accentArgb != null) 0.42f else 0f,
                        animationSpec = tween(durationMillis = 150, easing = FastOutSlowInEasing),
                        label = "dockHaloAlpha"
                    )
                    val liftY by animateFloatAsState(
                        targetValue = if (isGrabbed) -8f else if (isTileActive) -4f else 0f,
                        animationSpec = tween(durationMillis = 120, easing = FastOutSlowInEasing),
                        label = "dockTileLift"
                    )

                    // Fixed layout slot size prevents neighboring tiles & dock pill from jumping when focus moves
                    Box(
                        modifier = Modifier
                            .animateItem(
                                fadeInSpec = null,
                                placementSpec = tween(durationMillis = 140, easing = FastOutSlowInEasing),
                                fadeOutSpec = null
                            )
                            .size(width = tileW, height = tileH)
                            .graphicsLayer {
                                translationY = liftY
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        if (app.accentArgb != null && haloAlpha > 0.01f) {
                            val haloColor = Color(app.accentArgb)
                            Box(
                                modifier = Modifier
                                    .matchParentSize()
                                    .graphicsLayer {
                                        scaleX = 1.36f
                                        scaleY = 1.30f
                                        alpha = haloAlpha
                                    }
                                    .background(
                                        brush = Brush.radialGradient(
                                            0.0f to haloColor,
                                            0.58f to haloColor.copy(alpha = 0.28f),
                                            1.0f to Color.Transparent
                                        ),
                                        shape = RoundedCornerShape(22.dp)
                                    )
                            )
                        }

                        val tileMod = Modifier
                            .fillMaxSize()
                            .focusRequester(requester)
                            .tvGlassFocusable(
                                cornerRadius = 15.dp,
                                focusedScale = if (isGrabbed) 1.12f else 1.09f,
                                unfocusedBg = GlassColors.TileBg,
                                showFocusSheen = true,
                                focusedBorderColor = if (isGrabbed) GlassColors.AppleBlue else Color.Unspecified,
                                onFocused = {
                                    activePkg = app.packageName
                                    onFocusApp(app)
                                },
                                onLongClick = { if (reorderingPackage == null) onOpenAppOptions(app) },
                                onClick = {
                                    if (reorderingPackage != null) onFinishReorder()
                                    else onLaunchApp(app)
                                }
                            )

                        Box(modifier = tileMod, contentAlignment = Alignment.Center) {
                            DockTileArtwork(app = app, dockStyle = dockStyle)
                        }
                    }
                }

                item(key = "all_apps_tile") {
                    Box(
                        modifier = Modifier
                            .size(width = tileH, height = tileH)
                            .focusRequester(allAppsRequester)
                            .tvGlassFocusable(
                                cornerRadius = 15.dp,
                                focusedScale = 1.09f,
                                focusedBg = Color(0x36FFFFFF),
                                unfocusedBg = Color(0x1EFFFFFF),
                                showFocusSheen = true,
                                onFocused = { activePkg = null },
                                onClick = {
                                    if (reorderingPackage != null) onFinishReorder()
                                    else onOpenAllApps()
                                }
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

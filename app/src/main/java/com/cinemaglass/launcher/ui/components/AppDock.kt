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
    val tileW = if (dockStyle == DockStyle.BANNERS) 116.dp else 68.dp
    val tileH = if (dockStyle == DockStyle.BANNERS) 66.dp else 68.dp

    val listState = rememberLazyListState()
    val tileRequesters = remember { mutableMapOf<String, FocusRequester>() }
    val allAppsRequester = remember { FocusRequester() }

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
                shape = RoundedCornerShape(28.dp),
                bgColor = GlassColors.PillBg
            )
        ) {
            LazyRow(
                state = listState,
                contentPadding = PaddingValues(start = 22.dp, end = 22.dp, top = 16.dp, bottom = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                itemsIndexed(apps, key = { _, app -> app.packageName }) { _, app ->
                    val isGrabbed = app.packageName == reorderingPackage
                    val requester = tileRequesters.getOrPut(app.packageName) { FocusRequester() }
                    var tileFocused by remember { mutableStateOf(false) }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.let { m ->
                            if (reorderingPackage != null) {
                                m.animateItem(
                                    fadeInSpec = null,
                                    placementSpec = tween(durationMillis = 120, easing = FastOutSlowInEasing),
                                    fadeOutSpec = null
                                )
                            } else m
                        }
                    ) {
                        Box(
                            modifier = Modifier
                                .size(width = tileW, height = tileH)
                                .focusRequester(requester)
                                .tvGlassFocusable(
                                    cornerRadius = 15.dp,
                                    focusedScale = if (isGrabbed) 1.11f else 1.08f,
                                    unfocusedBg = GlassColors.TileBg,
                                    showFocusBorder = isGrabbed,
                                    showFocusSheen = true,
                                    focusedBorderColor = if (isGrabbed) GlassColors.AppleBlue else Color.Unspecified,
                                    onFocusChanged = { focused -> tileFocused = focused },
                                    onFocused = { onFocusApp(app) },
                                    onLongClick = { if (reorderingPackage == null) onOpenAppOptions(app) },
                                    onClick = {
                                        if (reorderingPackage != null) onFinishReorder()
                                        else onLaunchApp(app)
                                    }
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            DockTileArtwork(app = app, dockStyle = dockStyle)
                        }
                        Box(
                            modifier = Modifier
                                .size(4.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .background(
                                    when {
                                        isGrabbed -> GlassColors.AppleBlue
                                        tileFocused -> Color.White.copy(alpha = 0.92f)
                                        else -> Color.Transparent
                                    }
                                )
                        )
                    }
                }

                item(key = "all_apps_tile") {
                    var allAppsFocused by remember { mutableStateOf(false) }
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(width = tileH, height = tileH)
                                .focusRequester(allAppsRequester)
                                .tvGlassFocusable(
                                    cornerRadius = 15.dp,
                                    focusedScale = 1.08f,
                                    focusedBg = Color(0x36FFFFFF),
                                    unfocusedBg = Color(0x1EFFFFFF),
                                    showFocusBorder = false,
                                    showFocusSheen = true,
                                    onFocusChanged = { focused -> allAppsFocused = focused },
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
                        Box(
                            modifier = Modifier
                                .size(4.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .background(if (allAppsFocused) Color.White.copy(alpha = 0.92f) else Color.Transparent)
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
                modifier = Modifier.fillMaxSize().padding(6.dp)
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
                modifier = Modifier.fillMaxSize().padding(5.dp)
            )
            app.tvBanner != null -> Image(
                bitmap = app.tvBanner,
                contentDescription = app.label,
                contentScale = ContentScale.Fit,
                filterQuality = FilterQuality.Medium,
                modifier = Modifier.fillMaxSize().padding(3.dp)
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

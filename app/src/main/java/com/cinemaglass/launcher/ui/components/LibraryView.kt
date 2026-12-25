package com.cinemaglass.launcher.ui.components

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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.cinemaglass.launcher.model.WatchNextItem
import com.cinemaglass.launcher.model.WatchNextState
import com.cinemaglass.launcher.ui.theme.GlassColors
import com.cinemaglass.launcher.ui.theme.tvGlassFocusable

@Composable
fun LibraryView(
    watchNextState: WatchNextState,
    onLaunchItem: (WatchNextItem) -> Unit,
    onOpenDetails: (WatchNextItem) -> Unit,
    onOpenStockGoogleTv: () -> Unit,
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
                text = "Library",
                color = GlassColors.TextPrimary,
                fontFamily = FontFamily.SansSerif,
                fontSize = 28.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = (-0.5).sp
            )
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
                Text(
                    text = "Google TV Library",
                    color = GlassColors.TextPrimary,
                    fontFamily = FontFamily.SansSerif,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
        Spacer(modifier = Modifier.height(18.dp))

        when (watchNextState) {
            is WatchNextState.Loaded -> {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(4),
                    contentPadding = PaddingValues(bottom = 16.dp, top = 6.dp, start = 4.dp, end = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp),
                    horizontalArrangement = Arrangement.spacedBy(18.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(watchNextState.items, key = { it.id }) { item ->
                        Column {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(16f / 9f)
                                    .tvGlassFocusable(
                                        cornerRadius = 18.dp,
                                        focusedScale = 1.06f,
                                        unfocusedBg = GlassColors.TileBg,
                                        showFocusSheen = true,
                                        onLongClick = { onOpenDetails(item) },
                                        onClick = { onLaunchItem(item) }
                                    )
                            ) {
                                if (!item.posterUri.isNullOrBlank()) {
                                    AsyncImage(
                                        model = item.posterUri,
                                        contentDescription = item.title,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            Brush.verticalGradient(
                                                0.5f to Color.Transparent,
                                                1.0f to Color(0xBB070A12)
                                            )
                                        )
                                )
                                if (item.progressFraction > 0f) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.BottomStart)
                                            .fillMaxWidth()
                                            .height(3.dp)
                                            .background(Color(0x40FFFFFF))
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth(item.progressFraction)
                                                .height(3.dp)
                                                .background(GlassColors.ActivePill)
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(7.dp))
                            Text(
                                text = item.title,
                                color = GlassColors.TextPrimary,
                                fontFamily = FontFamily.SansSerif,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            val sub = listOfNotNull(
                                item.providerLabel.takeIf { it.isNotBlank() },
                                item.remainingLabel.takeIf { it.isNotBlank() }
                            ).joinToString(" · ")
                            if (sub.isNotBlank()) {
                                Text(
                                    text = sub,
                                    color = GlassColors.TextSecondary,
                                    fontFamily = FontFamily.SansSerif,
                                    fontSize = 11.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            is WatchNextState.PermissionRestricted -> {
                EmptyLibraryMessage(
                    title = "Watch Next Access Restricted",
                    body = "Grant permission once via ADB:\n\nadb shell pm grant com.cinemaglass.launcher com.android.providers.tv.permission.READ_EPG_DATA",
                    ctaLabel = "Open Google TV Library",
                    onCta = onOpenStockGoogleTv
                )
            }

            is WatchNextState.Empty -> {
                EmptyLibraryMessage(
                    title = "Nothing Queued Yet",
                    body = "Shows from apps that publish to Android TV Watch Next appear here.",
                    ctaLabel = "Open Google TV Library",
                    onCta = onOpenStockGoogleTv
                )
            }
        }
    }
}

@Composable
private fun EmptyLibraryMessage(
    title: String,
    body: String,
    ctaLabel: String,
    onCta: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(
            modifier = Modifier.widthIn(max = 520.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = title,
                color = GlassColors.TextPrimary,
                fontFamily = FontFamily.SansSerif,
                fontSize = 22.sp,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = body,
                color = GlassColors.TextSecondary,
                fontFamily = FontFamily.SansSerif,
                fontSize = 13.sp,
                lineHeight = 19.sp,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(20.dp))
            Box(
                modifier = Modifier
                    .height(40.dp)
                    .tvGlassFocusable(
                        cornerRadius = 999.dp,
                        focusedBg = Color.White,
                        unfocusedBg = GlassColors.ActivePill,
                        showUnfocusedBorder = false,
                        showFocusSheen = false,
                        onClick = onCta
                    )
                    .padding(horizontal = 24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = ctaLabel,
                    color = GlassColors.TextOnLight,
                    fontFamily = FontFamily.SansSerif,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

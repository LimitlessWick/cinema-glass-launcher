package com.cinemaglass.launcher.ui.components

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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.cinemaglass.launcher.model.WatchNextItem
import com.cinemaglass.launcher.model.WatchNextState
import com.cinemaglass.launcher.ui.theme.ChalkColors
import com.cinemaglass.launcher.ui.theme.ChalkFonts
import com.cinemaglass.launcher.ui.theme.ChalkUnderline
import com.cinemaglass.launcher.ui.theme.tvFastFocusable

@Composable
fun LibraryView(
    watchNextState: WatchNextState,
    onLaunchItem: (WatchNextItem) -> Unit,
    onOpenDetails: (WatchNextItem) -> Unit,
    onOpenStockGoogleTv: () -> Unit,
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
                    text = "Library",
                    color = ChalkColors.Chalk,
                    fontFamily = ChalkFonts.Title,
                    fontSize = 30.sp,
                    lineHeight = 32.sp
                )
                ChalkUnderline(width = 52.dp, height = 2.5.dp)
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
                Text(
                    text = "Google TV Library",
                    color = ChalkColors.Chalk,
                    fontFamily = ChalkFonts.Body,
                    fontSize = 14.sp
                )
            }
        }
        Spacer(modifier = Modifier.height(14.dp))

        when (watchNextState) {
            is WatchNextState.Loaded -> {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(4),
                    contentPadding = PaddingValues(bottom = 12.dp, top = 4.dp, start = 2.dp, end = 2.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(watchNextState.items, key = { it.id }) { item ->
                        Column {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(16f / 9f)
                                    .tvFastFocusable(
                                        cornerRadius = 14.dp,
                                        focusedScale = 1.05f,
                                        unfocusedBg = ChalkColors.TileBg,
                                        focusedBorder = ChalkColors.Accent,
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
                                                1.0f to Color(0xCC070F22)
                                            )
                                        )
                                )
                                if (item.progressFraction > 0f) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.BottomStart)
                                            .fillMaxWidth()
                                            .height(3.dp)
                                            .background(Color(0x44E6ECFB))
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth(item.progressFraction)
                                                .height(3.dp)
                                                .background(ChalkColors.Accent)
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = item.title,
                                color = ChalkColors.Chalk,
                                fontFamily = ChalkFonts.Body,
                                fontSize = 14.sp,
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
                                    color = ChalkColors.ChalkMuted,
                                    fontFamily = ChalkFonts.Body,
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
                color = ChalkColors.Chalk,
                fontFamily = ChalkFonts.Title,
                fontSize = 26.sp,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            ChalkUnderline(width = 58.dp, height = 2.5.dp)
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = body,
                color = ChalkColors.ChalkMuted,
                fontFamily = ChalkFonts.Body,
                fontSize = 13.sp,
                lineHeight = 19.sp,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(18.dp))
            Box(
                modifier = Modifier
                    .tvFastFocusable(
                        cornerRadius = 999.dp,
                        focusedBg = Color.White,
                        unfocusedBg = ChalkColors.Chalk,
                        unfocusedBorder = Color.Transparent,
                        focusedBorder = ChalkColors.Accent,
                        onClick = onCta
                    )
                    .padding(horizontal = 22.dp, vertical = 9.dp)
            ) {
                Text(
                    text = ctaLabel,
                    color = ChalkColors.Bg,
                    fontFamily = ChalkFonts.Body,
                    fontSize = 14.sp
                )
            }
        }
    }
}

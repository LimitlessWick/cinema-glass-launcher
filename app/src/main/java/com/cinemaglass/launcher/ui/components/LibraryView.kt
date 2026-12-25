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
import com.cinemaglass.launcher.ui.theme.ChalkBadge
import com.cinemaglass.launcher.ui.theme.ChalkFonts
import com.cinemaglass.launcher.ui.theme.ChalkUnderline
import com.cinemaglass.launcher.ui.theme.LocalChalkPalette
import com.cinemaglass.launcher.ui.theme.dashedChalkBorder
import com.cinemaglass.launcher.ui.theme.tvChalkFocusable

@Composable
fun LibraryView(
    watchNextState: WatchNextState,
    onLaunchItem: (WatchNextItem) -> Unit,
    onOpenDetails: (WatchNextItem) -> Unit,
    onOpenStockGoogleTv: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalChalkPalette.current
    Column(
        modifier = modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(24.dp))
            .background(palette.panel.copy(alpha = if (palette.isLight) 0.90f else 0.84f))
            .dashedChalkBorder(
                color = palette.border,
                cornerRadius = 24.dp,
                strokeWidth = 1.5.dp
            )
            .padding(horizontal = 26.dp, vertical = 20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Library & Watch Next",
                        color = palette.chalk,
                        fontFamily = ChalkFonts.Title,
                        fontSize = 30.sp,
                        lineHeight = 32.sp
                    )
                    ChalkBadge(text = "OFF HOME", accentColor = palette.yellow)
                }
                Spacer(modifier = Modifier.height(3.dp))
                ChalkUnderline(color = palette.yellow, width = 72.dp, height = 2.5.dp)
            }
            Box(
                modifier = Modifier
                    .tvChalkFocusable(
                        cornerRadius = 999.dp,
                        focusedBg = palette.chalk.copy(alpha = 0.16f),
                        unfocusedBg = palette.panel.copy(alpha = 0.65f),
                        onClick = onOpenStockGoogleTv
                    )
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Google TV Library",
                    color = palette.chalk,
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
                        Column(modifier = Modifier.animateItem()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(16f / 9f)
                                    .tvChalkFocusable(
                                        cornerRadius = 14.dp,
                                        focusedScale = 1.06f,
                                        focusedLiftDp = 3.dp,
                                        unfocusedBg = palette.bg.copy(alpha = 0.85f),
                                        unfocusedBorder = palette.border,
                                        focusedBorder = palette.yellow,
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
                                                0.45f to Color.Transparent,
                                                1.0f to palette.bg.copy(alpha = 0.85f)
                                            )
                                        )
                                )
                                if (item.progressFraction > 0f) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.BottomStart)
                                            .fillMaxWidth()
                                            .height(3.5.dp)
                                            .background(palette.chalk.copy(alpha = 0.28f))
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth(item.progressFraction)
                                                .height(3.5.dp)
                                                .background(palette.yellow)
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = item.title,
                                color = palette.chalk,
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
                                    color = palette.chalkMuted,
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
                    body = "On this Google TV version, Watch Next requires a one-time ADB permission grant:\n\nadb shell pm grant com.cinemaglass.launcher com.android.providers.tv.permission.READ_EPG_DATA",
                    ctaLabel = "Open Google TV Library",
                    onCta = onOpenStockGoogleTv
                )
            }

            is WatchNextState.Empty -> {
                EmptyLibraryMessage(
                    title = "Nothing Queued Yet",
                    body = "Shows you start in apps that publish to Android TV Watch Next (like Plex, Prime Video, Disney+, or Hulu) appear right here — keeping your Home screen clean and calm.",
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
    val palette = LocalChalkPalette.current
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(
            modifier = Modifier.widthIn(max = 540.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = title,
                color = palette.chalk,
                fontFamily = ChalkFonts.Title,
                fontSize = 28.sp,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            ChalkUnderline(color = palette.yellow, width = 64.dp, height = 2.5.dp)
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = body,
                color = palette.chalkMuted,
                fontFamily = ChalkFonts.Body,
                fontSize = 13.sp,
                lineHeight = 20.sp,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(20.dp))
            Box(
                modifier = Modifier
                    .tvChalkFocusable(
                        cornerRadius = 999.dp,
                        focusedBg = palette.chalk,
                        unfocusedBg = palette.chalk.copy(alpha = 0.90f),
                        unfocusedBorder = Color.Transparent,
                        dashed = false,
                        onClick = onCta
                    )
                    .padding(horizontal = 24.dp, vertical = 10.dp)
            ) {
                Text(
                    text = ctaLabel,
                    color = palette.bg,
                    fontFamily = ChalkFonts.Body,
                    fontSize = 14.sp
                )
            }
        }
    }
}

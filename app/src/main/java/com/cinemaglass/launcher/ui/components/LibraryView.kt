package com.cinemaglass.launcher.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.cinemaglass.launcher.model.WatchNextItem
import com.cinemaglass.launcher.model.WatchNextState
import com.cinemaglass.launcher.ui.theme.CinemaColors
import com.cinemaglass.launcher.ui.theme.CinemaFonts
import com.cinemaglass.launcher.ui.theme.tvGlassFocusable

@Composable
fun LibraryView(
    watchNextState: WatchNextState,
    onLaunchItem: (WatchNextItem) -> Unit,
    onOpenStockGoogleTv: () -> Unit,
    modifier: Modifier = Modifier
) {
    val panelShape = RoundedCornerShape(22.dp)
    Column(
        modifier = modifier
            .fillMaxSize()
            .clip(panelShape)
            .background(Color(0x9A0D1016), panelShape)
            .border(1.dp, CinemaColors.Hairline, panelShape)
            .padding(horizontal = 24.dp, vertical = 18.dp)
    ) {
        Text(
            text = "LIBRARY  ·  WATCH NEXT",
            color = CinemaColors.Ivory.copy(alpha = 0.85f),
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 1.6.sp
        )
        Spacer(modifier = Modifier.height(14.dp))

        when (watchNextState) {
            is WatchNextState.Loaded -> {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(4),
                    contentPadding = PaddingValues(bottom = 12.dp, top = 4.dp),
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
                                    .tvGlassFocusable(
                                        shape = RoundedCornerShape(14.dp),
                                        focusedScale = 1.06f,
                                        unfocusedBg = Color(0xFF141820),
                                        unfocusedBorder = Color(0x26FFFFFF),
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
                                                1.0f to Color(0xCC06080C)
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
                                                .background(CinemaColors.Ivory)
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = item.title,
                                color = CinemaColors.Ivory,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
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
                                    color = CinemaColors.IvoryMuted,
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
                    body = "Shows you start in apps that publish to Android TV Watch Next (like Plex, Prime Video, Disney+, or Hulu) appear here automatically. Your Google Watchlist stays one click away in Stock Google TV.",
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
                color = CinemaColors.Ivory,
                fontFamily = CinemaFonts.DisplaySerif,
                fontSize = 26.sp,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = body,
                color = CinemaColors.IvoryMuted,
                fontSize = 13.sp,
                lineHeight = 20.sp,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(20.dp))
            Box(
                modifier = Modifier
                    .tvGlassFocusable(
                        shape = RoundedCornerShape(999.dp),
                        focusedBg = Color(0x45FFFFFF),
                        unfocusedBg = Color(0x28FFFFFF),
                        unfocusedBorder = Color(0x3DFFFFFF),
                        onClick = onCta
                    )
                    .padding(horizontal = 22.dp, vertical = 10.dp)
            ) {
                Text(
                    text = ctaLabel,
                    color = CinemaColors.Ivory,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

package com.cinemaglass.launcher.ui.components

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cinemaglass.launcher.model.AppsFilter
import com.cinemaglass.launcher.model.TvApp
import com.cinemaglass.launcher.ui.theme.ChalkBadge
import com.cinemaglass.launcher.ui.theme.ChalkFonts
import com.cinemaglass.launcher.ui.theme.ChalkUnderline
import com.cinemaglass.launcher.ui.theme.LocalChalkPalette
import com.cinemaglass.launcher.ui.theme.dashedChalkBorder
import com.cinemaglass.launcher.ui.theme.tvChalkFocusable

@Composable
fun AppsDrawerView(
    apps: List<TvApp>,
    pinnedPackages: Set<String>,
    activeFilter: AppsFilter,
    onSelectFilter: (AppsFilter) -> Unit,
    onLaunchApp: (TvApp) -> Unit,
    onOpenAppOptions: (TvApp) -> Unit,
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
                        text = "All Apps",
                        color = palette.chalk,
                        fontFamily = ChalkFonts.Title,
                        fontSize = 30.sp,
                        lineHeight = 32.sp
                    )
                    ChalkBadge(text = "${apps.size}", accentColor = palette.blue)
                }
                Spacer(modifier = Modifier.height(3.dp))
                ChalkUnderline(color = palette.yellow, width = 56.dp, height = 2.5.dp)
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Hold OK or press Menu to pin, reorder, or hide",
                    color = palette.chalkMuted,
                    fontFamily = ChalkFonts.Body,
                    fontSize = 12.sp
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AppsFilter.entries.forEach { filter ->
                    val selected = filter == activeFilter
                    Box(
                        modifier = Modifier
                            .tvChalkFocusable(
                                cornerRadius = 999.dp,
                                focusedScale = 1.06f,
                                focusedLiftDp = 1.dp,
                                focusedBg = if (selected) palette.chalk else palette.chalk.copy(alpha = 0.16f),
                                unfocusedBg = if (selected) palette.chalk else palette.panel.copy(alpha = 0.65f),
                                unfocusedBorder = if (selected) palette.chalk else palette.border,
                                focusedBorder = palette.yellow,
                                dashed = !selected,
                                onClick = { onSelectFilter(filter) }
                            )
                            .padding(horizontal = 15.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = filter.label,
                            color = if (selected) palette.bg else palette.chalk,
                            fontFamily = ChalkFonts.Body,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        if (apps.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    text = "No apps found in this category.",
                    color = palette.chalkMuted,
                    fontFamily = ChalkFonts.Body,
                    fontSize = 15.sp
                )
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(5),
                contentPadding = PaddingValues(bottom = 12.dp, top = 6.dp, start = 2.dp, end = 2.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(apps, key = { it.packageName }) { app ->
                    val isPinned = app.packageName in pinnedPackages
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.animateItem()
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(16f / 9f)
                                .tvChalkFocusable(
                                    cornerRadius = 14.dp,
                                    focusedScale = 1.07f,
                                    focusedLiftDp = 3.dp,
                                    unfocusedBg = if (palette.isLight) Color(0xCCFFFFFF) else palette.bg.copy(alpha = 0.86f),
                                    unfocusedBorder = palette.border.copy(alpha = 0.65f),
                                    focusedBorder = palette.yellow,
                                    onLongClick = { onOpenAppOptions(app) },
                                    onClick = { onLaunchApp(app) }
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Color(app.accentColor).copy(alpha = if (palette.isLight) 0.10f else 0.16f))
                            )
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
                                    modifier = Modifier.fillMaxSize().padding(14.dp)
                                )
                                else -> Text(
                                    text = app.label.take(2).uppercase(),
                                    color = palette.chalk,
                                    fontFamily = ChalkFonts.Title,
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            if (isPinned) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(6.dp)
                                        .clip(RoundedCornerShape(999.dp))
                                        .background(palette.panel.copy(alpha = 0.88f))
                                        .dashedChalkBorder(
                                            color = palette.yellow.copy(alpha = 0.8f),
                                            cornerRadius = 999.dp,
                                            strokeWidth = 1.dp,
                                            dashDp = 3.dp,
                                            gapDp = 2.dp
                                        )
                                        .padding(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.PushPin,
                                        contentDescription = "Pinned",
                                        tint = palette.yellow,
                                        modifier = Modifier.size(12.dp)
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = app.label,
                            color = palette.chalk.copy(alpha = 0.92f),
                            fontFamily = ChalkFonts.Body,
                            fontSize = 13.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

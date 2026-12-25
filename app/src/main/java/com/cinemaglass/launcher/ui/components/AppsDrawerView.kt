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
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cinemaglass.launcher.model.AppsFilter
import com.cinemaglass.launcher.model.TvApp
import com.cinemaglass.launcher.ui.theme.GlassColors
import com.cinemaglass.launcher.ui.theme.liquidGlassSurface
import com.cinemaglass.launcher.ui.theme.tvGlassFocusable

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
            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Apps",
                    color = GlassColors.TextPrimary,
                    fontFamily = FontFamily.SansSerif,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = (-0.5).sp
                )
                Text(
                    text = "${apps.size}",
                    color = GlassColors.TextSecondary,
                    fontFamily = FontFamily.SansSerif,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
            }

            // Segmented Liquid Glass filter pill
            Row(
                modifier = Modifier
                    .liquidGlassSurface(CircleShape, GlassColors.PillBg)
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                AppsFilter.entries.forEach { filter ->
                    val selected = filter == activeFilter
                    Box(
                        modifier = Modifier
                            .height(30.dp)
                            .tvGlassFocusable(
                                cornerRadius = 999.dp,
                                focusedScale = 1.04f,
                                focusedBg = if (selected) GlassColors.ActivePill else Color(0x28FFFFFF),
                                unfocusedBg = if (selected) GlassColors.ActivePill else Color.Transparent,
                                showUnfocusedBorder = false,
                                showFocusSheen = false,
                                onClick = { onSelectFilter(filter) }
                            )
                            .padding(horizontal = 14.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = filter.label,
                            color = if (selected) GlassColors.TextOnLight else GlassColors.TextSecondary,
                            fontFamily = FontFamily.SansSerif,
                            fontSize = 12.sp,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        if (apps.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    text = "No apps found",
                    color = GlassColors.TextSecondary,
                    fontFamily = FontFamily.SansSerif,
                    fontSize = 15.sp
                )
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(5),
                contentPadding = PaddingValues(bottom = 16.dp, top = 6.dp, start = 4.dp, end = 4.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp),
                horizontalArrangement = Arrangement.spacedBy(18.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(apps, key = { it.packageName }) { app ->
                    val isPinned = app.packageName in pinnedPackages
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(16f / 9f)
                                .tvGlassFocusable(
                                    cornerRadius = 16.dp,
                                    focusedScale = 1.08f,
                                    unfocusedBg = GlassColors.TileBg,
                                    showFocusSheen = true,
                                    onLongClick = { onOpenAppOptions(app) },
                                    onClick = { onLaunchApp(app) }
                                ),
                            contentAlignment = Alignment.Center
                        ) {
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
                                    modifier = Modifier.fillMaxSize().padding(14.dp)
                                )
                                else -> Text(
                                    text = app.label.take(2).uppercase(),
                                    color = GlassColors.TextPrimary,
                                    fontFamily = FontFamily.SansSerif,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            if (isPinned) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(7.dp)
                                        .clip(CircleShape)
                                        .background(Color(0x990A0D14))
                                        .padding(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.PushPin,
                                        contentDescription = "Pinned",
                                        tint = GlassColors.TextPrimary.copy(alpha = 0.9f),
                                        modifier = Modifier.size(11.dp)
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(7.dp))
                        Text(
                            text = app.label,
                            color = GlassColors.TextPrimary.copy(alpha = 0.88f),
                            fontFamily = FontFamily.SansSerif,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

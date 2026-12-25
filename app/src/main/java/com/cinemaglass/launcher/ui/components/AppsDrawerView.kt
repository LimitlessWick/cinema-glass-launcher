package com.cinemaglass.launcher.ui.components

import androidx.compose.foundation.Image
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cinemaglass.launcher.model.AppsFilter
import com.cinemaglass.launcher.model.TvApp
import com.cinemaglass.launcher.ui.theme.ChalkColors
import com.cinemaglass.launcher.ui.theme.ChalkFonts
import com.cinemaglass.launcher.ui.theme.ChalkUnderline
import com.cinemaglass.launcher.ui.theme.tvFastFocusable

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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Apps",
                        color = ChalkColors.Chalk,
                        fontFamily = ChalkFonts.Title,
                        fontSize = 30.sp,
                        lineHeight = 32.sp
                    )
                    Text(
                        text = "${apps.size}",
                        color = ChalkColors.ChalkMuted,
                        fontFamily = ChalkFonts.Body,
                        fontSize = 14.sp
                    )
                }
                ChalkUnderline(width = 48.dp, height = 2.5.dp)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AppsFilter.entries.forEach { filter ->
                    val selected = filter == activeFilter
                    Box(
                        modifier = Modifier
                            .tvFastFocusable(
                                cornerRadius = 999.dp,
                                focusedScale = 1.05f,
                                focusedBg = if (selected) ChalkColors.Chalk else Color(0x28E6ECFB),
                                unfocusedBg = if (selected) ChalkColors.Chalk else ChalkColors.TileBg,
                                unfocusedBorder = if (selected) Color.Transparent else ChalkColors.Border,
                                focusedBorder = ChalkColors.Accent,
                                onClick = { onSelectFilter(filter) }
                            )
                            .padding(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = filter.label,
                            color = if (selected) ChalkColors.Bg else ChalkColors.Chalk,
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
                    text = "No apps found.",
                    color = ChalkColors.ChalkMuted,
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
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(16f / 9f)
                                .tvFastFocusable(
                                    cornerRadius = 14.dp,
                                    focusedScale = 1.06f,
                                    unfocusedBg = ChalkColors.TileBg,
                                    unfocusedBorder = ChalkColors.Border,
                                    focusedBorder = ChalkColors.Accent,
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
                                    color = ChalkColors.Chalk,
                                    fontFamily = ChalkFonts.Title,
                                    fontSize = 22.sp
                                )
                            }
                            if (isPinned) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(6.dp)
                                        .clip(RoundedCornerShape(999.dp))
                                        .background(ChalkColors.PanelSolid)
                                        .padding(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.PushPin,
                                        contentDescription = "Pinned",
                                        tint = ChalkColors.Accent,
                                        modifier = Modifier.size(12.dp)
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = app.label,
                            color = ChalkColors.Chalk,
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

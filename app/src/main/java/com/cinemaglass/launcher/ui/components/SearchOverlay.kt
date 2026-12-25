package com.cinemaglass.launcher.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cinemaglass.launcher.model.TvApp
import com.cinemaglass.launcher.model.WatchNextItem
import com.cinemaglass.launcher.ui.theme.ChalkFonts
import com.cinemaglass.launcher.ui.theme.ChalkUnderline
import com.cinemaglass.launcher.ui.theme.LocalChalkPalette
import com.cinemaglass.launcher.ui.theme.dashedChalkBorder
import com.cinemaglass.launcher.ui.theme.tvChalkFocusable

@Composable
fun SearchOverlayCard(
    query: String,
    apps: List<TvApp>,
    watchNextItems: List<WatchNextItem>,
    onQueryChange: (String) -> Unit,
    onVoiceSearch: () -> Unit,
    onLaunchApp: (TvApp) -> Unit,
    onLaunchWatchNext: (WatchNextItem) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalChalkPalette.current
    val micFocus = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        runCatching { micFocus.requestFocus() }
    }

    val q = query.trim().lowercase()
    val matchedApps = apps.filter { q.isEmpty() || it.label.lowercase().contains(q) }.take(8)
    val matchedShows = watchNextItems.filter {
        q.isEmpty() || it.title.lowercase().contains(q) || it.providerLabel.lowercase().contains(q)
    }.take(6)

    Column(
        modifier = modifier
            .width(740.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(palette.panel.copy(alpha = if (palette.isLight) 0.96f else 0.94f))
            .dashedChalkBorder(
                color = palette.border,
                cornerRadius = 24.dp,
                strokeWidth = 1.5.dp
            )
            .clickable(enabled = false, onClick = {})
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Search & Voice bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(palette.bg.copy(alpha = 0.72f))
                .dashedChalkBorder(
                    color = palette.border,
                    cornerRadius = 16.dp,
                    strokeWidth = 1.25.dp
                )
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(Icons.Rounded.Search, contentDescription = null, tint = palette.chalkMuted, modifier = Modifier.size(20.dp))
            Box(modifier = Modifier.weight(1f)) {
                if (query.isEmpty()) {
                    Text(
                        text = "Filter apps & Watch Next, or tap Hey Google…",
                        color = palette.chalkMuted.copy(alpha = 0.75f),
                        fontFamily = ChalkFonts.Body,
                        fontSize = 15.sp
                    )
                }
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    cursorBrush = SolidColor(palette.yellow),
                    textStyle = TextStyle(
                        color = palette.chalk,
                        fontFamily = ChalkFonts.Body,
                        fontSize = 15.sp
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
            Row(
                modifier = Modifier
                    .focusRequester(micFocus)
                    .tvChalkFocusable(
                        cornerRadius = 999.dp,
                        focusedScale = 1.07f,
                        focusedLiftDp = 1.dp,
                        focusedBg = palette.chalk,
                        unfocusedBg = palette.chalk.copy(alpha = 0.90f),
                        unfocusedBorder = Color.Transparent,
                        dashed = false,
                        onClick = onVoiceSearch
                    )
                    .padding(horizontal = 14.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(Icons.Rounded.Mic, contentDescription = "Hey Google", tint = palette.bg, modifier = Modifier.size(16.dp))
                Text("Voice", color = palette.bg, fontFamily = ChalkFonts.Body, fontSize = 13.sp)
            }
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .tvChalkFocusable(
                        isCircle = true,
                        focusedScale = 1.1f,
                        focusedLiftDp = 1.dp,
                        focusedBg = palette.chalk.copy(alpha = 0.22f),
                        unfocusedBg = palette.chalk.copy(alpha = 0.10f),
                        onClick = onClose
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Close, contentDescription = "Close", tint = palette.chalk, modifier = Modifier.size(18.dp))
            }
        }

        // Results columns
        Row(
            modifier = Modifier.fillMaxWidth().heightIn(max = 360.dp),
            horizontalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "APPS",
                    color = palette.chalk,
                    fontFamily = ChalkFonts.Title,
                    fontSize = 20.sp
                )
                ChalkUnderline(color = palette.blue, width = 38.dp, height = 2.dp)
                Spacer(modifier = Modifier.height(10.dp))
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(matchedApps, key = { it.packageName }) { app ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .tvChalkFocusable(
                                    cornerRadius = 12.dp,
                                    focusedScale = 1.03f,
                                    focusedLiftDp = 1.dp,
                                    focusedBg = palette.chalk.copy(alpha = 0.14f),
                                    unfocusedBg = palette.bg.copy(alpha = 0.55f),
                                    onClick = { onLaunchApp(app) }
                                )
                                .padding(horizontal = 12.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            val bmp = app.squareIcon ?: app.tvBanner
                            if (bmp != null) {
                                Image(
                                    bitmap = bmp.asImageBitmap(),
                                    contentDescription = null,
                                    contentScale = ContentScale.Fit,
                                    filterQuality = FilterQuality.High,
                                    modifier = Modifier.size(30.dp).clip(RoundedCornerShape(7.dp))
                                )
                            }
                            Text(app.label, color = palette.chalk, fontFamily = ChalkFonts.Body, fontSize = 14.sp)
                        }
                    }
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "WATCH NEXT",
                    color = palette.chalk,
                    fontFamily = ChalkFonts.Title,
                    fontSize = 20.sp
                )
                ChalkUnderline(color = palette.pink, width = 62.dp, height = 2.dp)
                Spacer(modifier = Modifier.height(10.dp))
                if (matchedShows.isEmpty()) {
                    Text(
                        text = if (q.isEmpty()) "No Watch Next items yet" else "No matching titles",
                        color = palette.chalkMuted,
                        fontFamily = ChalkFonts.Body,
                        fontSize = 13.sp
                    )
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(matchedShows, key = { it.id }) { item ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .tvChalkFocusable(
                                        cornerRadius = 12.dp,
                                        focusedScale = 1.03f,
                                        focusedLiftDp = 1.dp,
                                        focusedBg = palette.chalk.copy(alpha = 0.14f),
                                        unfocusedBg = palette.bg.copy(alpha = 0.55f),
                                        onClick = { onLaunchWatchNext(item) }
                                    )
                                    .padding(horizontal = 12.dp, vertical = 9.dp)
                            ) {
                                Text(item.title, color = palette.chalk, fontFamily = ChalkFonts.Body, fontSize = 14.sp)
                                if (item.providerLabel.isNotBlank()) {
                                    Text(item.providerLabel, color = palette.chalkMuted, fontFamily = ChalkFonts.Body, fontSize = 11.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

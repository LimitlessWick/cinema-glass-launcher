package com.cinemaglass.launcher.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cinemaglass.launcher.model.TvApp
import com.cinemaglass.launcher.model.WatchNextItem
import com.cinemaglass.launcher.ui.theme.ChalkColors
import com.cinemaglass.launcher.ui.theme.ChalkFonts
import com.cinemaglass.launcher.ui.theme.ChalkUnderline
import com.cinemaglass.launcher.ui.theme.tvFastFocusable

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
    val micFocus = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        runCatching { micFocus.requestFocus() }
    }

    val q = query.trim().lowercase()
    val matchedApps = apps.filter { q.isEmpty() || it.label.lowercase().contains(q) }.take(8)
    val matchedShows = watchNextItems.filter {
        q.isEmpty() || it.title.lowercase().contains(q) || it.providerLabel.lowercase().contains(q)
    }.take(6)

    val cardShape = RoundedCornerShape(22.dp)
    Column(
        modifier = modifier
            .width(720.dp)
            .clip(cardShape)
            .background(ChalkColors.PanelSolid, cardShape)
            .border(1.dp, ChalkColors.Border, cardShape)
            .clickable(enabled = false, onClick = {})
            .padding(22.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(ChalkColors.TileBg)
                .border(1.dp, ChalkColors.Border, RoundedCornerShape(14.dp))
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(Icons.Rounded.Search, contentDescription = null, tint = ChalkColors.ChalkMuted, modifier = Modifier.size(20.dp))
            Box(modifier = Modifier.weight(1f)) {
                if (query.isEmpty()) {
                    Text(
                        text = "Search apps or tap Voice…",
                        color = ChalkColors.ChalkMuted,
                        fontFamily = ChalkFonts.Body,
                        fontSize = 15.sp
                    )
                }
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    cursorBrush = SolidColor(ChalkColors.Accent),
                    textStyle = TextStyle(color = ChalkColors.Chalk, fontFamily = ChalkFonts.Body, fontSize = 15.sp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
            Row(
                modifier = Modifier
                    .focusRequester(micFocus)
                    .tvFastFocusable(
                        cornerRadius = 999.dp,
                        focusedBg = Color.White,
                        unfocusedBg = ChalkColors.Chalk,
                        unfocusedBorder = Color.Transparent,
                        focusedBorder = ChalkColors.Accent,
                        onClick = onVoiceSearch
                    )
                    .padding(horizontal = 14.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(Icons.Rounded.Mic, contentDescription = "Hey Google", tint = ChalkColors.Bg, modifier = Modifier.size(16.dp))
                Text("Voice", color = ChalkColors.Bg, fontFamily = ChalkFonts.Body, fontSize = 13.sp)
            }
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .tvFastFocusable(
                        isCircle = true,
                        focusedBg = Color(0x30E6ECFB),
                        unfocusedBg = ChalkColors.TileBg,
                        onClick = onClose
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Close, contentDescription = "Close", tint = ChalkColors.Chalk, modifier = Modifier.size(18.dp))
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth().heightIn(max = 340.dp),
            horizontalArrangement = Arrangement.spacedBy(22.dp)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("APPS", color = ChalkColors.Chalk, fontFamily = ChalkFonts.Title, fontSize = 20.sp)
                ChalkUnderline(width = 36.dp, color = ChalkColors.AccentBlue, height = 2.dp)
                Spacer(modifier = Modifier.height(8.dp))
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(matchedApps, key = { it.packageName }) { app ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .tvFastFocusable(
                                    cornerRadius = 12.dp,
                                    focusedScale = 1.03f,
                                    focusedBg = Color(0x28E6ECFB),
                                    unfocusedBg = ChalkColors.TileBg,
                                    onClick = { onLaunchApp(app) }
                                )
                                .padding(horizontal = 12.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            val bmp = app.squareIcon ?: app.tvBanner
                            if (bmp != null) {
                                Image(
                                    bitmap = bmp,
                                    contentDescription = null,
                                    contentScale = ContentScale.Fit,
                                    filterQuality = FilterQuality.Medium,
                                    modifier = Modifier.size(28.dp).clip(RoundedCornerShape(6.dp))
                                )
                            }
                            Text(app.label, color = ChalkColors.Chalk, fontFamily = ChalkFonts.Body, fontSize = 14.sp)
                        }
                    }
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Text("WATCH NEXT", color = ChalkColors.Chalk, fontFamily = ChalkFonts.Title, fontSize = 20.sp)
                ChalkUnderline(width = 60.dp, color = ChalkColors.Danger, height = 2.dp)
                Spacer(modifier = Modifier.height(8.dp))
                if (matchedShows.isEmpty()) {
                    Text(
                        text = if (q.isEmpty()) "No Watch Next items yet" else "No matching titles",
                        color = ChalkColors.ChalkMuted,
                        fontFamily = ChalkFonts.Body,
                        fontSize = 13.sp
                    )
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(matchedShows, key = { it.id }) { item ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .tvFastFocusable(
                                        cornerRadius = 12.dp,
                                        focusedScale = 1.03f,
                                        focusedBg = Color(0x28E6ECFB),
                                        unfocusedBg = ChalkColors.TileBg,
                                        onClick = { onLaunchWatchNext(item) }
                                    )
                                    .padding(horizontal = 12.dp, vertical = 9.dp)
                            ) {
                                Text(item.title, color = ChalkColors.Chalk, fontFamily = ChalkFonts.Body, fontSize = 14.sp)
                                if (item.providerLabel.isNotBlank()) {
                                    Text(item.providerLabel, color = ChalkColors.ChalkMuted, fontFamily = ChalkFonts.Body, fontSize = 11.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

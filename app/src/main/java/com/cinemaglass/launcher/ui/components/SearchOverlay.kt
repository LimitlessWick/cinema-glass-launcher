package com.cinemaglass.launcher.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cinemaglass.launcher.model.TvApp
import com.cinemaglass.launcher.model.WatchNextItem
import com.cinemaglass.launcher.ui.theme.GlassColors
import com.cinemaglass.launcher.ui.theme.liquidGlassSurface
import com.cinemaglass.launcher.ui.theme.tvGlassFocusable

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

    Column(
        modifier = modifier
            .width(720.dp)
            .liquidGlassSurface(RoundedCornerShape(26.dp), GlassColors.SheetBg)
            .pointerInput(Unit) { detectTapGestures { } }
            .padding(22.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0x18FFFFFF))
                .border(1.dp, GlassColors.BorderSubtle, RoundedCornerShape(16.dp))
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(Icons.Rounded.Search, contentDescription = null, tint = GlassColors.TextSecondary, modifier = Modifier.size(19.dp))
            Box(modifier = Modifier.weight(1f)) {
                if (query.isEmpty()) {
                    Text(
                        text = "Search apps & Watch Next…",
                        color = GlassColors.TextSecondary,
                        fontFamily = FontFamily.SansSerif,
                        fontSize = 15.sp
                    )
                }
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    cursorBrush = SolidColor(GlassColors.AppleBlue),
                    textStyle = TextStyle(color = GlassColors.TextPrimary, fontFamily = FontFamily.SansSerif, fontSize = 15.sp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
            Row(
                modifier = Modifier
                    .focusRequester(micFocus)
                    .tvGlassFocusable(
                        cornerRadius = 999.dp,
                        focusedScale = 1.06f,
                        focusedBg = Color.White,
                        unfocusedBg = GlassColors.ActivePill,
                        showUnfocusedBorder = false,
                        showFocusSheen = false,
                        onClick = onVoiceSearch
                    )
                    .padding(horizontal = 14.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(Icons.Rounded.Mic, contentDescription = "Hey Google", tint = GlassColors.TextOnLight, modifier = Modifier.size(15.dp))
                Text("Voice", color = GlassColors.TextOnLight, fontFamily = FontFamily.SansSerif, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .tvGlassFocusable(
                        isCircle = true,
                        focusedBg = GlassColors.TileFocusedBg,
                        unfocusedBg = Color(0x20FFFFFF),
                        showFocusSheen = false,
                        onClick = onClose
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Close, contentDescription = "Close", tint = GlassColors.TextPrimary, modifier = Modifier.size(16.dp))
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth().heightIn(max = 340.dp),
            horizontalArrangement = Arrangement.spacedBy(22.dp)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Apps", color = GlassColors.TextSecondary, fontFamily = FontFamily.SansSerif, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.height(8.dp))
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(matchedApps, key = { it.packageName }) { app ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .tvGlassFocusable(
                                    cornerRadius = 14.dp,
                                    focusedScale = 1.03f,
                                    focusedBg = GlassColors.TileFocusedBg,
                                    unfocusedBg = Color(0x16FFFFFF),
                                    showFocusSheen = false,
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
                                    modifier = Modifier.size(28.dp).clip(RoundedCornerShape(7.dp))
                                )
                            }
                            Text(app.label, color = GlassColors.TextPrimary, fontFamily = FontFamily.SansSerif, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Text("Watch Next", color = GlassColors.TextSecondary, fontFamily = FontFamily.SansSerif, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.height(8.dp))
                if (matchedShows.isEmpty()) {
                    Text(
                        text = if (q.isEmpty()) "No Watch Next items yet" else "No matching titles",
                        color = GlassColors.TextSecondary.copy(alpha = 0.65f),
                        fontFamily = FontFamily.SansSerif,
                        fontSize = 13.sp
                    )
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(matchedShows, key = { it.id }) { item ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .tvGlassFocusable(
                                        cornerRadius = 14.dp,
                                        focusedScale = 1.03f,
                                        focusedBg = GlassColors.TileFocusedBg,
                                        unfocusedBg = Color(0x16FFFFFF),
                                        showFocusSheen = false,
                                        onClick = { onLaunchWatchNext(item) }
                                    )
                                    .padding(horizontal = 12.dp, vertical = 9.dp)
                            ) {
                                Text(item.title, color = GlassColors.TextPrimary, fontFamily = FontFamily.SansSerif, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                                if (item.providerLabel.isNotBlank()) {
                                    Text(item.providerLabel, color = GlassColors.TextSecondary, fontFamily = FontFamily.SansSerif, fontSize = 11.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

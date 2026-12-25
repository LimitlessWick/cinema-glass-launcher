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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cinemaglass.launcher.model.TvApp
import com.cinemaglass.launcher.model.WatchNextItem
import com.cinemaglass.launcher.ui.theme.CinemaColors
import com.cinemaglass.launcher.ui.theme.tvGlassFocusable

@Composable
fun SearchOverlay(
    query: String,
    apps: List<TvApp>,
    watchNextItems: List<WatchNextItem>,
    onQueryChange: (String) -> Unit,
    onVoiceSearch: () -> Unit,
    onLaunchApp: (TvApp) -> Unit,
    onLaunchWatchNext: (WatchNextItem) -> Unit,
    onClose: () -> Unit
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

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xDC06080D))
            .clickable(onClick = onClose)
            .padding(horizontal = 64.dp, vertical = 40.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .width(720.dp)
                .clickable(enabled = false, onClick = {}),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Search & Voice bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0x20FFFFFF))
                    .border(1.dp, CinemaColors.Hairline, RoundedCornerShape(16.dp))
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(Icons.Rounded.Search, contentDescription = null, tint = CinemaColors.IvoryMuted, modifier = Modifier.size(20.dp))
                Box(modifier = Modifier.weight(1f)) {
                    if (query.isEmpty()) {
                        Text(
                            text = "Filter apps & Watch Next, or tap Hey Google…",
                            color = CinemaColors.IvoryMuted.copy(alpha = 0.65f),
                            fontSize = 15.sp
                        )
                    }
                    BasicTextField(
                        value = query,
                        onValueChange = onQueryChange,
                        singleLine = true,
                        cursorBrush = SolidColor(CinemaColors.Ivory),
                        textStyle = TextStyle(color = CinemaColors.Ivory, fontSize = 15.sp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                Row(
                    modifier = Modifier
                        .focusRequester(micFocus)
                        .tvGlassFocusable(
                            shape = RoundedCornerShape(999.dp),
                            focusedBg = Color(0x52FFFFFF),
                            unfocusedBg = Color(0x30FFFFFF),
                            onClick = onVoiceSearch
                        )
                        .padding(horizontal = 14.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Rounded.Mic, contentDescription = "Hey Google", tint = CinemaColors.Ivory, modifier = Modifier.size(16.dp))
                    Text("Voice", color = CinemaColors.Ivory, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                }
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .tvGlassFocusable(
                            shape = CircleShape,
                            focusedBg = Color(0x38FFFFFF),
                            unfocusedBg = Color(0x1CFFFFFF),
                            onClick = onClose
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close", tint = CinemaColors.Ivory, modifier = Modifier.size(18.dp))
                }
            }

            // Results columns
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "APPS",
                        color = CinemaColors.IvoryMuted,
                        fontSize = 11.sp,
                        letterSpacing = 1.4.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(matchedApps, key = { it.packageName }) { app ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .tvGlassFocusable(
                                        shape = RoundedCornerShape(12.dp),
                                        focusedScale = 1.03f,
                                        focusedBg = Color(0x2EFFFFFF),
                                        unfocusedBg = Color(0x14FFFFFF),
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
                                Text(app.label, color = CinemaColors.Ivory, fontSize = 13.sp)
                            }
                        }
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "WATCH NEXT",
                        color = CinemaColors.IvoryMuted,
                        fontSize = 11.sp,
                        letterSpacing = 1.4.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    if (matchedShows.isEmpty()) {
                        Text(
                            text = if (q.isEmpty()) "No Watch Next items yet" else "No matching titles",
                            color = CinemaColors.IvoryMuted.copy(alpha = 0.6f),
                            fontSize = 12.sp
                        )
                    } else {
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(matchedShows, key = { it.id }) { item ->
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .tvGlassFocusable(
                                            shape = RoundedCornerShape(12.dp),
                                            focusedScale = 1.03f,
                                            focusedBg = Color(0x2EFFFFFF),
                                            unfocusedBg = Color(0x14FFFFFF),
                                            onClick = { onLaunchWatchNext(item) }
                                        )
                                        .padding(horizontal = 12.dp, vertical = 9.dp)
                                ) {
                                    Text(item.title, color = CinemaColors.Ivory, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                                    if (item.providerLabel.isNotBlank()) {
                                        Text(item.providerLabel, color = CinemaColors.IvoryMuted, fontSize = 11.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

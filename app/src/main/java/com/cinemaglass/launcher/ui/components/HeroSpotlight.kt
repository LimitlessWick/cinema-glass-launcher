package com.cinemaglass.launcher.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.cinemaglass.launcher.model.TvApp
import com.cinemaglass.launcher.model.WatchNextItem
import com.cinemaglass.launcher.ui.theme.GlassColors
import com.cinemaglass.launcher.ui.theme.tvGlassFocusable
import kotlinx.coroutines.flow.StateFlow

@Composable
fun HeroSpotlight(
    clockFlow: StateFlow<String>,
    dateFlow: StateFlow<String>,
    focusedAppFlow: StateFlow<TvApp?>,
    fallbackApp: TvApp?,
    watchNextByPackage: Map<String, WatchNextItem>,
    onLaunchWatchNext: (WatchNextItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val clock by clockFlow.collectAsStateWithLifecycle()
    val date by dateFlow.collectAsStateWithLifecycle()
    val focusedApp by focusedAppFlow.collectAsStateWithLifecycle()
    val activeApp = focusedApp ?: fallbackApp
    val resumeItem = activeApp?.let { watchNextByPackage[it.packageName] }

    Column(
        modifier = modifier
            .fillMaxWidth(0.68f)
            .padding(start = 6.dp),
        verticalArrangement = Arrangement.Center
    ) {
        if (date.isNotBlank()) {
            Text(
                text = date,
                color = GlassColors.TextSecondary,
                style = TextStyle(
                    fontFamily = FontFamily.SansSerif,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 1.6.sp
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(6.dp))
        }
        Text(
            text = clock,
            color = GlassColors.TextPrimary,
            style = TextStyle(
                fontFamily = FontFamily.SansSerif,
                fontSize = 72.sp,
                lineHeight = 76.sp,
                fontWeight = FontWeight.Light,
                letterSpacing = (-2.0).sp,
                fontFeatureSettings = "tnum"
            ),
            maxLines = 1
        )
        if (resumeItem != null) {
            Spacer(modifier = Modifier.height(18.dp))
            Row(
                modifier = Modifier
                    .height(40.dp)
                    .widthIn(max = 320.dp)
                    .tvGlassFocusable(
                        cornerRadius = 999.dp,
                        focusedScale = 1.04f,
                        focusedBg = Color(0x36FFFFFF),
                        unfocusedBg = GlassColors.PillBg,
                        showFocusBorder = false,
                        showFocusSheen = false,
                        focusDurationMs = 120,
                        onClick = { onLaunchWatchNext(resumeItem) }
                    )
                    .padding(horizontal = 18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Replay,
                    contentDescription = null,
                    tint = GlassColors.TextPrimary,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "Resume ${resumeItem.title}",
                    color = GlassColors.TextPrimary,
                    fontFamily = FontFamily.SansSerif,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}


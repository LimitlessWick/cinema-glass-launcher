package com.cinemaglass.launcher.ui.components

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.cinemaglass.launcher.model.TvApp
import com.cinemaglass.launcher.ui.theme.ChalkColors
import com.cinemaglass.launcher.ui.theme.ChalkFonts
import com.cinemaglass.launcher.ui.theme.ChalkUnderline
import com.cinemaglass.launcher.ui.theme.tvFastFocusable
import kotlinx.coroutines.flow.StateFlow

@Composable
fun HeroSpotlight(
    focusedAppFlow: StateFlow<TvApp?>,
    fallbackApp: TvApp?,
    onLaunchApp: (TvApp) -> Unit,
    onOpenAppOptions: (TvApp) -> Unit,
    onOpenApps: () -> Unit,
    modifier: Modifier = Modifier
) {
    val focusedApp by focusedAppFlow.collectAsStateWithLifecycle()
    val activeApp = focusedApp ?: fallbackApp

    Column(
        modifier = modifier.fillMaxWidth(0.62f),
        verticalArrangement = Arrangement.Center
    ) {
        if (activeApp != null) {
            Crossfade(
                targetState = activeApp.label,
                animationSpec = tween(durationMillis = 90, easing = FastOutSlowInEasing),
                label = "spotlightTitle"
            ) { title ->
                Text(
                    text = title,
                    color = ChalkColors.Chalk,
                    fontFamily = ChalkFonts.Title,
                    fontSize = 54.sp,
                    lineHeight = 56.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            ChalkUnderline(width = 72.dp, height = 3.dp)
            Spacer(modifier = Modifier.height(22.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier
                        .tvFastFocusable(
                            cornerRadius = 999.dp,
                            focusedScale = 1.06f,
                            focusedBg = Color.White,
                            unfocusedBg = ChalkColors.Chalk,
                            unfocusedBorder = Color.Transparent,
                            focusedBorder = ChalkColors.Accent,
                            onClick = { onLaunchApp(activeApp) }
                        )
                        .padding(horizontal = 24.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        tint = ChalkColors.Bg,
                        modifier = Modifier.size(19.dp)
                    )
                    Text(
                        text = "Open",
                        color = ChalkColors.Bg,
                        fontFamily = ChalkFonts.Body,
                        fontSize = 15.sp
                    )
                }

                Row(
                    modifier = Modifier
                        .tvFastFocusable(
                            cornerRadius = 999.dp,
                            focusedScale = 1.06f,
                            focusedBg = Color(0x28E6ECFB),
                            unfocusedBg = ChalkColors.Panel,
                            onClick = { onOpenAppOptions(activeApp) }
                        )
                        .padding(horizontal = 20.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Tune,
                        contentDescription = null,
                        tint = ChalkColors.Chalk,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Options",
                        color = ChalkColors.Chalk,
                        fontFamily = ChalkFonts.Body,
                        fontSize = 15.sp
                    )
                }
            }
        } else {
            Text(
                text = "Welcome Home",
                color = ChalkColors.Chalk,
                fontFamily = ChalkFonts.Title,
                fontSize = 54.sp,
                lineHeight = 56.sp
            )
            Spacer(modifier = Modifier.height(6.dp))
            ChalkUnderline(width = 72.dp, height = 3.dp)
            Spacer(modifier = Modifier.height(22.dp))
            Box(
                modifier = Modifier
                    .tvFastFocusable(
                        cornerRadius = 999.dp,
                        focusedBg = Color.White,
                        unfocusedBg = ChalkColors.Chalk,
                        unfocusedBorder = Color.Transparent,
                        onClick = onOpenApps
                    )
                    .padding(horizontal = 24.dp, vertical = 10.dp)
            ) {
                Text(
                    text = "Browse Apps",
                    color = ChalkColors.Bg,
                    fontFamily = ChalkFonts.Body,
                    fontSize = 15.sp
                )
            }
        }
    }
}

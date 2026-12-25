package com.cinemaglass.launcher.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cinemaglass.launcher.ui.theme.ChalkDustOverlay
import com.cinemaglass.launcher.ui.theme.ChalkFonts
import com.cinemaglass.launcher.ui.theme.ChalkUnderline
import com.cinemaglass.launcher.ui.theme.LocalChalkPalette

@Composable
fun LaunchCurtainOverlay(label: String) {
    val palette = LocalChalkPalette.current
    val density = LocalDensity.current
    val transition = rememberInfiniteTransition(label = "launchSpin")
    val angle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "launchAngle"
    )
    val dashEffect = remember(density) {
        val dash = with(density) { 10.dp.toPx() }
        val gap = with(density) { 7.dp.toPx() }
        PathEffect.dashPathEffect(floatArrayOf(dash, gap), 0f)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.bg.copy(alpha = 0.88f)),
        contentAlignment = Alignment.Center
    ) {
        ChalkDustOverlay(
            chalkColor = palette.chalk,
            isLight = palette.isLight,
            oled = palette.oled
        )
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.size(86.dp)) {
                Canvas(
                    modifier = Modifier
                        .size(86.dp)
                        .graphicsLayer { rotationZ = angle }
                ) {
                    drawCircle(
                        color = palette.yellow,
                        radius = size.minDimension / 2f - 4.dp.toPx(),
                        style = Stroke(
                            width = 3.dp.toPx(),
                            cap = StrokeCap.Round,
                            pathEffect = dashEffect
                        )
                    )
                }
                Canvas(
                    modifier = Modifier
                        .size(58.dp)
                        .graphicsLayer { rotationZ = -angle * 1.4f }
                ) {
                    drawCircle(
                        color = palette.blue.copy(alpha = 0.72f),
                        radius = size.minDimension / 2f - 3.dp.toPx(),
                        style = Stroke(
                            width = 1.8.dp.toPx(),
                            cap = StrokeCap.Round,
                            pathEffect = dashEffect
                        )
                    )
                }
            }
            Spacer(modifier = Modifier.height(18.dp))
            Text(
                text = "Opening $label…",
                color = palette.chalk,
                fontFamily = ChalkFonts.Title,
                fontSize = 30.sp
            )
            Spacer(modifier = Modifier.height(6.dp))
            ChalkUnderline(color = palette.yellow, width = 64.dp, height = 3.dp)
        }
    }
}

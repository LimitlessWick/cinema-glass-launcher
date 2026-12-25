package com.cinemaglass.launcher.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cinemaglass.launcher.model.BackdropTheme
import com.cinemaglass.launcher.ui.theme.CinemaColors
import kotlin.math.roundToInt

@Composable
fun AmbientModeOverlay(
    theme: BackdropTheme,
    clockText: String,
    dateText: String,
    onWake: () -> Unit
) {
    val transition = rememberInfiniteTransition(label = "ambientMotion")
    val zoom by transition.animateFloat(
        initialValue = 1.03f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(tween(28_000, easing = LinearEasing), RepeatMode.Reverse),
        label = "ambientZoom"
    )
    val driftX by transition.animateFloat(
        initialValue = 0f,
        targetValue = 42f,
        animationSpec = infiniteRepeatable(tween(42_000, easing = LinearEasing), RepeatMode.Reverse),
        label = "ambientDriftX"
    )
    val driftY by transition.animateFloat(
        initialValue = 0f,
        targetValue = -22f,
        animationSpec = infiniteRepeatable(tween(36_000, easing = LinearEasing), RepeatMode.Reverse),
        label = "ambientDriftY"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF050608))
            .clickable(onClick = onWake)
    ) {
        Image(
            painter = painterResource(id = theme.drawableRes),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = zoom
                    scaleY = zoom
                }
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(Color(0x33050608), Color(0xBB040508)),
                        radius = 1200f
                    )
                )
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 56.dp, vertical = 40.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "AMBIENT MODE  ·  ${theme.name.uppercase()}",
                color = CinemaColors.Ivory.copy(alpha = 0.56f),
                fontSize = 11.sp,
                letterSpacing = 1.8.sp
            )
            Text(
                text = "PRESS ANY KEY TO WAKE",
                color = CinemaColors.Ivory.copy(alpha = 0.45f),
                fontSize = 11.sp,
                letterSpacing = 1.6.sp
            )
        }
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 64.dp, bottom = 56.dp)
                .offset { IntOffset(driftX.roundToInt(), driftY.roundToInt()) }
        ) {
            Text(
                text = clockText.replace(" AM", "").replace(" PM", ""),
                color = CinemaColors.Ivory.copy(alpha = 0.94f),
                fontSize = 86.sp,
                fontWeight = FontWeight.Light,
                letterSpacing = (-2).sp
            )
            Text(
                text = dateText,
                color = CinemaColors.Ivory.copy(alpha = 0.72f),
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                letterSpacing = 2.0.sp
            )
        }
    }
}

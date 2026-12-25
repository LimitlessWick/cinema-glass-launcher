package com.cinemaglass.launcher.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Thunderstorm
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.cinemaglass.launcher.R
import com.cinemaglass.launcher.model.WeatherCondition
import com.cinemaglass.launcher.model.WeatherInfo
import com.cinemaglass.launcher.ui.LauncherViewModel
import com.cinemaglass.launcher.ui.theme.GlassColors
import com.cinemaglass.launcher.ui.theme.liquidGlassSurface
import kotlinx.coroutines.flow.StateFlow

/**
 * In-app Liquid Glass ambient clock + weather screensaver with gentle GPU drift
 * to prevent static image retention. Wakes immediately on any remote key press.
 */
@Composable
fun AmbientScreensaverOverlay(
    clockFlow: StateFlow<String>,
    dateFlow: StateFlow<String>,
    weatherFlow: StateFlow<WeatherInfo?>,
    oledBlack: Boolean,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val clockText by clockFlow.collectAsStateWithLifecycle()
    val dateText by dateFlow.collectAsStateWithLifecycle()
    val weather by weatherFlow.collectAsStateWithLifecycle()

    val drift = rememberInfiniteTransition(label = "ambientDrift")
    val driftX by drift.animateFloat(
        initialValue = 0f,
        targetValue = 44f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 42_000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "driftX"
    )
    val driftY by drift.animateFloat(
        initialValue = 0f,
        targetValue = -26f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 38_000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "driftY"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
            .pointerInput(Unit) { detectTapGestures { onDismiss() } }
    ) {
        if (!oledBlack) {
            Image(
                painter = painterResource(id = R.drawable.bg_aerial_twilight),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0x7A070A12))
            )
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 72.dp, bottom = 64.dp)
                .graphicsLayer {
                    translationX = driftX
                    translationY = driftY
                }
        ) {
            val info = weather
            if (info != null) {
                val icon = when (info.condition) {
                    WeatherCondition.CLEAR_DAY -> Icons.Rounded.WbSunny
                    WeatherCondition.CLEAR_NIGHT -> Icons.Rounded.NightsStay
                    WeatherCondition.PARTLY_CLOUDY,
                    WeatherCondition.CLOUDY -> Icons.Rounded.Cloud
                    WeatherCondition.RAIN -> Icons.Rounded.WaterDrop
                    WeatherCondition.SNOW -> Icons.Rounded.AcUnit
                    WeatherCondition.STORM -> Icons.Rounded.Thunderstorm
                }
                Row(
                    modifier = Modifier
                        .liquidGlassSurface(CircleShape, GlassColors.PillBg)
                        .padding(horizontal = 14.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = GlassColors.TextPrimary.copy(alpha = 0.92f),
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "${info.tempF}°  ·  ${LauncherViewModel.weatherConditionLabel(info.condition)}",
                        color = GlassColors.TextPrimary.copy(alpha = 0.92f),
                        style = TextStyle(
                            fontFamily = FontFamily.SansSerif,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            fontFeatureSettings = "tnum"
                        )
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
            }

            Text(
                text = clockText.replace(" AM", "").replace(" PM", ""),
                color = GlassColors.TextPrimary.copy(alpha = 0.95f),
                style = TextStyle(
                    fontFamily = FontFamily.SansSerif,
                    fontSize = 96.sp,
                    fontWeight = FontWeight.Light,
                    letterSpacing = (-2.8).sp,
                    fontFeatureSettings = "tnum"
                )
            )
            if (dateText.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = dateText,
                    color = GlassColors.TextPrimary.copy(alpha = 0.72f),
                    fontFamily = FontFamily.SansSerif,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 2.2.sp
                )
            }
        }
    }
}

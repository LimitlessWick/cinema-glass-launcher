package com.cinemaglass.launcher.ui.components

import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import coil.compose.AsyncImage
import com.cinemaglass.launcher.model.BackdropTheme
import com.cinemaglass.launcher.ui.theme.CinemaColors

@Composable
fun AtmosphericBackdrop(
    posterUri: String?,
    fallbackTheme: BackdropTheme,
    adaptiveTintColor: Int?,
    enableAdaptiveTint: Boolean,
    dimMore: Boolean,
    modifier: Modifier = Modifier
) {
    val targetTint = if (enableAdaptiveTint && adaptiveTintColor != null) {
        Color(adaptiveTintColor).copy(alpha = 0.24f)
    } else {
        Color.Transparent
    }
    val animatedTint by animateColorAsState(
        targetValue = targetTint,
        animationSpec = tween(durationMillis = 600),
        label = "adaptiveTint"
    )

    val backdropKey = if (!posterUri.isNullOrBlank()) "uri:$posterUri" else "res:${fallbackTheme.id}"

    Box(modifier = modifier.fillMaxSize().background(CinemaColors.Obsidian)) {
        Crossfade(
            targetState = backdropKey,
            animationSpec = tween(durationMillis = 550),
            label = "backdropCrossfade"
        ) { key ->
            if (key.startsWith("uri:")) {
                val uri = key.removePrefix("uri:")
                AsyncImage(
                    model = uri,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                    error = painterResource(id = fallbackTheme.drawableRes),
                    fallback = painterResource(id = fallbackTheme.drawableRes)
                )
            } else {
                Image(
                    painter = painterResource(id = fallbackTheme.drawableRes),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        // Subtle Palette tint wash when focusing apps in the dock
        if (animatedTint != Color.Transparent) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.radialGradient(
                            colors = listOf(animatedTint, Color.Transparent),
                            radius = 1200f
                        )
                    )
            )
        }

        // Left horizontal scrim for effortless editorial serif hero legibility
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        0.0f to Color(0xE007090D),
                        0.42f to Color(0x8807090D),
                        0.78f to Color(0x2807090D),
                        1.0f to Color(0x4507090D)
                    )
                )
        )

        // Top & bottom vertical scrims framing floating nav bar & App Dock
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to Color(0x9907090D),
                        0.22f to Color.Transparent,
                        0.58f to Color.Transparent,
                        1.0f to Color(0xE607090D)
                    )
                )
        )

        // Extra calm dim when viewing Apps / Library drawers
        if (dimMore) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0x6606080C))
            )
        }
    }
}

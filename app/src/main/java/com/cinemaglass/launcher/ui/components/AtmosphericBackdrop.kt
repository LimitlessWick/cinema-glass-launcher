package com.cinemaglass.launcher.ui.components

import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.cinemaglass.launcher.model.BackdropTheme
import com.cinemaglass.launcher.ui.theme.ChalkDustOverlay
import com.cinemaglass.launcher.ui.theme.LocalChalkPalette

@Composable
fun AtmosphericBackdrop(
    fallbackTheme: BackdropTheme,
    adaptiveTintColor: Int?,
    enableAdaptiveTint: Boolean,
    dimMore: Boolean,
    modifier: Modifier = Modifier
) {
    val palette = LocalChalkPalette.current
    val settleScale = remember { Animatable(1f) }

    LaunchedEffect(fallbackTheme.id) {
        settleScale.snapTo(1.045f)
        settleScale.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 720, easing = FastOutSlowInEasing)
        )
    }

    val targetTint = if (enableAdaptiveTint && adaptiveTintColor != null && !palette.isLight) {
        Color(adaptiveTintColor).copy(alpha = 0.20f)
    } else {
        Color.Transparent
    }
    val animatedTint by animateColorAsState(
        targetValue = targetTint,
        animationSpec = tween(durationMillis = 520, easing = FastOutSlowInEasing),
        label = "adaptiveTint"
    )
    val dimAlpha by animateFloatAsState(
        targetValue = if (dimMore) 0.56f else 0f,
        animationSpec = tween(durationMillis = 340, easing = FastOutSlowInEasing),
        label = "offHomeDim"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(palette.bg)
    ) {
        Crossfade(
            targetState = fallbackTheme.id,
            animationSpec = tween(durationMillis = 520, easing = FastOutSlowInEasing),
            label = "backdropCrossfade"
        ) { themeId ->
            val theme = BackdropTheme.byId(themeId)
            Image(
                painter = painterResource(id = theme.drawableRes),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                alpha = if (palette.isLight) 0.24f else 0.88f,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        val s = settleScale.value
                        scaleX = s
                        scaleY = s
                    }
            )
        }

        // Subtle Palette tint wash when focusing apps in the dock
        if (animatedTint.alpha > 0.005f) {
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

        // Seamless left horizontal vignette melting scene into active chalkboard color
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        0.0f to palette.bg.copy(alpha = if (palette.isLight) 0.96f else 0.94f),
                        0.40f to palette.bg.copy(alpha = if (palette.isLight) 0.84f else 0.62f),
                        0.76f to palette.bg.copy(alpha = if (palette.isLight) 0.68f else 0.18f),
                        1.0f to palette.bg.copy(alpha = if (palette.isLight) 0.82f else 0.42f)
                    )
                )
        )

        // Top & bottom vertical vignettes framing the floating dashed bar & dock
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to palette.bg.copy(alpha = if (palette.isLight) 0.86f else 0.78f),
                        0.24f to Color.Transparent,
                        0.60f to Color.Transparent,
                        1.0f to palette.bg.copy(alpha = if (palette.isLight) 0.94f else 0.88f)
                    )
                )
        )

        // Dual Chalked radial ambient glows
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(palette.glow1, Color.Transparent),
                        center = Offset(240f, 160f),
                        radius = 900f
                    )
                )
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(palette.glow2, Color.Transparent),
                        center = Offset(1680f, 920f),
                        radius = 960f
                    )
                )
        )

        // Fixed deterministic organic chalk dust (skipped on OLED True Black)
        ChalkDustOverlay(
            chalkColor = palette.chalk,
            isLight = palette.isLight,
            oled = palette.oled
        )

        // Smooth dim transition when switching off Home into Apps / Live TV / Inputs / Library
        if (dimAlpha > 0.005f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(palette.bg.copy(alpha = dimAlpha))
            )
        }
    }
}

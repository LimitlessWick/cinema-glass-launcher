package com.cinemaglass.launcher.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.cinemaglass.launcher.R
import com.cinemaglass.launcher.model.DayPhase
import com.cinemaglass.launcher.ui.theme.GlassColors
import kotlinx.coroutines.flow.StateFlow

/**
 * Single pre-vignetted 1280x720 twilight Aerial backdrop (1 GPU blit on Home),
 * with an optional ultra-light Day/Night tint shift or pure OLED Black (0 image draw calls).
 */
@Composable
fun AtmosphericBackdrop(
    dimMore: Boolean,
    oledBlack: Boolean = false,
    autoDayNightTint: Boolean = true,
    dayPhaseFlow: StateFlow<DayPhase>? = null,
    modifier: Modifier = Modifier
) {
    if (oledBlack) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(Color.Black)
        )
        return
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(GlassColors.CanvasDark)
    ) {
        Image(
            painter = painterResource(id = R.drawable.bg_aerial_twilight),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        if (autoDayNightTint && dayPhaseFlow != null) {
            DayNightTintLayer(dayPhaseFlow = dayPhaseFlow)
        }
        if (dimMore) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(GlassColors.OffHomeScrim)
            )
        }
    }
}

@Composable
private fun DayNightTintLayer(dayPhaseFlow: StateFlow<DayPhase>) {
    val phase by dayPhaseFlow.collectAsStateWithLifecycle()
    val tint = when (phase) {
        DayPhase.MORNING -> Color(0x1889B4FA) // Cool dawn lift
        DayPhase.DAY -> Color(0x0AFFFFFF)     // Subtle crisp daylight lift
        DayPhase.DUSK -> Color(0x20FF8E53)    // Warm twilight amber wash
        DayPhase.NIGHT -> Color(0x3604060D)   // Deep calm night dimming
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(tint)
    )
}

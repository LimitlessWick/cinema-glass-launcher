package com.cinemaglass.launcher.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.cinemaglass.launcher.R
import com.cinemaglass.launcher.ui.theme.GlassColors

/**
 * Single pre-vignetted 1280x720 twilight Aerial backdrop (1 GPU blit on Home, zero gradient overdraw),
 * or pure OLED Black (0 image draw calls) when toggled in Control Center.
 * Adds a calm dark scrim when browsing Apps / Live / Inputs / Library.
 */
@Composable
fun AtmosphericBackdrop(
    dimMore: Boolean,
    oledBlack: Boolean = false,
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
        if (dimMore) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(GlassColors.OffHomeScrim)
            )
        }
    }
}

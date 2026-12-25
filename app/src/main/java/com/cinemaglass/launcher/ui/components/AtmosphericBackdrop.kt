package com.cinemaglass.launcher.ui.components

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

/**
 * Single GPU-cached Midnight Chalkboard background (1 draw call, zero overdraw, zero bitmaps).
 */
@Composable
fun AtmosphericBackdrop(modifier: Modifier = Modifier) {
    Spacer(
        modifier = modifier
            .fillMaxSize()
            .drawWithCache {
                val brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF13264E),
                        Color(0xFF0B1630),
                        Color(0xFF060D1E)
                    ),
                    center = Offset(size.width * 0.68f, size.height * 0.28f),
                    radius = size.maxDimension * 0.78f
                )
                onDrawBehind {
                    drawRect(brush)
                }
            }
    )
}

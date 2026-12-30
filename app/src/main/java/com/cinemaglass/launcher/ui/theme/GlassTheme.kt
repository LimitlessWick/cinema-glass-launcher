package com.cinemaglass.launcher.ui.theme

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

object GlassColors {
    val CanvasDark = Color(0xFF070A12)
    val OffHomeScrim = Color(0xBD080B12)
    val PillBg = Color(0x5C151B26)
    val SheetBg = Color(0xE6151923)
    val TileBg = Color(0xB8161B26)
    val TileFocusedBg = Color(0x38FFFFFF)
    val ActivePill = Color(0xF0FFFFFF)
    val TextPrimary = Color(0xFFF5F5F7)
    val TextSecondary = Color(0xA6F5F5F7)
    val TextOnLight = Color(0xFF0A0C12)
    val AppleBlue = Color(0xFF0A84FF)
    val AppleGreen = Color(0xFF30D158)
    val AppleRed = Color(0xFFFF453A)
    val BorderSubtle = Color(0x24FFFFFF)
    val Scrim = Color(0x7A04060A)

    // Pre-allocated specular brushes (zero per-frame allocations)
    val SpecularBorderBrush = Brush.verticalGradient(
        0.0f to Color(0x52FFFFFF),
        0.45f to Color(0x22FFFFFF),
        1.0f to Color(0x12FFFFFF)
    )
    val SpecularFocusBorderBrush = Brush.verticalGradient(
        0.0f to Color(0xEBFFFFFF),
        0.55f to Color(0x88FFFFFF),
        1.0f to Color(0x55FFFFFF)
    )
    val GlassSheenBrush = Brush.verticalGradient(
        0.0f to Color(0x20FFFFFF),
        0.32f to Color(0x06FFFFFF),
        1.0f to Color.Transparent
    )
    val FocusedTileSheenBrush = Brush.linearGradient(
        0.0f to Color(0x28FFFFFF),
        0.48f to Color.Transparent,
        1.0f to Color.Transparent
    )
}

private val GlassDarkScheme = darkColorScheme(
    primary = GlassColors.TextPrimary,
    onPrimary = GlassColors.TextOnLight,
    secondary = GlassColors.AppleBlue,
    background = GlassColors.CanvasDark,
    onBackground = GlassColors.TextPrimary,
    surface = GlassColors.SheetBg,
    onSurface = GlassColors.TextPrimary,
    surfaceVariant = GlassColors.TileBg,
    onSurfaceVariant = GlassColors.TextSecondary
)

@Composable
fun CinemaGlassTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = GlassDarkScheme,
        content = content
    )
}

/**
 * Hardware-accelerated Apple Liquid Glass surface (zero real-time blur lag).
 */
fun Modifier.liquidGlassSurface(
    shape: Shape,
    bgColor: Color = GlassColors.PillBg
): Modifier = this
    .clip(shape)
    .background(bgColor, shape)
    .background(GlassColors.GlassSheenBrush, shape)
    .border(1.dp, GlassColors.SpecularBorderBrush, shape)

/**
 * Fast-first Apple TV focus modifier:
 * - One GPU-only scale animation (85ms)
 * - Crisp specular rim + subtle sheen wash on focus
 * - Zero dynamic shadow, zero PathEffect, zero click ripple overhead
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun Modifier.tvGlassFocusable(
    cornerRadius: Dp = 16.dp,
    isCircle: Boolean = false,
    focusedScale: Float = 1.07f,
    focusedBg: Color = Color.Unspecified,
    unfocusedBg: Color = Color.Transparent,
    showUnfocusedBorder: Boolean = true,
    showFocusBorder: Boolean = true,
    showFocusSheen: Boolean = true,
    focusedBorderColor: Color = Color.Unspecified,
    focusDurationMs: Int = 85,
    onFocused: (() -> Unit)? = null,
    onFocusChanged: ((Boolean) -> Unit)? = null,
    onLongClick: (() -> Unit)? = null,
    onClick: () -> Unit
): Modifier {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isFocused) focusedScale else 1f,
        animationSpec = tween(durationMillis = focusDurationMs, easing = FastOutSlowInEasing),
        label = "glassFocusScale"
    )

    val shape = remember(cornerRadius, isCircle) {
        if (isCircle) CircleShape else RoundedCornerShape(cornerRadius)
    }
    val resolvedBg = if (isFocused && focusedBg != Color.Unspecified) focusedBg else unfocusedBg

    val clickMod = if (onLongClick != null) {
        Modifier.combinedClickable(
            interactionSource = interactionSource,
            indication = null,
            onClick = onClick,
            onLongClick = onLongClick
        )
    } else {
        Modifier.clickable(
            interactionSource = interactionSource,
            indication = null,
            onClick = onClick
        )
    }

    return this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .clip(shape)
        .background(resolvedBg, shape)
        .let { m ->
            if (isFocused && showFocusSheen) {
                m.background(GlassColors.FocusedTileSheenBrush, shape)
            } else m
        }
        .let { m ->
            when {
                isFocused && focusedBorderColor != Color.Unspecified ->
                    m.border(2.dp, focusedBorderColor, shape)
                isFocused && showFocusBorder -> m.border(1.75.dp, GlassColors.SpecularFocusBorderBrush, shape)
                showUnfocusedBorder -> m.border(1.dp, GlassColors.BorderSubtle, shape)
                else -> m
            }
        }
        .onFocusChanged { state ->
            onFocusChanged?.invoke(state.isFocused)
            if (state.isFocused) onFocused?.invoke()
        }
        .then(clickMod)
}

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
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.cinemaglass.launcher.R

object ChalkFonts {
    val Title = FontFamily(Font(R.font.caveat_brush))
    val Body = FontFamily(Font(R.font.schoolbell))
    val Clock = FontFamily(Font(R.font.cabin_sketch_bold))
}

object ChalkColors {
    val Bg = Color(0xFF0B1630)
    val BgDeep = Color(0xFF070F22)
    val Panel = Color(0xD90A1226)
    val PanelSolid = Color(0xF50A1226)
    val TileBg = Color(0xE00C1732)
    val Chalk = Color(0xFFE6ECFB)
    val ChalkMuted = Color(0xFFA5B3D4)
    val Accent = Color(0xFFFFCF70)
    val AccentBlue = Color(0xFF7FB2FF)
    val Danger = Color(0xFFFF9EC7)
    val Border = Color(0x33E6ECFB)
    val Scrim = Color(0x9904070E)
}

private val ChalkDarkScheme = darkColorScheme(
    primary = ChalkColors.Chalk,
    onPrimary = ChalkColors.Bg,
    secondary = ChalkColors.Accent,
    background = ChalkColors.Bg,
    onBackground = ChalkColors.Chalk,
    surface = ChalkColors.PanelSolid,
    onSurface = ChalkColors.Chalk,
    surfaceVariant = ChalkColors.TileBg,
    onSurfaceVariant = ChalkColors.ChalkMuted
)

@Composable
fun ChalkTvTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = ChalkDarkScheme,
        content = content
    )
}

@Composable
fun ChalkUnderline(
    width: Dp,
    color: Color = ChalkColors.Accent,
    height: Dp = 3.dp,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .width(width)
            .height(height)
            .graphicsLayer { rotationZ = -0.8f }
            .background(color, CircleShape)
    )
}

/**
 * Ultra-lightweight TV D-pad focus modifier:
 * - One GPU-only scale animation (85ms)
 * - Instant crisp border & background swap
 * - Zero dynamic shadow, zero dashed PathEffect, zero click ripple overhead
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun Modifier.tvFastFocusable(
    cornerRadius: Dp = 14.dp,
    isCircle: Boolean = false,
    focusedScale: Float = 1.06f,
    focusedBg: Color = Color.Unspecified,
    unfocusedBg: Color = Color.Transparent,
    unfocusedBorder: Color = ChalkColors.Border,
    focusedBorder: Color = ChalkColors.Accent,
    onFocused: (() -> Unit)? = null,
    onLongClick: (() -> Unit)? = null,
    onClick: () -> Unit
): Modifier {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isFocused) focusedScale else 1f,
        animationSpec = tween(durationMillis = 85, easing = FastOutSlowInEasing),
        label = "focusScale"
    )

    val shape = remember(cornerRadius, isCircle) {
        if (isCircle) CircleShape else RoundedCornerShape(cornerRadius)
    }
    val resolvedBg = if (isFocused && focusedBg != Color.Unspecified) focusedBg else unfocusedBg
    val resolvedBorder = if (isFocused) focusedBorder else unfocusedBorder
    val borderWidth = if (isFocused) 2.dp else 1.dp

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
            if (resolvedBorder != Color.Transparent) {
                m.border(borderWidth, resolvedBorder, shape)
            } else m
        }
        .onFocusChanged { state ->
            if (state.isFocused) onFocused?.invoke()
        }
        .then(clickMod)
}

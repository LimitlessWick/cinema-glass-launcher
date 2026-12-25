package com.cinemaglass.launcher.ui.theme

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

object CinemaColors {
    val Obsidian = Color(0xFF080A0E)
    val Ivory = Color(0xFFF5F2EC)
    val IvoryMuted = Color(0xFFB8BDC7)
    val IvorySubtle = Color(0x88F5F2EC)
    val FrostedBar = Color(0x7812151C)
    val FrostedDock = Color(0x9412151C)
    val FrostedSurface = Color(0x8C101319)
    val FrostedDrawer = Color(0xEC0C0F15)
    val Hairline = Color(0x28FFFFFF)
    val FocusBorder = Color(0xEBFFFFFF)
    val PillFill = Color(0x38FFFFFF)
    val WarmAmber = Color(0xFFD99B58)
}

object CinemaFonts {
    val DisplaySerif = FontFamily.Serif
    val CleanSans = FontFamily.SansSerif
}

private val CinemaDarkColors = darkColorScheme(
    primary = CinemaColors.Ivory,
    onPrimary = CinemaColors.Obsidian,
    secondary = CinemaColors.WarmAmber,
    background = CinemaColors.Obsidian,
    onBackground = CinemaColors.Ivory,
    surface = CinemaColors.FrostedSurface,
    onSurface = CinemaColors.Ivory,
    surfaceVariant = Color(0xFF1A1E26),
    onSurfaceVariant = CinemaColors.IvoryMuted
)

@Composable
fun CinemaGlassTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = CinemaDarkColors,
        content = content
    )
}

/**
 * Reusable D-pad / TV remote focusable glass modifier with smooth spring scale,
 * crisp warm-white focus border, and subtle elevation shadow (no neon/colored glow).
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun Modifier.tvGlassFocusable(
    shape: Shape = RoundedCornerShape(14.dp),
    focusedScale: Float = 1.06f,
    focusedBg: Color = Color.Unspecified,
    unfocusedBg: Color = Color.Transparent,
    unfocusedBorder: Color = CinemaColors.Hairline,
    borderWidth: Dp = 1.dp,
    onFocused: (() -> Unit)? = null,
    onLongClick: (() -> Unit)? = null,
    onClick: () -> Unit
): Modifier {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()

    val scale by animateFloatAsState(
        targetValue = if (isFocused) focusedScale else 1f,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 420f),
        label = "tvFocusScale"
    )
    val elevation by animateDpAsState(
        targetValue = if (isFocused) 14.dp else 0.dp,
        animationSpec = spring(dampingRatio = 0.8f, stiffness = 360f),
        label = "tvFocusElevation"
    )
    val resolvedBg = if (isFocused && focusedBg != Color.Unspecified) focusedBg else unfocusedBg
    val resolvedBorder = if (isFocused) CinemaColors.FocusBorder else unfocusedBorder
    val resolvedBorderW = if (isFocused) 2.dp else borderWidth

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
        .shadow(elevation = elevation, shape = shape, clip = false)
        .clip(shape)
        .background(resolvedBg, shape)
        .border(resolvedBorderW, resolvedBorder, shape)
        .onFocusChanged { state ->
            if (state.isFocused) onFocused?.invoke()
        }
        .then(clickMod)
}

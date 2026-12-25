package com.cinemaglass.launcher.ui.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cinemaglass.launcher.R
import kotlinx.coroutines.launch
import kotlin.random.Random

object ChalkFonts {
    val Title = FontFamily(Font(R.font.caveat_brush))
    val Body = FontFamily(Font(R.font.schoolbell))
    val Clock = FontFamily(Font(R.font.cabin_sketch_bold))
    val Clean = FontFamily.SansSerif
}

enum class ChalkThemeGroup(val label: String) {
    CLASSIC("Classic"),
    LIGHT("Light"),
    HERO("Hero"),
    HOLIDAY("Holiday")
}

@Immutable
data class ChalkThemeSpec(
    val id: String,
    val name: String,
    val group: ChalkThemeGroup,
    val bgHex: Long,
    val panelHex: Long,
    val chalkHex: Long,
    val yellowHex: Long,
    val blueHex: Long,
    val pinkHex: Long,
    val glow1Hex: Long,
    val glow2Hex: Long,
    val isLight: Boolean = false
)

val CHALK_THEMES: List<ChalkThemeSpec> = listOf(
    // Classic
    ChalkThemeSpec(
        id = "midnight",
        name = "Midnight",
        group = ChalkThemeGroup.CLASSIC,
        bgHex = 0xFF0B1630,
        panelHex = 0xFF0A1226,
        chalkHex = 0xFFE6ECFB,
        yellowHex = 0xFFFFCF70,
        blueHex = 0xFF7FB2FF,
        pinkHex = 0xFFFF9EC7,
        glow1Hex = 0x1F7FB2FF,
        glow2Hex = 0x17FFCF70
    ),
    ChalkThemeSpec(
        id = "classic",
        name = "Classic Green",
        group = ChalkThemeGroup.CLASSIC,
        bgHex = 0xFF0B2316,
        panelHex = 0xFF081810,
        chalkHex = 0xFFF3F4EF,
        yellowHex = 0xFFF6E05E,
        blueHex = 0xFF90CDF4,
        pinkHex = 0xFFFEB2B2,
        glow1Hex = 0x18F6E05E,
        glow2Hex = 0x1290CDF4
    ),
    ChalkThemeSpec(
        id = "slate",
        name = "Slate",
        group = ChalkThemeGroup.CLASSIC,
        bgHex = 0xFF222326,
        panelHex = 0xFF16171A,
        chalkHex = 0xFFF2F2F0,
        yellowHex = 0xFFFF8A3D,
        blueHex = 0xFF5AD1C6,
        pinkHex = 0xFFFF6F91,
        glow1Hex = 0x1AFF8A3D,
        glow2Hex = 0x145AD1C6
    ),
    ChalkThemeSpec(
        id = "barn",
        name = "Barn",
        group = ChalkThemeGroup.CLASSIC,
        bgHex = 0xFF3A1014,
        panelHex = 0xFF280A0D,
        chalkHex = 0xFFF7ECD9,
        yellowHex = 0xFFF2C14E,
        blueHex = 0xFFE8A07A,
        pinkHex = 0xFFFFB3A7,
        glow1Hex = 0x1CF2C14E,
        glow2Hex = 0x17E8A07A
    ),
    ChalkThemeSpec(
        id = "neon",
        name = "Neon",
        group = ChalkThemeGroup.CLASSIC,
        bgHex = 0xFF170B30,
        panelHex = 0xFF0E0620,
        chalkHex = 0xFFF5EAFF,
        yellowHex = 0xFFFF4FD8,
        blueHex = 0xFF34E1FF,
        pinkHex = 0xFFB6FF5C,
        glow1Hex = 0x29FF4FD8,
        glow2Hex = 0x2434E1FF
    ),
    // Light
    ChalkThemeSpec(
        id = "whiteboard",
        name = "Whiteboard",
        group = ChalkThemeGroup.LIGHT,
        bgHex = 0xFFF5F6F2,
        panelHex = 0xFFE4E7E0,
        chalkHex = 0xFF1F2933,
        yellowHex = 0xFF1D4ED8,
        blueHex = 0xFF0F766E,
        pinkHex = 0xFFC2410C,
        glow1Hex = 0x0F1D4ED8,
        glow2Hex = 0x0D0F766E,
        isLight = true
    ),
    ChalkThemeSpec(
        id = "kraft",
        name = "Kraft",
        group = ChalkThemeGroup.LIGHT,
        bgHex = 0xFFD8C19C,
        panelHex = 0xFFC4AA80,
        chalkHex = 0xFF3A2817,
        yellowHex = 0xFF8B2E16,
        blueHex = 0xFF1F5D50,
        pinkHex = 0xFF7A3B8F,
        glow1Hex = 0x38FFF6E3,
        glow2Hex = 0x148B2E16,
        isLight = true
    ),
    // Hero
    ChalkThemeSpec(
        id = "ironman",
        name = "Ironman",
        group = ChalkThemeGroup.HERO,
        bgHex = 0xFF1B0A0E,
        panelHex = 0xFF120609,
        chalkHex = 0xFFFDF2F2,
        yellowHex = 0xFFF6D55C,
        blueHex = 0xFF63E6FF,
        pinkHex = 0xFFFF4D5A,
        glow1Hex = 0x2963E6FF,
        glow2Hex = 0x2EFF4D5A
    ),
    ChalkThemeSpec(
        id = "thor",
        name = "Thor",
        group = ChalkThemeGroup.HERO,
        bgHex = 0xFF0D1426,
        panelHex = 0xFF080D1A,
        chalkHex = 0xFFF1F5FF,
        yellowHex = 0xFFFBBF24,
        blueHex = 0xFF7DD3FC,
        pinkHex = 0xFFF87171,
        glow1Hex = 0x2E7DD3FC,
        glow2Hex = 0x21F87171
    ),
    ChalkThemeSpec(
        id = "hulk",
        name = "Hulk",
        group = ChalkThemeGroup.HERO,
        bgHex = 0xFF0B1B11,
        panelHex = 0xFF06120A,
        chalkHex = 0xFFECFDF3,
        yellowHex = 0xFF4ADE80,
        blueHex = 0xFFC084FC,
        pinkHex = 0xFFBEF264,
        glow1Hex = 0x2E4ADE80,
        glow2Hex = 0x29C084FC
    ),
    ChalkThemeSpec(
        id = "spidey",
        name = "Spidey",
        group = ChalkThemeGroup.HERO,
        bgHex = 0xFF111528,
        panelHex = 0xFF090C19,
        chalkHex = 0xFFF8FAFC,
        yellowHex = 0xFFFF4B5C,
        blueHex = 0xFF60A5FA,
        pinkHex = 0xFFF8FAFC,
        glow1Hex = 0x2EFF4B5C,
        glow2Hex = 0x2E60A5FA
    ),
    ChalkThemeSpec(
        id = "viking",
        name = "Viking",
        group = ChalkThemeGroup.HERO,
        bgHex = 0xFF070D14,
        panelHex = 0xFF05090F,
        chalkHex = 0xFFEEF5FA,
        yellowHex = 0xFFF5B942,
        blueHex = 0xFF7DD3FC,
        pinkHex = 0xFFFB7185,
        glow1Hex = 0x2E5EEAD4,
        glow2Hex = 0x26F5B942
    ),
    ChalkThemeSpec(
        id = "panther",
        name = "Panther",
        group = ChalkThemeGroup.HERO,
        bgHex = 0xFF090611,
        panelHex = 0xFF06040B,
        chalkHex = 0xFFF3ECFF,
        yellowHex = 0xFFA855F7,
        blueHex = 0xFFD8B4FE,
        pinkHex = 0xFFE2E8F0,
        glow1Hex = 0x33A855F7,
        glow2Hex = 0x1FD8B4FE
    ),
    ChalkThemeSpec(
        id = "sovereign",
        name = "Sovereign",
        group = ChalkThemeGroup.HERO,
        bgHex = 0xFF07140E,
        panelHex = 0xFF050E0A,
        chalkHex = 0xFFE8F5EE,
        yellowHex = 0xFF22C55E,
        blueHex = 0xFFCBD5E1,
        pinkHex = 0xFFEAB308,
        glow1Hex = 0x2E22C55E,
        glow2Hex = 0x24EAB308
    ),
    ChalkThemeSpec(
        id = "samurai",
        name = "Samurai",
        group = ChalkThemeGroup.HERO,
        bgHex = 0xFF100912,
        panelHex = 0xFF0A060C,
        chalkHex = 0xFFFBF3F4,
        yellowHex = 0xFFF6C959,
        blueHex = 0xFFF9A8D4,
        pinkHex = 0xFFFB7185,
        glow1Hex = 0x2EF9A8D4,
        glow2Hex = 0x24FB7185
    ),
    // Holiday
    ChalkThemeSpec(
        id = "christmas",
        name = "Christmas",
        group = ChalkThemeGroup.HOLIDAY,
        bgHex = 0xFF092216,
        panelHex = 0xFF071A11,
        chalkHex = 0xFFF6F8F5,
        yellowHex = 0xFFF6E05E,
        blueHex = 0xFFA3D9FF,
        pinkHex = 0xFFFC8181,
        glow1Hex = 0x24FC8181,
        glow2Hex = 0x1CF6E05E
    )
)

@Immutable
data class ChalkPalette(
    val id: String,
    val name: String,
    val bg: Color,
    val panel: Color,
    val chalk: Color,
    val chalkMuted: Color,
    val yellow: Color,
    val blue: Color,
    val pink: Color,
    val glow1: Color,
    val glow2: Color,
    val border: Color,
    val scrim: Color,
    val isLight: Boolean,
    val oled: Boolean
)

/**
 * Pure ARGB helper model for unit tests and non-Compose consumers (e.g., DreamService).
 */
@Immutable
data class ResolvedChalkHex(
    val id: String,
    val bgHex: Long,
    val panelHex: Long,
    val chalkHex: Long,
    val yellowHex: Long,
    val blueHex: Long,
    val pinkHex: Long,
    val isLight: Boolean,
    val oled: Boolean
)

fun chalkThemeById(id: String?): ChalkThemeSpec =
    CHALK_THEMES.firstOrNull { it.id == id } ?: CHALK_THEMES.first()

fun resolveChalkHex(theme: ChalkThemeSpec, oledBlack: Boolean): ResolvedChalkHex {
    val useOled = oledBlack && !theme.isLight
    return ResolvedChalkHex(
        id = theme.id,
        bgHex = if (useOled) 0xFF000000L else theme.bgHex,
        panelHex = if (useOled) 0xFF070709L else theme.panelHex,
        chalkHex = theme.chalkHex,
        yellowHex = theme.yellowHex,
        blueHex = theme.blueHex,
        pinkHex = theme.pinkHex,
        isLight = theme.isLight,
        oled = useOled
    )
}

fun resolveChalkPalette(theme: ChalkThemeSpec, oledBlack: Boolean): ChalkPalette {
    val hex = resolveChalkHex(theme, oledBlack)
    val chalk = Color(hex.chalkHex)
    return ChalkPalette(
        id = theme.id,
        name = theme.name,
        bg = Color(hex.bgHex),
        panel = Color(hex.panelHex),
        chalk = chalk,
        chalkMuted = chalk.copy(alpha = if (theme.isLight) 0.68f else 0.72f),
        yellow = Color(hex.yellowHex),
        blue = Color(hex.blueHex),
        pink = Color(hex.pinkHex),
        glow1 = Color(theme.glow1Hex),
        glow2 = Color(theme.glow2Hex),
        border = chalk.copy(alpha = if (theme.isLight) 0.34f else 0.30f),
        scrim = if (theme.isLight) Color(0x661F2933) else Color(0x9E04060A),
        isLight = theme.isLight,
        oled = hex.oled
    )
}

val LocalChalkPalette = compositionLocalOf {
    resolveChalkPalette(CHALK_THEMES.first(), oledBlack = false)
}

@Composable
fun ChalkTvTheme(
    themeId: String,
    oledBlack: Boolean,
    content: @Composable () -> Unit
) {
    val target = remember(themeId, oledBlack) {
        resolveChalkPalette(chalkThemeById(themeId), oledBlack)
    }
    val spec = tween<Color>(durationMillis = 420, easing = FastOutSlowInEasing)

    val bg by animateColorAsState(target.bg, spec, label = "chalkBg")
    val panel by animateColorAsState(target.panel, spec, label = "chalkPanel")
    val chalk by animateColorAsState(target.chalk, spec, label = "chalkInk")
    val chalkMuted by animateColorAsState(target.chalkMuted, spec, label = "chalkMuted")
    val yellow by animateColorAsState(target.yellow, spec, label = "chalkYellow")
    val blue by animateColorAsState(target.blue, spec, label = "chalkBlue")
    val pink by animateColorAsState(target.pink, spec, label = "chalkPink")
    val glow1 by animateColorAsState(target.glow1, spec, label = "chalkGlow1")
    val glow2 by animateColorAsState(target.glow2, spec, label = "chalkGlow2")
    val border by animateColorAsState(target.border, spec, label = "chalkBorder")
    val scrim by animateColorAsState(target.scrim, spec, label = "chalkScrim")

    val animatedPalette = ChalkPalette(
        id = target.id,
        name = target.name,
        bg = bg,
        panel = panel,
        chalk = chalk,
        chalkMuted = chalkMuted,
        yellow = yellow,
        blue = blue,
        pink = pink,
        glow1 = glow1,
        glow2 = glow2,
        border = border,
        scrim = scrim,
        isLight = target.isLight,
        oled = target.oled
    )

    val colorScheme = if (target.isLight) {
        lightColorScheme(
            primary = chalk,
            onPrimary = bg,
            secondary = yellow,
            background = bg,
            onBackground = chalk,
            surface = panel,
            onSurface = chalk,
            surfaceVariant = panel,
            onSurfaceVariant = chalkMuted
        )
    } else {
        darkColorScheme(
            primary = chalk,
            onPrimary = bg,
            secondary = yellow,
            background = bg,
            onBackground = chalk,
            surface = panel,
            onSurface = chalk,
            surfaceVariant = panel,
            onSurfaceVariant = chalkMuted
        )
    }

    CompositionLocalProvider(LocalChalkPalette provides animatedPalette) {
        MaterialTheme(
            colorScheme = colorScheme,
            content = content
        )
    }
}

/**
 * Draws a crisp hand-ruled dashed chalk border around a rounded rectangle.
 */
@Composable
fun Modifier.dashedChalkBorder(
    color: Color,
    cornerRadius: Dp = 16.dp,
    strokeWidth: Dp = 1.5.dp,
    dashDp: Dp = 7.dp,
    gapDp: Dp = 4.5.dp
): Modifier {
    val density = LocalDensity.current
    val pathEffect = remember(density, dashDp, gapDp) {
        val dashPx = with(density) { dashDp.toPx() }
        val gapPx = with(density) { gapDp.toPx() }
        PathEffect.dashPathEffect(floatArrayOf(dashPx, gapPx), 0f)
    }
    return this.drawWithContent {
        drawContent()
        val strokePx = strokeWidth.toPx()
        val inset = strokePx / 2f
        val r = (cornerRadius.toPx() - inset).coerceAtLeast(0f)
        drawRoundRect(
            color = color,
            topLeft = Offset(inset, inset),
            size = Size(size.width - strokePx, size.height - strokePx),
            cornerRadius = CornerRadius(r, r),
            style = Stroke(width = strokePx, pathEffect = pathEffect)
        )
    }
}

@Composable
fun ChalkUnderline(
    color: Color,
    width: Dp,
    height: Dp = 3.dp,
    angleDeg: Float = -0.8f,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .width(width)
            .height(height)
            .graphicsLayer { rotationZ = angleDeg }
            .background(color, CircleShape)
    )
}

private data class ChalkDustSpec(
    val xFrac: Float,
    val yFrac: Float,
    val radiusDp: Float,
    val alpha: Float
)

@Composable
fun ChalkDustOverlay(
    chalkColor: Color,
    isLight: Boolean,
    oled: Boolean,
    modifier: Modifier = Modifier
) {
    if (oled && !isLight) return
    val specs = remember {
        val rng = Random(7)
        List(44) {
            ChalkDustSpec(
                xFrac = rng.nextFloat(),
                yFrac = rng.nextFloat(),
                radiusDp = 0.7f + rng.nextFloat() * 1.45f,
                alpha = 0.035f + rng.nextFloat() * 0.085f
            )
        }
    }
    val alphaScale = if (isLight) 0.55f else 1f
    Canvas(modifier = modifier.fillMaxSize()) {
        for (p in specs) {
            drawCircle(
                color = chalkColor.copy(alpha = p.alpha * alphaScale),
                radius = p.radiusDp.dp.toPx(),
                center = Offset(size.width * p.xFrac, size.height * p.yFrac)
            )
        }
    }
}

@Composable
fun ChalkBadge(
    text: String,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(999.dp))
            .background(accentColor.copy(alpha = 0.14f))
            .dashedChalkBorder(
                color = accentColor.copy(alpha = 0.72f),
                cornerRadius = 999.dp,
                strokeWidth = 1.dp,
                dashDp = 4.dp,
                gapDp = 3.dp
            )
            .padding(horizontal = 10.dp, vertical = 3.dp)
    ) {
        Text(
            text = text,
            color = accentColor,
            fontFamily = ChalkFonts.Body,
            fontSize = 11.sp,
            fontWeight = FontWeight.Normal,
            letterSpacing = 0.6.sp
        )
    }
}

/**
 * Reusable TV remote / D-pad / pointer focusable modifier with:
 * - Spring focus scale & vertical lift
 * - Smooth animated dashed chalk focus ring
 * - Tactile click press recoil (0.94x -> 1.0x)
 * - Expanding dashed chalk ripple drawn outside the tile on every click
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun Modifier.tvChalkFocusable(
    cornerRadius: Dp = 14.dp,
    isCircle: Boolean = false,
    focusedScale: Float = 1.07f,
    focusedLiftDp: Dp = 3.dp,
    focusedBg: Color = Color.Unspecified,
    unfocusedBg: Color = Color.Transparent,
    unfocusedBorder: Color = Color.Unspecified,
    focusedBorder: Color = Color.Unspecified,
    dashed: Boolean = true,
    onFocused: (() -> Unit)? = null,
    onLongClick: (() -> Unit)? = null,
    onClick: () -> Unit
): Modifier {
    val palette = LocalChalkPalette.current
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current

    val shape = if (isCircle) CircleShape else RoundedCornerShape(cornerRadius)
    val resolvedUnfocusedBorder = if (unfocusedBorder != Color.Unspecified) unfocusedBorder else palette.border
    val resolvedFocusedBorder = if (focusedBorder != Color.Unspecified) focusedBorder else palette.yellow
    val resolvedFocusedBg = if (focusedBg != Color.Unspecified) focusedBg else unfocusedBg

    val focusScale by animateFloatAsState(
        targetValue = if (isFocused) focusedScale else 1f,
        animationSpec = spring(dampingRatio = 0.70f, stiffness = 380f),
        label = "chalkFocusScale"
    )
    val liftDp by animateDpAsState(
        targetValue = if (isFocused) -focusedLiftDp else 0.dp,
        animationSpec = spring(dampingRatio = 0.74f, stiffness = 360f),
        label = "chalkFocusLift"
    )
    val elevation by animateDpAsState(
        targetValue = if (isFocused) 14.dp else 0.dp,
        animationSpec = spring(dampingRatio = 0.80f, stiffness = 340f),
        label = "chalkFocusElev"
    )
    val bgColor by animateColorAsState(
        targetValue = if (isFocused) resolvedFocusedBg else unfocusedBg,
        animationSpec = tween(durationMillis = 180, easing = FastOutSlowInEasing),
        label = "chalkFocusBg"
    )
    val borderColor by animateColorAsState(
        targetValue = if (isFocused) resolvedFocusedBorder else resolvedUnfocusedBorder,
        animationSpec = tween(durationMillis = 180, easing = FastOutSlowInEasing),
        label = "chalkFocusBorder"
    )
    val borderWidth by animateDpAsState(
        targetValue = if (isFocused) 2.dp else 1.25.dp,
        animationSpec = tween(durationMillis = 180, easing = FastOutSlowInEasing),
        label = "chalkFocusBorderW"
    )

    val pressScale = remember { Animatable(1f) }
    val rippleProgress = remember { Animatable(1f) }
    val rippleDashEffect = remember(density) {
        val d = with(density) { 6.dp.toPx() }
        val g = with(density) { 4.dp.toPx() }
        PathEffect.dashPathEffect(floatArrayOf(d, g), 0f)
    }
    val borderDashEffect = remember(density) {
        val d = with(density) { 6.5.dp.toPx() }
        val g = with(density) { 4.dp.toPx() }
        PathEffect.dashPathEffect(floatArrayOf(d, g), 0f)
    }

    val wrappedClick: () -> Unit = {
        scope.launch {
            pressScale.animateTo(0.94f, tween(65, easing = FastOutLinearInEasing))
            pressScale.animateTo(1f, spring(dampingRatio = 0.54f, stiffness = 520f))
        }
        scope.launch {
            rippleProgress.snapTo(0f)
            rippleProgress.animateTo(1f, tween(340, easing = FastOutSlowInEasing))
        }
        onClick()
    }

    val clickMod = if (onLongClick != null) {
        Modifier.combinedClickable(
            interactionSource = interactionSource,
            indication = null,
            onClick = wrappedClick,
            onLongClick = onLongClick
        )
    } else {
        Modifier.clickable(
            interactionSource = interactionSource,
            indication = null,
            onClick = wrappedClick
        )
    }

    val rippleColor = if (focusedBorder != Color.Unspecified) focusedBorder else palette.yellow

    return this
        .graphicsLayer {
            val s = focusScale * pressScale.value
            scaleX = s
            scaleY = s
            translationY = liftDp.toPx()
        }
        .drawWithContent {
            drawContent()
            val p = rippleProgress.value
            if (p < 0.99f) {
                val expand = 10.dp.toPx() * p
                val alpha = (1f - p) * 0.85f
                val strokeW = (2.2.dp.toPx() * (1f - p * 0.45f)).coerceAtLeast(1f)
                val baseR = if (isCircle) size.minDimension / 2f else cornerRadius.toPx()
                drawRoundRect(
                    color = rippleColor.copy(alpha = alpha),
                    topLeft = Offset(-expand, -expand),
                    size = Size(size.width + expand * 2f, size.height + expand * 2f),
                    cornerRadius = CornerRadius(baseR + expand, baseR + expand),
                    style = Stroke(width = strokeW, pathEffect = rippleDashEffect)
                )
            }
        }
        .shadow(elevation = elevation, shape = shape, clip = false)
        .clip(shape)
        .background(bgColor, shape)
        .drawWithContent {
            drawContent()
            if (borderColor.alpha > 0.01f) {
                val strokePx = borderWidth.toPx()
                val inset = strokePx / 2f
                val r = if (isCircle) {
                    (size.minDimension / 2f - inset).coerceAtLeast(0f)
                } else {
                    (cornerRadius.toPx() - inset).coerceAtLeast(0f)
                }
                drawRoundRect(
                    color = borderColor,
                    topLeft = Offset(inset, inset),
                    size = Size(size.width - strokePx, size.height - strokePx),
                    cornerRadius = CornerRadius(r, r),
                    style = Stroke(
                        width = strokePx,
                        pathEffect = if (dashed) borderDashEffect else null
                    )
                )
            }
        }
        .onFocusChanged { state ->
            if (state.isFocused) onFocused?.invoke()
        }
        .then(clickMod)
}

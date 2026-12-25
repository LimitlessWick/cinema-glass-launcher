package com.cinemaglass.launcher.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.cinemaglass.launcher.model.TvApp
import com.cinemaglass.launcher.model.WatchNextItem
import com.cinemaglass.launcher.ui.theme.GlassColors
import com.cinemaglass.launcher.ui.theme.liquidGlassSurface
import com.cinemaglass.launcher.ui.theme.tvGlassFocusable

@Composable
fun AppOptionsCard(
    app: TvApp,
    isPinned: Boolean,
    canMoveLeft: Boolean,
    canMoveRight: Boolean,
    onOpen: () -> Unit,
    onTogglePin: () -> Unit,
    onMoveLeft: () -> Unit,
    onMoveRight: () -> Unit,
    onHide: () -> Unit,
    onAppInfo: () -> Unit,
    modifier: Modifier = Modifier
) {
    val firstFocus = remember { FocusRequester() }
    LaunchedEffect(app.packageName) { runCatching { firstFocus.requestFocus() } }

    Column(
        modifier = modifier
            .width(340.dp)
            .liquidGlassSurface(RoundedCornerShape(26.dp), GlassColors.SheetBg)
            .clickable(enabled = false, onClick = {})
            .padding(22.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(bottom = 6.dp)
        ) {
            val bmp = app.squareIcon ?: app.tvBanner
            if (bmp != null) {
                Image(
                    bitmap = bmp,
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    filterQuality = FilterQuality.Medium,
                    modifier = Modifier.size(44.dp).clip(RoundedCornerShape(11.dp))
                )
            }
            Text(
                text = app.label,
                color = GlassColors.TextPrimary,
                fontFamily = FontFamily.SansSerif,
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        OptionRow("Open", Icons.Rounded.PlayArrow, onOpen, Modifier.focusRequester(firstFocus))
        OptionRow(if (isPinned) "Unpin from Dock" else "Pin to Dock", Icons.Rounded.PushPin, onTogglePin)
        if (isPinned && (canMoveLeft || canMoveRight)) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                if (canMoveLeft) {
                    OptionRow("Move Left", Icons.AutoMirrored.Rounded.ArrowBack, onMoveLeft, Modifier.weight(1f))
                }
                if (canMoveRight) {
                    OptionRow("Move Right", Icons.AutoMirrored.Rounded.ArrowForward, onMoveRight, Modifier.weight(1f))
                }
            }
        }
        OptionRow("Hide App", Icons.Rounded.VisibilityOff, onHide)
        OptionRow("App Info", Icons.Rounded.Info, onAppInfo)
    }
}

@Composable
private fun OptionRow(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .tvGlassFocusable(
                cornerRadius = 14.dp,
                focusedScale = 1.03f,
                focusedBg = GlassColors.TileFocusedBg,
                unfocusedBg = Color(0x16FFFFFF),
                showFocusSheen = false,
                onClick = onClick
            )
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(icon, contentDescription = null, tint = GlassColors.TextPrimary, modifier = Modifier.size(16.dp))
        Text(label, color = GlassColors.TextPrimary, fontFamily = FontFamily.SansSerif, fontSize = 13.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
fun WatchNextDetailsCard(
    item: WatchNextItem,
    onResume: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val resumeFocus = remember { FocusRequester() }
    LaunchedEffect(item.id) { runCatching { resumeFocus.requestFocus() } }

    Column(
        modifier = modifier
            .width(500.dp)
            .liquidGlassSurface(RoundedCornerShape(26.dp), GlassColors.SheetBg)
            .clickable(enabled = false, onClick = {})
    ) {
        if (!item.posterUri.isNullOrBlank()) {
            Box(modifier = Modifier.fillMaxWidth().height(200.dp)) {
                AsyncImage(
                    model = item.posterUri,
                    contentDescription = item.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                0.35f to Color.Transparent,
                                1.0f to GlassColors.SheetBg
                            )
                        )
                )
            }
        }
        Column(modifier = Modifier.padding(horizontal = 24.dp, vertical = 20.dp)) {
            Text(
                text = item.title,
                color = GlassColors.TextPrimary,
                fontFamily = FontFamily.SansSerif,
                fontSize = 26.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = (-0.5).sp
            )
            val info = listOfNotNull(
                item.providerLabel.takeIf { it.isNotBlank() },
                item.subtitle.takeIf { it.isNotBlank() },
                item.remainingLabel.takeIf { it.isNotBlank() }
            ).joinToString(" · ")
            if (info.isNotBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(info, color = GlassColors.TextSecondary, fontFamily = FontFamily.SansSerif, fontSize = 13.sp)
            }
            Spacer(modifier = Modifier.height(18.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier
                        .focusRequester(resumeFocus)
                        .height(40.dp)
                        .tvGlassFocusable(
                            cornerRadius = 999.dp,
                            focusedBg = Color.White,
                            unfocusedBg = GlassColors.ActivePill,
                            showUnfocusedBorder = false,
                            showFocusSheen = false,
                            onClick = onResume
                        )
                        .padding(horizontal = 22.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = GlassColors.TextOnLight, modifier = Modifier.size(18.dp))
                    Text("Resume", color = GlassColors.TextOnLight, fontFamily = FontFamily.SansSerif, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
                Box(
                    modifier = Modifier
                        .height(40.dp)
                        .tvGlassFocusable(
                            cornerRadius = 999.dp,
                            focusedBg = GlassColors.TileFocusedBg,
                            unfocusedBg = Color(0x1EFFFFFF),
                            showFocusSheen = false,
                            onClick = onClose
                        )
                        .padding(horizontal = 20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Close", color = GlassColors.TextPrimary, fontFamily = FontFamily.SansSerif, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                }
            }
        }
    }
}

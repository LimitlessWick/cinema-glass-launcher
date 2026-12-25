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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.cinemaglass.launcher.model.TvApp
import com.cinemaglass.launcher.model.WatchNextItem
import com.cinemaglass.launcher.ui.theme.ChalkBadge
import com.cinemaglass.launcher.ui.theme.ChalkFonts
import com.cinemaglass.launcher.ui.theme.ChalkUnderline
import com.cinemaglass.launcher.ui.theme.LocalChalkPalette
import com.cinemaglass.launcher.ui.theme.dashedChalkBorder
import com.cinemaglass.launcher.ui.theme.tvChalkFocusable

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
    val palette = LocalChalkPalette.current
    val firstFocus = remember { FocusRequester() }
    LaunchedEffect(app.packageName) { runCatching { firstFocus.requestFocus() } }

    Column(
        modifier = modifier
            .width(360.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(palette.panel.copy(alpha = if (palette.isLight) 0.96f else 0.95f))
            .dashedChalkBorder(
                color = palette.border,
                cornerRadius = 24.dp,
                strokeWidth = 1.5.dp
            )
            .clickable(enabled = false, onClick = {})
            .padding(24.dp),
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
                    bitmap = bmp.asImageBitmap(),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    filterQuality = FilterQuality.High,
                    modifier = Modifier.size(48.dp).clip(RoundedCornerShape(12.dp))
                )
            }
            Column {
                Text(app.label, color = palette.chalk, fontFamily = ChalkFonts.Title, fontSize = 24.sp, lineHeight = 26.sp)
                ChalkUnderline(color = palette.yellow, width = 42.dp, height = 2.dp)
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    if (isPinned) "Pinned to Dock" else "Not in Dock",
                    color = palette.chalkMuted,
                    fontFamily = ChalkFonts.Body,
                    fontSize = 11.sp
                )
            }
        }

        OptionRow("Open App", Icons.Rounded.PlayArrow, onOpen, Modifier.focusRequester(firstFocus))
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
    val palette = LocalChalkPalette.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .tvChalkFocusable(
                cornerRadius = 12.dp,
                focusedScale = 1.03f,
                focusedLiftDp = 1.dp,
                focusedBg = palette.chalk.copy(alpha = 0.16f),
                unfocusedBg = palette.bg.copy(alpha = 0.55f),
                onClick = onClick
            )
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(icon, contentDescription = null, tint = palette.chalk, modifier = Modifier.size(16.dp))
        Text(label, color = palette.chalk, fontFamily = ChalkFonts.Body, fontSize = 14.sp)
    }
}

@Composable
fun WatchNextDetailsCard(
    item: WatchNextItem,
    onResume: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalChalkPalette.current
    val resumeFocus = remember { FocusRequester() }
    LaunchedEffect(item.id) { runCatching { resumeFocus.requestFocus() } }

    Column(
        modifier = modifier
            .width(520.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(palette.panel.copy(alpha = if (palette.isLight) 0.96f else 0.95f))
            .dashedChalkBorder(
                color = palette.border,
                cornerRadius = 24.dp,
                strokeWidth = 1.5.dp
            )
            .clickable(enabled = false, onClick = {})
    ) {
        if (!item.posterUri.isNullOrBlank()) {
            Box(modifier = Modifier.fillMaxWidth().height(210.dp)) {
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
                                1.0f to palette.panel
                            )
                        )
                )
            }
        }
        Column(modifier = Modifier.padding(horizontal = 24.dp, vertical = 20.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (item.providerLabel.isNotBlank()) {
                    ChalkBadge(item.providerLabel.uppercase(), palette.blue)
                }
                if (item.videoQualityBadge.isNotBlank()) {
                    ChalkBadge(item.videoQualityBadge, palette.yellow)
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = item.title,
                color = palette.chalk,
                fontFamily = ChalkFonts.Title,
                fontSize = 32.sp,
                lineHeight = 34.sp
            )
            Spacer(modifier = Modifier.height(4.dp))
            ChalkUnderline(color = palette.yellow, width = 62.dp, height = 2.5.dp)
            val info = listOfNotNull(
                item.subtitle.takeIf { it.isNotBlank() },
                item.remainingLabel.takeIf { it.isNotBlank() }
            ).joinToString("  ·  ")
            if (info.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(info, color = palette.chalkMuted, fontFamily = ChalkFonts.Body, fontSize = 14.sp)
            }
            Spacer(modifier = Modifier.height(18.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier
                        .focusRequester(resumeFocus)
                        .tvChalkFocusable(
                            cornerRadius = 999.dp,
                            focusedBg = palette.chalk,
                            unfocusedBg = palette.chalk.copy(alpha = 0.92f),
                            unfocusedBorder = Color.Transparent,
                            dashed = false,
                            onClick = onResume
                        )
                        .padding(horizontal = 22.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = palette.bg, modifier = Modifier.size(18.dp))
                    Text("Resume", color = palette.bg, fontFamily = ChalkFonts.Body, fontSize = 14.sp)
                }
                Box(
                    modifier = Modifier
                        .tvChalkFocusable(
                            cornerRadius = 999.dp,
                            focusedBg = palette.chalk.copy(alpha = 0.16f),
                            unfocusedBg = palette.bg.copy(alpha = 0.55f),
                            onClick = onClose
                        )
                        .padding(horizontal = 20.dp, vertical = 10.dp)
                ) {
                    Text("Close", color = palette.chalk, fontFamily = ChalkFonts.Body, fontSize = 14.sp)
                }
            }
        }
    }
}

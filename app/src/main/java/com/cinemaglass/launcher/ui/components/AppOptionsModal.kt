package com.cinemaglass.launcher.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.cinemaglass.launcher.model.TvApp
import com.cinemaglass.launcher.model.WatchNextItem
import com.cinemaglass.launcher.ui.theme.CinemaColors
import com.cinemaglass.launcher.ui.theme.CinemaFonts
import com.cinemaglass.launcher.ui.theme.tvGlassFocusable

@Composable
fun AppOptionsModal(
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
    onClose: () -> Unit
) {
    val firstFocus = remember { FocusRequester() }
    LaunchedEffect(Unit) { runCatching { firstFocus.requestFocus() } }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xA605070B))
            .clickable(onClick = onClose),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .width(340.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(CinemaColors.FrostedDrawer)
                .border(1.dp, CinemaColors.Hairline, RoundedCornerShape(22.dp))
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
                        bitmap = bmp.asImageBitmap(),
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        filterQuality = FilterQuality.High,
                        modifier = Modifier.size(46.dp).clip(RoundedCornerShape(11.dp))
                    )
                }
                Column {
                    Text(app.label, color = CinemaColors.Ivory, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                    Text(
                        if (isPinned) "Pinned to Dock" else "Not in Dock",
                        color = CinemaColors.IvoryMuted,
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
                shape = RoundedCornerShape(12.dp),
                focusedScale = 1.03f,
                focusedBg = Color(0x30FFFFFF),
                unfocusedBg = Color(0x16FFFFFF),
                onClick = onClick
            )
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(icon, contentDescription = null, tint = CinemaColors.Ivory, modifier = Modifier.size(16.dp))
        Text(label, color = CinemaColors.Ivory, fontSize = 13.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
fun WatchNextDetailsModal(
    item: WatchNextItem,
    onResume: () -> Unit,
    onClose: () -> Unit
) {
    val resumeFocus = remember { FocusRequester() }
    LaunchedEffect(Unit) { runCatching { resumeFocus.requestFocus() } }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xA605070B))
            .clickable(onClick = onClose),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .width(520.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(Color(0xF00E1117))
                .border(1.dp, CinemaColors.Hairline, RoundedCornerShape(22.dp))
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
                                    1.0f to Color(0xF00E1117)
                                )
                            )
                    )
                }
            }
            Column(modifier = Modifier.padding(horizontal = 24.dp, vertical = 20.dp)) {
                Text(
                    text = listOfNotNull(
                        item.providerLabel.takeIf { it.isNotBlank() }?.uppercase(),
                        item.videoQualityBadge.takeIf { it.isNotBlank() }
                    ).joinToString("  ·  "),
                    color = CinemaColors.WarmAmber,
                    fontSize = 11.sp,
                    letterSpacing = 1.4.sp,
                    fontWeight = FontWeight.Medium
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = item.title,
                    color = CinemaColors.Ivory,
                    fontFamily = CinemaFonts.DisplaySerif,
                    fontSize = 30.sp
                )
                val info = listOfNotNull(
                    item.subtitle.takeIf { it.isNotBlank() },
                    item.remainingLabel.takeIf { it.isNotBlank() }
                ).joinToString("  ·  ")
                if (info.isNotBlank()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(info, color = CinemaColors.IvoryMuted, fontSize = 13.sp)
                }
                Spacer(modifier = Modifier.height(18.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier
                            .focusRequester(resumeFocus)
                            .tvGlassFocusable(
                                shape = RoundedCornerShape(999.dp),
                                focusedBg = Color(0x52FFFFFF),
                                unfocusedBg = CinemaColors.PillFill,
                                onClick = onResume
                            )
                            .padding(horizontal = 22.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = CinemaColors.Ivory, modifier = Modifier.size(18.dp))
                        Text("Resume", color = CinemaColors.Ivory, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                    }
                    Box(
                        modifier = Modifier
                            .tvGlassFocusable(
                                shape = RoundedCornerShape(999.dp),
                                focusedBg = Color(0x30FFFFFF),
                                unfocusedBg = Color(0x18FFFFFF),
                                onClick = onClose
                            )
                            .padding(horizontal = 20.dp, vertical = 10.dp)
                    ) {
                        Text("Close", color = CinemaColors.Ivory, fontSize = 13.sp)
                    }
                }
            }
        }
    }
}

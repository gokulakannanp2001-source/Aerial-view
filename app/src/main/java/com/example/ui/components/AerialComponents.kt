package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.focusable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.rounded.UsbOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.example.R
import com.example.data.model.UsbVideoItem
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CharcoalMist
import com.example.ui.theme.GlacierIce
import com.example.ui.theme.MutedCloud
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.SlateGlass
import com.example.ui.theme.SoftMist
import com.example.ui.theme.SoftRose
import kotlin.math.abs

private fun cardPaletteFor(seed: String): List<Color> {
    val palettes = listOf(
        listOf(Color(0xFF15305B), Color(0xFF0A0E17)),
        listOf(Color(0xFF31244A), Color(0xFF0D111A)),
        listOf(Color(0xFF143A34), Color(0xFF0A1014)),
        listOf(Color(0xFF10374F), Color(0xFF080D14)),
        listOf(Color(0xFF3E2A19), Color(0xFF110D0A)),
        listOf(Color(0xFF1E3046), Color(0xFF0B0F17))
    )
    val idx = abs(seed.hashCode()) % palettes.size
    return palettes[idx]
}

@Composable
fun Modifier.tvFocusScale(
    shape: Shape,
    focusedBorderColor: Color = GlacierIce,
    unfocusedBorderColor: Color = BorderHairline.copy(alpha = 0.55f),
    scaleFocused: Float = 1.04f,
    onFocusChange: ((Boolean) -> Unit)? = null
): Modifier {
    var focused by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (focused) scaleFocused else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "tv_focus_scale"
    )
    val borderColor by animateColorAsState(
        targetValue = if (focused) focusedBorderColor else unfocusedBorderColor,
        label = "tv_focus_border"
    )
    return this
        .zIndex(if (focused) 2f else 0f)
        .scale(scale)
        .onFocusChanged {
            focused = it.isFocused
            onFocusChange?.invoke(it.isFocused)
        }
        .border(
            width = if (focused) 2.5.dp else 1.dp,
            color = borderColor,
            shape = shape
        )
}

@Composable
fun FolderFilterPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isFocused by remember { mutableStateOf(false) }
    val bgColor by animateColorAsState(
        targetValue = when {
            isFocused -> SoftMist
            selected -> GlacierIce
            else -> CharcoalMist.copy(alpha = 0.85f)
        },
        label = "chip_bg"
    )
    val contentColor by animateColorAsState(
        targetValue = if (selected || isFocused) ObsidianVoid else SoftMist.copy(alpha = 0.9f),
        label = "chip_fg"
    )
    val pillShape = RoundedCornerShape(50)

    Surface(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .tvFocusScale(
                shape = pillShape,
                focusedBorderColor = GlacierIce,
                unfocusedBorderColor = if (selected) Color.Transparent else BorderHairline.copy(alpha = 0.7f),
                scaleFocused = 1.06f,
                onFocusChange = { isFocused = it }
            )
            .clip(pillShape)
            .focusable()
            .clickable(onClick = onClick)
            .testTag("folder_chip_${label.lowercase()}"),
        shape = pillShape,
        color = bgColor
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Folder,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Single-stop D-pad friendly widescreen Android TV card for a local USB video.
 * Press OK to play immediately; hold OK to toggle favorite.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun TvVideoCard(
    video: UsbVideoItem,
    isFavorite: Boolean,
    onPlayClick: () -> Unit,
    onFavoriteClick: () -> Unit,
    onFocused: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val cardShape = RoundedCornerShape(22.dp)
    val cardGradient = Brush.linearGradient(colors = cardPaletteFor(video.folderName + video.title))
    var cardFocused by remember { mutableStateOf(false) }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(170.dp)
            .tvFocusScale(
                shape = cardShape,
                focusedBorderColor = GlacierIce,
                unfocusedBorderColor = BorderHairline.copy(alpha = 0.55f),
                scaleFocused = 1.045f,
                onFocusChange = { focused ->
                    cardFocused = focused
                    if (focused) onFocused?.invoke()
                }
            )
            .clip(cardShape)
            .focusable()
            .combinedClickable(
                onClick = onPlayClick,
                onLongClick = onFavoriteClick
            )
            .testTag("usb_video_card_${video.id.hashCode()}"),
        shape = cardShape,
        color = CharcoalMist,
        tonalElevation = if (cardFocused) 10.dp else 2.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(cardGradient)
                .padding(18.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Movie,
                contentDescription = null,
                tint = GlacierIce.copy(alpha = if (cardFocused) 0.22f else 0.09f),
                modifier = Modifier
                    .size(88.dp)
                    .align(Alignment.CenterEnd)
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(90.dp)
                    .align(Alignment.BottomCenter)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, ObsidianVoid.copy(alpha = 0.55f))
                        )
                    )
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopStart),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    MetadataBadge(
                        text = video.extensionBadge,
                        background = if (cardFocused) GlacierIce else ObsidianVoid.copy(alpha = 0.48f),
                        contentColor = if (cardFocused) ObsidianVoid else GlacierIce
                    )
                    if (video.formattedSize.isNotBlank()) {
                        MetadataBadge(
                            text = video.formattedSize,
                            background = ObsidianVoid.copy(alpha = 0.5f),
                            contentColor = ChampagneGold
                        )
                    }
                }

                if (isFavorite) {
                    Surface(
                        shape = CircleShape,
                        color = ObsidianVoid.copy(alpha = 0.55f)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Favorite,
                            contentDescription = stringResource(R.string.cd_favorite),
                            tint = SoftRose,
                            modifier = Modifier
                                .padding(6.dp)
                                .size(15.dp)
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomStart),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (cardFocused) {
                        Box(
                            modifier = Modifier
                                .size(26.dp)
                                .clip(CircleShape)
                                .background(GlacierIce),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.PlayArrow,
                                contentDescription = null,
                                tint = ObsidianVoid,
                                modifier = Modifier.size(17.dp)
                            )
                        }
                    }
                    Text(
                        text = video.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = SoftMist,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                }

                Text(
                    text = video.folderName,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (cardFocused) SoftMist.copy(alpha = 0.85f) else MutedCloud,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                if (cardFocused) {
                    Text(
                        text = if (isFavorite) "OK Play  ·  Hold OK Remove" else "OK Play  ·  Hold OK Save",
                        style = MaterialTheme.typography.labelSmall,
                        color = GlacierIce.copy(alpha = 0.92f)
                    )
                }
            }
        }
    }
}

@Composable
fun MetadataBadge(
    text: String,
    background: Color,
    contentColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(6.dp),
        color = background
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = contentColor,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}

@Composable
fun LibraryLoadingView(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 64.dp, horizontal = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        CircularProgressIndicator(
            color = GlacierIce,
            strokeWidth = 3.5.dp,
            modifier = Modifier.size(48.dp)
        )
        Text(
            text = stringResource(R.string.loading_usb),
            style = MaterialTheme.typography.titleMedium,
            color = MutedCloud,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun LibraryErrorView(
    message: String,
    onRetry: () -> Unit,
    onSelectFolder: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        shape = RoundedCornerShape(24.dp),
        color = CharcoalMist,
        border = BorderStroke(1.dp, BorderHairline)
    ) {
        Column(
            modifier = Modifier.padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(SlateGlass),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.UsbOff,
                    contentDescription = null,
                    tint = ChampagneGold,
                    modifier = Modifier.size(32.dp)
                )
            }
            Text(
                text = stringResource(R.string.error_usb_title),
                style = MaterialTheme.typography.headlineSmall,
                color = SoftMist,
                textAlign = TextAlign.Center
            )
            Text(
                text = message.ifBlank { stringResource(R.string.error_usb_subtitle) },
                style = MaterialTheme.typography.bodyLarge,
                color = MutedCloud,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                val btnShape = RoundedCornerShape(50)
                Button(
                    onClick = onSelectFolder,
                    shape = btnShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = GlacierIce,
                        contentColor = ObsidianVoid
                    ),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .tvFocusScale(
                            shape = btnShape,
                            focusedBorderColor = SoftMist,
                            unfocusedBorderColor = Color.Transparent,
                            scaleFocused = 1.07f
                        )
                        .testTag("error_select_folder_button")
                ) {
                    Text(text = stringResource(R.string.action_select_usb_folder))
                }
                Button(
                    onClick = onRetry,
                    shape = btnShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SlateGlass,
                        contentColor = SoftMist
                    ),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .tvFocusScale(
                            shape = btnShape,
                            focusedBorderColor = GlacierIce,
                            unfocusedBorderColor = Color.Transparent,
                            scaleFocused = 1.07f
                        )
                        .testTag("retry_scan_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Refresh,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = stringResource(R.string.action_retry))
                }
            }
        }
    }
}

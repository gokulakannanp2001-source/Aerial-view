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
import androidx.compose.material.icons.filled.Landscape
import androidx.compose.material.icons.filled.LocationCity
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Water
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.rounded.CloudOff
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.example.R
import com.example.data.model.AerialAsset
import com.example.data.model.AerialCategory
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CharcoalMist
import com.example.ui.theme.GlacierDeep
import com.example.ui.theme.GlacierIce
import com.example.ui.theme.MutedCloud
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.SlateGlass
import com.example.ui.theme.SoftMist
import com.example.ui.theme.SoftRose

fun AerialCategory.icon(): ImageVector = when (this) {
    AerialCategory.ALL -> Icons.Filled.Public
    AerialCategory.SPACE -> Icons.Filled.RocketLaunch
    AerialCategory.CITY -> Icons.Filled.LocationCity
    AerialCategory.NATURE -> Icons.Filled.Landscape
    AerialCategory.OCEAN -> Icons.Filled.Water
    AerialCategory.DESERT -> Icons.Filled.WbSunny
    AerialCategory.EARTH -> Icons.Filled.Public
}

fun AerialCategory.accentGradient(): List<Color> = when (this) {
    AerialCategory.SPACE -> listOf(Color(0xFF15305B), Color(0xFF0A0E17))
    AerialCategory.CITY -> listOf(Color(0xFF35264E), Color(0xFF0D111A))
    AerialCategory.NATURE -> listOf(Color(0xFF163D36), Color(0xFF0A1014))
    AerialCategory.OCEAN -> listOf(Color(0xFF113A53), Color(0xFF080D14))
    AerialCategory.DESERT -> listOf(Color(0xFF47301C), Color(0xFF110D0A))
    else -> listOf(Color(0xFF1E334D), Color(0xFF0B0F17))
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
fun CategoryFilterPill(
    category: AerialCategory,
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
            .testTag("category_chip_${category.name.lowercase()}"),
        shape = pillShape,
        color = bgColor
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = category.icon(),
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = category.displayName,
                style = MaterialTheme.typography.labelLarge,
                color = contentColor
            )
        }
    }
}

/**
 * Single-stop D-pad friendly widescreen Android TV card.
 * Press OK to play, hold OK to toggle favorite—keeps grid navigation smooth with zero trapped inner buttons.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun TvAerialCard(
    asset: AerialAsset,
    isFavorite: Boolean,
    onPlayClick: () -> Unit,
    onFavoriteClick: () -> Unit,
    onFocused: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val captionPreview = asset.captionAtSeconds(0L)
    val cardShape = RoundedCornerShape(22.dp)
    val cardGradient = Brush.linearGradient(colors = asset.category.accentGradient())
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
            .testTag("aerial_card_${asset.id}"),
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
            // Subtle oversized decorative emblem in background
            Icon(
                imageVector = asset.category.icon(),
                contentDescription = null,
                tint = GlacierIce.copy(alpha = if (cardFocused) 0.24f else 0.09f),
                modifier = Modifier
                    .size(92.dp)
                    .align(Alignment.CenterEnd)
            )

            // Subtle dark bottom vignette for effortless text contrast across the room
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

            // Top badges + passive favorite badge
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
                        text = asset.category.displayName.uppercase(),
                        background = if (cardFocused) GlacierIce else ObsidianVoid.copy(alpha = 0.45f),
                        contentColor = if (cardFocused) ObsidianVoid else GlacierIce
                    )
                    asset.availableQualityBadges.firstOrNull()?.let { badge ->
                        MetadataBadge(
                            text = badge,
                            background = ObsidianVoid.copy(alpha = 0.5f),
                            contentColor = if (badge.contains("4K")) ChampagneGold else SoftMist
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

            // Bottom title, location preview, and focus action hint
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
                        text = asset.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = SoftMist,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                }

                if (!captionPreview.isNullOrBlank()) {
                    Text(
                        text = captionPreview,
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (cardFocused) SoftMist.copy(alpha = 0.85f) else MutedCloud,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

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
fun CatalogLoadingView(modifier: Modifier = Modifier) {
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
            text = stringResource(R.string.loading_catalog),
            style = MaterialTheme.typography.titleMedium,
            color = MutedCloud,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun CatalogErrorView(
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 24.dp),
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
                    imageVector = Icons.Rounded.CloudOff,
                    contentDescription = null,
                    tint = ChampagneGold,
                    modifier = Modifier.size(32.dp)
                )
            }
            Text(
                text = stringResource(R.string.error_feed_title),
                style = MaterialTheme.typography.headlineSmall,
                color = SoftMist,
                textAlign = TextAlign.Center
            )
            Text(
                text = message.ifBlank { stringResource(R.string.error_feed_subtitle) },
                style = MaterialTheme.typography.bodyLarge,
                color = MutedCloud,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            val btnShape = RoundedCornerShape(50)
            Button(
                onClick = onRetry,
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
                    .testTag("retry_feed_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.Refresh,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = stringResource(R.string.action_retry))
            }
        }
    }
}

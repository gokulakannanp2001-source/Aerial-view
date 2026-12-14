package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.AerialAsset
import com.example.data.model.AerialCatalogState
import com.example.data.model.AerialCategory
import com.example.ui.components.CatalogErrorView
import com.example.ui.components.CatalogLoadingView
import com.example.ui.components.CategoryFilterPill
import com.example.ui.components.TvAerialCard
import com.example.ui.components.tvFocusScale
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CharcoalMist
import com.example.ui.theme.GlacierIce
import com.example.ui.theme.MutedCloud
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.SlateGlass
import com.example.ui.theme.SoftMist

@Composable
fun ExploreScreen(
    catalogState: AerialCatalogState,
    filteredAssets: List<AerialAsset>,
    selectedCategory: AerialCategory,
    favoriteIds: Set<String>,
    onSelectCategory: (AerialCategory) -> Unit,
    onStartScreensaver: (List<AerialAsset>, Boolean) -> Unit,
    onPlayAsset: (AerialAsset, List<AerialAsset>) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    val allAssets = (catalogState as? AerialCatalogState.Success)?.assets.orEmpty()

    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 250.dp),
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 32.dp, vertical = 22.dp),
        horizontalArrangement = Arrangement.spacedBy(18.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.headlineLarge,
                        color = SoftMist
                    )
                    Text(
                        text = if (allAssets.isNotEmpty()) {
                            "${allAssets.size} Apple Aerial streams ready for TV"
                        } else {
                            "Apple TV Aerials for Android TV"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedCloud
                    )
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = SlateGlass,
                    border = BorderStroke(1.dp, BorderHairline)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = ChampagneGold,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "4K HDR · 1080p",
                            style = MaterialTheme.typography.labelSmall,
                            color = SoftMist
                        )
                    }
                }
            }
        }

        item(span = { GridItemSpan(maxLineSpan) }) {
            TvHeroBanner(
                enabled = allAssets.isNotEmpty(),
                onStart = { onStartScreensaver(filteredAssets.ifEmpty { allAssets }, false) },
                onShuffle = { onStartScreensaver(filteredAssets.ifEmpty { allAssets }, true) }
            )
        }

        item(span = { GridItemSpan(maxLineSpan) }) {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(vertical = 4.dp)
            ) {
                items(AerialCategory.entries) { category ->
                    CategoryFilterPill(
                        category = category,
                        selected = category == selectedCategory,
                        onClick = { onSelectCategory(category) }
                    )
                }
            }
        }

        when (catalogState) {
            is AerialCatalogState.Loading -> {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    CatalogLoadingView()
                }
            }
            is AerialCatalogState.Error -> {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    CatalogErrorView(
                        message = catalogState.message,
                        onRetry = onRetry
                    )
                }
            }
            is AerialCatalogState.Success -> {
                if (filteredAssets.isEmpty()) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            color = CharcoalMist,
                            border = BorderStroke(1.dp, BorderHairline)
                        ) {
                            Column(
                                modifier = Modifier.padding(32.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "No aerials in this category",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = SoftMist
                                )
                            }
                        }
                    }
                } else {
                    items(
                        items = filteredAssets,
                        key = { it.id }
                    ) { asset ->
                        TvAerialCard(
                            asset = asset,
                            isFavorite = asset.id in favoriteIds,
                            onPlayClick = { onPlayAsset(asset, filteredAssets) },
                            onFavoriteClick = { onToggleFavorite(asset.id) }
                        )
                    }
                }
            }
        }

        item(span = { GridItemSpan(maxLineSpan) }) {
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun TvHeroBanner(
    enabled: Boolean,
    onStart: () -> Unit,
    onShuffle: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(240.dp)
            .clip(RoundedCornerShape(28.dp))
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_hero_aerial_1797239697310),
            contentDescription = stringResource(R.string.cd_hero_image),
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            ObsidianVoid.copy(alpha = 0.92f),
                            ObsidianVoid.copy(alpha = 0.62f),
                            ObsidianVoid.copy(alpha = 0.18f)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 32.dp, vertical = 26.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Surface(
                shape = RoundedCornerShape(50),
                color = ObsidianVoid.copy(alpha = 0.65f),
                border = BorderStroke(1.dp, GlacierIce.copy(alpha = 0.45f))
            ) {
                Text(
                    text = stringResource(R.string.hero_badge),
                    style = MaterialTheme.typography.labelSmall,
                    color = GlacierIce,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(R.string.hero_title),
                    style = MaterialTheme.typography.displayMedium,
                    color = SoftMist
                )
                Text(
                    text = stringResource(R.string.hero_subtitle),
                    style = MaterialTheme.typography.bodyLarge,
                    color = SoftMist.copy(alpha = 0.82f),
                    maxLines = 2
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val btnShape = RoundedCornerShape(50)
                    Button(
                        onClick = onStart,
                        enabled = enabled,
                        shape = btnShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = GlacierIce,
                            contentColor = ObsidianVoid,
                            disabledContainerColor = SlateGlass,
                            disabledContentColor = MutedCloud
                        ),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .tvFocusScale(
                                shape = btnShape,
                                focusedBorderColor = SoftMist,
                                unfocusedBorderColor = Color.Transparent,
                                scaleFocused = 1.07f
                            )
                            .testTag("start_screensaver_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = stringResource(R.string.action_start_screensaver))
                    }
                    OutlinedButton(
                        onClick = onShuffle,
                        enabled = enabled,
                        shape = btnShape,
                        border = BorderStroke(
                            1.dp,
                            if (enabled) SoftMist.copy(alpha = 0.45f) else BorderHairline
                        ),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = ObsidianVoid.copy(alpha = 0.55f),
                            contentColor = SoftMist,
                            disabledContentColor = MutedCloud
                        ),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .tvFocusScale(
                                shape = btnShape,
                                focusedBorderColor = GlacierIce,
                                unfocusedBorderColor = Color.Transparent,
                                scaleFocused = 1.07f
                            )
                            .testTag("shuffle_screensaver_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Shuffle,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = stringResource(R.string.action_shuffle_play))
                    }
                }
            }
        }
    }
}

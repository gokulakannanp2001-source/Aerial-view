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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Shuffle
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.UsbVideoItem
import com.example.ui.components.TvVideoCard
import com.example.ui.components.tvFocusScale
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.CharcoalMist
import com.example.ui.theme.GlacierIce
import com.example.ui.theme.MutedCloud
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.SoftMist

@Composable
fun FavoritesScreen(
    favoriteVideos: List<UsbVideoItem>,
    onStartFavorites: (List<UsbVideoItem>, Boolean) -> Unit,
    onPlayVideo: (UsbVideoItem, List<UsbVideoItem>) -> Unit,
    onToggleFavorite: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 250.dp),
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 36.dp, vertical = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = stringResource(R.string.nav_favorites),
                        style = MaterialTheme.typography.headlineLarge,
                        color = SoftMist
                    )
                    Text(
                        text = if (favoriteVideos.isEmpty()) {
                            "Curate your own USB screensaver rotation"
                        } else {
                            "${favoriteVideos.size} saved USB videos in your rotation"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedCloud
                    )
                }

                if (favoriteVideos.isNotEmpty()) {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        val btnShape = RoundedCornerShape(50)
                        Button(
                            onClick = { onStartFavorites(favoriteVideos, false) },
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
                                .testTag("play_favorites_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = "Play Saved")
                        }
                        OutlinedButton(
                            onClick = { onStartFavorites(favoriteVideos, true) },
                            shape = btnShape,
                            border = BorderStroke(1.dp, BorderHairline),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = SoftMist),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .tvFocusScale(
                                    shape = btnShape,
                                    focusedBorderColor = GlacierIce,
                                    unfocusedBorderColor = Color.Transparent,
                                    scaleFocused = 1.07f
                                )
                                .testTag("shuffle_favorites_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Shuffle,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = stringResource(R.string.action_shuffle_play))
                        }
                    }
                }
            }
        }

        if (favoriteVideos.isEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                EmptyTvFavoritesCard()
            }
        } else {
            items(
                items = favoriteVideos,
                key = { it.id }
            ) { video ->
                TvVideoCard(
                    video = video,
                    isFavorite = true,
                    onPlayClick = { onPlayVideo(video, favoriteVideos) },
                    onFavoriteClick = { onToggleFavorite(video.id) }
                )
            }
        }

        item(span = { GridItemSpan(maxLineSpan) }) {
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun EmptyTvFavoritesCard() {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(280.dp),
        shape = RoundedCornerShape(28.dp),
        color = CharcoalMist,
        border = BorderStroke(1.dp, BorderHairline)
    ) {
        Row(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxSize()
                    .clip(RoundedCornerShape(topStart = 28.dp, bottomStart = 28.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_empty_favorites_1797239698302),
                    contentDescription = stringResource(R.string.cd_empty_favorites),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(Color.Transparent, CharcoalMist)
                            )
                        )
                )
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 32.dp)
                    .align(Alignment.CenterVertically),
                horizontalAlignment = Alignment.Start,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = stringResource(R.string.empty_favorites_title),
                    style = MaterialTheme.typography.headlineSmall,
                    color = SoftMist,
                    textAlign = TextAlign.Start
                )
                Text(
                    text = stringResource(R.string.empty_favorites_subtitle),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MutedCloud,
                    textAlign = TextAlign.Start
                )
            }
        }
    }
}

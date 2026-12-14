package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.rounded.Usb
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.UsbLibraryState
import com.example.data.model.UsbVideoItem
import com.example.ui.components.FolderFilterPill
import com.example.ui.components.LibraryErrorView
import com.example.ui.components.LibraryLoadingView
import com.example.ui.components.TvVideoCard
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
    libraryState: UsbLibraryState,
    filteredVideos: List<UsbVideoItem>,
    availableFolders: List<String>,
    selectedFolder: String,
    favoriteIds: Set<String>,
    onSelectFolder: (String) -> Unit,
    onPickUsbFolder: () -> Unit,
    onPickVideoFiles: () -> Unit,
    onAddVideoUrl: () -> Unit,
    onStartScreensaver: (List<UsbVideoItem>, Boolean) -> Unit,
    onPlayVideo: (UsbVideoItem, List<UsbVideoItem>) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onRescan: () -> Unit,
    modifier: Modifier = Modifier
) {
    val allVideos = (libraryState as? UsbLibraryState.Ready)?.videos.orEmpty()
    var spotlightVideo by remember { mutableStateOf<UsbVideoItem?>(null) }
    val primaryCtaFocus = remember { FocusRequester() }

    LaunchedEffect(allVideos.isNotEmpty()) {
        runCatching { primaryCtaFocus.requestFocus() }
    }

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
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.headlineLarge,
                        color = SoftMist
                    )
                    Text(
                        text = if (allVideos.isNotEmpty()) {
                            "${filteredVideos.size} of ${allVideos.size} USB videos ready"
                        } else {
                            "Offline USB Video Screensaver for Android TV"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedCloud
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = ObsidianVoid.copy(alpha = 0.6f),
                        border = BorderStroke(1.dp, BorderHairline.copy(alpha = 0.7f))
                    ) {
                        Text(
                            text = "◀ Menu  ·  OK Play  ·  Hold OK Save",
                            style = MaterialTheme.typography.labelSmall,
                            color = MutedCloud,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = SlateGlass,
                        border = BorderStroke(1.dp, GlacierIce.copy(alpha = 0.35f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Usb,
                                contentDescription = null,
                                tint = GlacierIce,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "LOCAL USB",
                                style = MaterialTheme.typography.labelSmall,
                                color = SoftMist
                            )
                        }
                    }
                }
            }
        }

        item(span = { GridItemSpan(maxLineSpan) }) {
            UsbHeroBanner(
                spotlightVideo = spotlightVideo,
                hasVideos = allVideos.isNotEmpty(),
                primaryCtaFocus = primaryCtaFocus,
                onStart = {
                    val target = spotlightVideo
                    if (target != null && filteredVideos.any { it.id == target.id }) {
                        onPlayVideo(target, filteredVideos)
                    } else if (allVideos.isNotEmpty()) {
                        onStartScreensaver(filteredVideos.ifEmpty { allVideos }, false)
                    } else {
                        onPickUsbFolder()
                    }
                },
                onShuffle = { onStartScreensaver(filteredVideos.ifEmpty { allVideos }, true) },
                onPickUsbFolder = onPickUsbFolder,
                onPickVideoFiles = onPickVideoFiles,
                onAddVideoUrl = onAddVideoUrl
            )
        }

        if (availableFolders.isNotEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(vertical = 4.dp)
                ) {
                    items(availableFolders) { folder ->
                        FolderFilterPill(
                            label = folder,
                            selected = folder == selectedFolder,
                            onClick = {
                                spotlightVideo = null
                                onSelectFolder(folder)
                            }
                        )
                    }
                }
            }
        }

        when (libraryState) {
            is UsbLibraryState.Empty -> {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    EmptyUsbLibraryCard(
                        onPickUsbFolder = onPickUsbFolder,
                        onPickVideoFiles = onPickVideoFiles
                    )
                }
            }
            is UsbLibraryState.Scanning -> {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    LibraryLoadingView()
                }
            }
            is UsbLibraryState.Error -> {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    LibraryErrorView(
                        message = libraryState.message,
                        onRetry = onRescan,
                        onSelectFolder = onPickUsbFolder
                    )
                }
            }
            is UsbLibraryState.Ready -> {
                items(
                    items = filteredVideos,
                    key = { it.id }
                ) { video ->
                    TvVideoCard(
                        video = video,
                        isFavorite = video.id in favoriteIds,
                        onPlayClick = { onPlayVideo(video, filteredVideos) },
                        onFavoriteClick = { onToggleFavorite(video.id) },
                        onFocused = { spotlightVideo = video }
                    )
                }
            }
        }

        item(span = { GridItemSpan(maxLineSpan) }) {
            Spacer(modifier = Modifier.height(28.dp))
        }
    }
}

@Composable
private fun UsbHeroBanner(
    spotlightVideo: UsbVideoItem?,
    hasVideos: Boolean,
    primaryCtaFocus: FocusRequester,
    onStart: () -> Unit,
    onShuffle: () -> Unit,
    onPickUsbFolder: () -> Unit,
    onPickVideoFiles: () -> Unit,
    onAddVideoUrl: () -> Unit
) {
    val badgeText = spotlightVideo?.extensionBadge ?: stringResource(R.string.hero_badge)
    val headlineText = spotlightVideo?.title ?: stringResource(R.string.hero_title)
    val subtitleText = spotlightVideo?.let {
        listOfNotNull(it.folderName, it.formattedSize.takeIf { s -> s.isNotBlank() }).joinToString("  ·  ")
    } ?: stringResource(R.string.hero_subtitle)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(242.dp)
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
                            ObsidianVoid.copy(alpha = 0.94f),
                            ObsidianVoid.copy(alpha = 0.65f),
                            ObsidianVoid.copy(alpha = 0.22f)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 34.dp, vertical = 26.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = ObsidianVoid.copy(alpha = 0.7f),
                    border = BorderStroke(1.dp, GlacierIce.copy(alpha = 0.45f))
                ) {
                    Text(
                        text = badgeText,
                        style = MaterialTheme.typography.labelSmall,
                        color = GlacierIce,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }
                if (spotlightVideo != null && spotlightVideo.formattedSize.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = ObsidianVoid.copy(alpha = 0.65f),
                        border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.4f))
                    ) {
                        Text(
                            text = spotlightVideo.formattedSize,
                            style = MaterialTheme.typography.labelSmall,
                            color = ChampagneGold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                AnimatedContent(
                    targetState = headlineText,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "hero_headline"
                ) { text ->
                    Text(
                        text = text,
                        style = MaterialTheme.typography.displayMedium,
                        color = SoftMist,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                AnimatedContent(
                    targetState = subtitleText,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "hero_subtitle"
                ) { text ->
                    Text(
                        text = text,
                        style = MaterialTheme.typography.bodyLarge,
                        color = SoftMist.copy(alpha = 0.84f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val btnShape = RoundedCornerShape(50)
                    if (hasVideos) {
                        Button(
                            onClick = onStart,
                            shape = btnShape,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = GlacierIce,
                                contentColor = ObsidianVoid
                            ),
                            modifier = Modifier
                                .focusRequester(primaryCtaFocus)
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
                            Text(
                                text = if (spotlightVideo != null) "Play Video" else stringResource(R.string.action_start_screensaver)
                            )
                        }
                        OutlinedButton(
                            onClick = onShuffle,
                            shape = btnShape,
                            border = BorderStroke(1.dp, SoftMist.copy(alpha = 0.45f)),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = ObsidianVoid.copy(alpha = 0.55f),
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
                    } else {
                        Button(
                            onClick = onPickUsbFolder,
                            shape = btnShape,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = GlacierIce,
                                contentColor = ObsidianVoid
                            ),
                            modifier = Modifier
                                .focusRequester(primaryCtaFocus)
                                .minimumInteractiveComponentSize()
                                .tvFocusScale(
                                    shape = btnShape,
                                    focusedBorderColor = SoftMist,
                                    unfocusedBorderColor = Color.Transparent,
                                    scaleFocused = 1.07f
                                )
                                .testTag("select_usb_folder_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.FolderOpen,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(text = stringResource(R.string.action_select_usb_folder))
                        }
                        OutlinedButton(
                            onClick = onPickVideoFiles,
                            shape = btnShape,
                            border = BorderStroke(1.dp, SoftMist.copy(alpha = 0.45f)),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = ObsidianVoid.copy(alpha = 0.55f),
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
                                .testTag("add_video_files_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Add,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(text = stringResource(R.string.action_add_videos))
                        }
                        OutlinedButton(
                            onClick = onAddVideoUrl,
                            shape = btnShape,
                            border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.55f)),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = ObsidianVoid.copy(alpha = 0.55f),
                                contentColor = ChampagneGold
                            ),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .tvFocusScale(
                                    shape = btnShape,
                                    focusedBorderColor = ChampagneGold,
                                    unfocusedBorderColor = Color.Transparent,
                                    scaleFocused = 1.07f
                                )
                                .testTag("add_video_url_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Link,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(text = stringResource(R.string.action_add_url))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyUsbLibraryCard(
    onPickUsbFolder: () -> Unit,
    onPickVideoFiles: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp),
        shape = RoundedCornerShape(24.dp),
        color = CharcoalMist,
        border = BorderStroke(1.dp, BorderHairline)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 32.dp, vertical = 28.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(SlateGlass),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Usb,
                    contentDescription = null,
                    tint = GlacierIce,
                    modifier = Modifier.size(36.dp)
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = stringResource(R.string.empty_usb_title),
                    style = MaterialTheme.typography.headlineSmall,
                    color = SoftMist,
                    textAlign = TextAlign.Start
                )
                Text(
                    text = stringResource(R.string.empty_usb_subtitle),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MutedCloud,
                    textAlign = TextAlign.Start
                )
                Text(
                    text = "Supports MP4, MOV, MKV, WEBM, M4V, AVI, and TS files directly from USB.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = ChampagneGold.copy(alpha = 0.9f)
                )
            }
        }
    }
}

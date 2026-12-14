package com.example.ui.screens

import android.app.Activity
import android.view.WindowManager
import androidx.activity.compose.BackHandler
import androidx.annotation.OptIn
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import com.example.R
import com.example.data.model.AerialAsset
import com.example.data.model.AerialSettings
import com.example.data.model.VideoQuality
import com.example.data.model.supportsHdrPlayback
import com.example.ui.components.tvFocusScale
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.GlacierIce
import com.example.ui.theme.MutedCloud
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.SoftMist
import com.example.ui.theme.SoftRose
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@OptIn(UnstableApi::class)
@Composable
fun FullscreenScreensaver(
    playlist: List<AerialAsset>,
    startIndex: Int,
    settings: AerialSettings,
    favoriteIds: Set<String>,
    onToggleFavorite: (String) -> Unit,
    onExit: () -> Unit
) {
    BackHandler(onBack = onExit)

    val context = LocalContext.current
    val view = LocalView.current
    val rootFocusRequester = remember { FocusRequester() }

    var currentIndex by remember(playlist, startIndex) {
        mutableIntStateOf(startIndex.coerceIn(0, (playlist.size - 1).coerceAtLeast(0)))
    }
    var isPlaying by remember { mutableStateOf(true) }
    var isBuffering by remember { mutableStateOf(true) }
    var errorText by remember { mutableStateOf<String?>(null) }
    var showControls by remember { mutableStateOf(true) }
    var controlsTouchTick by remember { mutableIntStateOf(0) }
    var currentCaption by remember { mutableStateOf<String?>(null) }

    var currentTimeText by remember { mutableStateOf("") }
    var currentDateText by remember { mutableStateOf("") }
    var driftOffset by remember { mutableStateOf(IntOffset.Zero) }

    val currentAsset = playlist.getOrNull(currentIndex)

    LaunchedEffect(Unit) {
        runCatching { rootFocusRequester.requestFocus() }
    }

    val hdrSupported = remember(context) { context.supportsHdrPlayback() }
    val useHdrColorMode = settings.quality == VideoQuality.UHD_4K_HDR && hdrSupported

    DisposableEffect(useHdrColorMode) {
        val activity = context as? Activity
        val window = activity?.window
        window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        val previousColorMode = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            window?.colorMode
        } else {
            null
        }
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            window?.colorMode = if (useHdrColorMode) {
                android.content.pm.ActivityInfo.COLOR_MODE_HDR
            } else {
                android.content.pm.ActivityInfo.COLOR_MODE_DEFAULT
            }
        }
        val insetsController = window?.let { WindowCompat.getInsetsController(it, view) }
        insetsController?.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        insetsController?.hide(WindowInsetsCompat.Type.systemBars())

        onDispose {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O && previousColorMode != null) {
                window?.colorMode = previousColorMode
            }
            insetsController?.show(WindowInsetsCompat.Type.systemBars())
        }
    }

    val exoPlayer = remember(playlist, settings.quality, settings.loopCurrent, hdrSupported) {
        ExoPlayer.Builder(context).build().apply {
            volume = 0f
            videoScalingMode = androidx.media3.common.C.VIDEO_SCALING_MODE_SCALE_TO_FIT_WITH_CROPPING
            repeatMode = if (settings.loopCurrent) {
                Player.REPEAT_MODE_ONE
            } else {
                Player.REPEAT_MODE_ALL
            }
            val mediaItems = playlist.mapNotNull { asset ->
                asset.resolveStreamUrl(settings.quality, hdrSupported)?.let { url ->
                    MediaItem.Builder().setUri(url).setMediaId(asset.id).build()
                }
            }
            if (mediaItems.isNotEmpty()) {
                setMediaItems(mediaItems, currentIndex.coerceIn(0, mediaItems.lastIndex), 0L)
                prepare()
                playWhenReady = true
            }
        }
    }

    DisposableEffect(exoPlayer) {
        val listener = object : Player.Listener {
            override fun onPlaybackStateChanged(playbackState: Int) {
                isBuffering = playbackState == Player.STATE_BUFFERING
                if (playbackState == Player.STATE_READY) {
                    errorText = null
                }
            }

            override fun onIsPlayingChanged(playing: Boolean) {
                isPlaying = playing
            }

            override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                val id = mediaItem?.mediaId ?: return
                val idx = playlist.indexOfFirst { it.id == id }
                if (idx >= 0) {
                    currentIndex = idx
                    errorText = null
                    currentCaption = playlist[idx].captionAtSeconds(0L)
                }
            }

            override fun onPlayerError(error: PlaybackException) {
                errorText = "Stream interrupted — press D-pad Right to skip"
                isBuffering = false
            }
        }
        exoPlayer.addListener(listener)
        onDispose {
            exoPlayer.removeListener(listener)
            exoPlayer.release()
        }
    }

    LaunchedEffect(showControls, controlsTouchTick) {
        if (showControls) {
            delay(4500L)
            showControls = false
        }
    }

    LaunchedEffect(currentAsset, settings.oledDrift, settings.showLocationCaptions) {
        val timeFmt = SimpleDateFormat("HH:mm", Locale.getDefault())
        val dateFmt = SimpleDateFormat("EEEE, MMMM d", Locale.getDefault())
        var tick = 0
        while (true) {
            val now = Date()
            currentTimeText = timeFmt.format(now)
            currentDateText = dateFmt.format(now)

            if (settings.showLocationCaptions && currentAsset != null) {
                val posSec = (exoPlayer.currentPosition / 1000L).coerceAtLeast(0L)
                currentCaption = currentAsset.captionAtSeconds(posSec)
            } else {
                currentCaption = null
            }

            driftOffset = if (settings.oledDrift) {
                val angle = tick * 0.06
                IntOffset(
                    x = (sin(angle) * 20).roundToInt(),
                    y = (cos(angle * 0.7) * 14).roundToInt()
                )
            } else {
                IntOffset.Zero
            }

            tick++
            delay(1000L)
        }
    }

    fun skipNext() {
        controlsTouchTick++
        showControls = true
        if (exoPlayer.hasNextMediaItem()) {
            exoPlayer.seekToNextMediaItem()
        } else if (playlist.isNotEmpty()) {
            exoPlayer.seekTo(0, 0L)
        }
    }

    fun skipPrevious() {
        controlsTouchTick++
        showControls = true
        if (exoPlayer.hasPreviousMediaItem()) {
            exoPlayer.seekToPreviousMediaItem()
        } else if (playlist.isNotEmpty()) {
            exoPlayer.seekTo(playlist.lastIndex, 0L)
        }
    }

    fun togglePlayPause() {
        controlsTouchTick++
        showControls = true
        if (exoPlayer.isPlaying) exoPlayer.pause() else exoPlayer.play()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid)
            .focusRequester(rootFocusRequester)
            .focusable()
            .onPreviewKeyEvent { event ->
                if (event.type == KeyEventType.KeyDown) {
                    when (event.key) {
                        Key.DirectionRight, Key.MediaNext -> {
                            skipNext()
                            true
                        }
                        Key.DirectionLeft, Key.MediaPrevious -> {
                            skipPrevious()
                            true
                        }
                        Key.DirectionCenter, Key.Enter, Key.MediaPlayPause, Key.Spacebar -> {
                            togglePlayPause()
                            true
                        }
                        Key.DirectionUp, Key.DirectionDown -> {
                            showControls = !showControls
                            controlsTouchTick++
                            true
                        }
                        Key.Back, Key.Escape -> {
                            onExit()
                            true
                        }
                        else -> false
                    }
                } else {
                    false
                }
            }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                showControls = !showControls
                controlsTouchTick++
            }
            .testTag("fullscreen_screensaver_root")
    ) {
        AndroidView(
            factory = { ctx ->
                PlayerView(ctx).apply {
                    useController = false
                    resizeMode = AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                    setShowBuffering(PlayerView.SHOW_BUFFERING_NEVER)
                    setShutterBackgroundColor(android.graphics.Color.BLACK)
                    setKeepContentOnPlayerReset(true)
                    setBackgroundColor(android.graphics.Color.BLACK)
                    player = exoPlayer
                }
            },
            update = { playerView ->
                if (playerView.player !== exoPlayer) {
                    playerView.player = exoPlayer
                }
            },
            modifier = Modifier.fillMaxSize()
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(300.dp)
                .align(Alignment.BottomCenter)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            ObsidianVoid.copy(alpha = 0.45f),
                            ObsidianVoid.copy(alpha = 0.88f)
                        )
                    )
                )
        )

        AnimatedVisibility(
            visible = isBuffering && errorText == null,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.Center)
        ) {
            CircularProgressIndicator(
                color = GlacierIce.copy(alpha = 0.85f),
                strokeWidth = 3.dp,
                modifier = Modifier.size(44.dp)
            )
        }

        AnimatedVisibility(
            visible = errorText != null,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.Center)
        ) {
            Surface(
                shape = RoundedCornerShape(50),
                color = ObsidianVoid.copy(alpha = 0.85f),
                border = BorderStroke(1.dp, BorderHairline)
            ) {
                Text(
                    text = errorText.orEmpty(),
                    style = MaterialTheme.typography.titleMedium,
                    color = ChampagneGold,
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp)
                )
            }
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 42.dp, vertical = 34.dp)
                .offset { driftOffset }
                .padding(bottom = if (showControls) 84.dp else 0.dp)
        ) {
            if (settings.showClock) {
                Text(
                    text = currentTimeText,
                    style = MaterialTheme.typography.displayLarge,
                    color = SoftMist.copy(alpha = 0.94f),
                    modifier = Modifier.shadow(16.dp)
                )
                if (settings.showDate) {
                    Text(
                        text = currentDateText,
                        style = MaterialTheme.typography.titleMedium,
                        color = GlacierIce.copy(alpha = 0.92f),
                        modifier = Modifier.padding(start = 2.dp, bottom = 12.dp)
                    )
                }
            }

            if (currentAsset != null) {
                AnimatedContent(
                    targetState = currentAsset.title,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "aerial_title"
                ) { title ->
                    Text(
                        text = title,
                        style = MaterialTheme.typography.headlineSmall,
                        color = SoftMist.copy(alpha = 0.94f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (settings.showLocationCaptions && !currentCaption.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                AnimatedContent(
                    targetState = currentCaption.orEmpty(),
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "aerial_caption"
                ) { caption ->
                    Text(
                        text = caption,
                        style = MaterialTheme.typography.bodyLarge,
                        color = SoftMist.copy(alpha = 0.78f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        AnimatedVisibility(
            visible = showControls,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(ObsidianVoid.copy(alpha = 0.78f), Color.Transparent)
                        )
                    )
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(horizontal = 32.dp, vertical = 20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    shape = CircleShape,
                    color = ObsidianVoid.copy(alpha = 0.6f),
                    border = BorderStroke(1.dp, BorderHairline.copy(alpha = 0.8f))
                ) {
                    IconButton(
                        onClick = onExit,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .tvFocusScale(shape = CircleShape, focusedBorderColor = GlacierIce)
                            .testTag("exit_screensaver_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.cd_exit_screensaver),
                            tint = SoftMist
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = ObsidianVoid.copy(alpha = 0.6f),
                        border = BorderStroke(1.dp, BorderHairline.copy(alpha = 0.8f))
                    ) {
                        Text(
                            text = "◀ Prev   OK Play/Pause   Next ▶",
                            style = MaterialTheme.typography.labelSmall,
                            color = MutedCloud,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(50),
                        color = ObsidianVoid.copy(alpha = 0.6f),
                        border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.45f))
                    ) {
                        Text(
                            text = settings.quality.badge,
                            style = MaterialTheme.typography.labelSmall,
                            color = ChampagneGold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                        )
                    }

                    if (currentAsset != null) {
                        val isFav = currentAsset.id in favoriteIds
                        Surface(
                            shape = CircleShape,
                            color = ObsidianVoid.copy(alpha = 0.6f),
                            border = BorderStroke(1.dp, BorderHairline.copy(alpha = 0.8f))
                        ) {
                            IconButton(
                                onClick = {
                                    controlsTouchTick++
                                    onToggleFavorite(currentAsset.id)
                                },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .tvFocusScale(shape = CircleShape, focusedBorderColor = SoftRose)
                                    .testTag("screensaver_favorite_button")
                            ) {
                                Icon(
                                    imageVector = if (isFav) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                    contentDescription = stringResource(R.string.cd_favorite),
                                    tint = if (isFav) SoftRose else SoftMist
                                )
                            }
                        }
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = showControls,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(bottom = 26.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(50),
                color = ObsidianVoid.copy(alpha = 0.72f),
                border = BorderStroke(1.dp, BorderHairline.copy(alpha = 0.85f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    IconButton(
                        onClick = { skipPrevious() },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .tvFocusScale(shape = CircleShape, focusedBorderColor = GlacierIce)
                            .testTag("screensaver_prev_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.SkipPrevious,
                            contentDescription = stringResource(R.string.cd_previous),
                            tint = SoftMist
                        )
                    }

                    Surface(
                        shape = CircleShape,
                        color = GlacierIce
                    ) {
                        IconButton(
                            onClick = { togglePlayPause() },
                            modifier = Modifier
                                .size(50.dp)
                                .tvFocusScale(shape = CircleShape, focusedBorderColor = SoftMist)
                                .testTag("screensaver_play_pause_button")
                        ) {
                            Icon(
                                imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                contentDescription = stringResource(R.string.cd_play_pause),
                                tint = ObsidianVoid
                            )
                        }
                    }

                    IconButton(
                        onClick = { skipNext() },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .tvFocusScale(shape = CircleShape, focusedBorderColor = GlacierIce)
                            .testTag("screensaver_next_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.SkipNext,
                            contentDescription = stringResource(R.string.cd_next),
                            tint = SoftMist
                        )
                    }

                    Text(
                        text = if (playlist.isNotEmpty()) "${currentIndex + 1}/${playlist.size}" else "0/0",
                        style = MaterialTheme.typography.labelLarge,
                        color = MutedCloud,
                        modifier = Modifier.padding(end = 6.dp)
                    )
                }
            }
        }
    }
}

package com.example.service

import android.content.pm.ActivityInfo
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Build
import android.service.dreams.DreamService
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextClock
import android.widget.TextView
import androidx.annotation.OptIn
import androidx.core.content.res.ResourcesCompat
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import com.example.R
import com.example.data.local.UsbVideoScanner
import com.example.data.model.ScreensaverSettings
import com.example.data.model.UsbVideoItem
import com.example.data.model.supportsHdrPlayback
import com.example.data.preferences.AerialPreferencesRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.sin

@OptIn(UnstableApi::class)
class AerialDreamService : DreamService() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var player: ExoPlayer? = null
    private var playlist: List<UsbVideoItem> = emptyList()
    private var activeSettings: ScreensaverSettings = ScreensaverSettings()
    private var overlayJob: Job? = null

    private var titleView: TextView? = null
    private var folderView: TextView? = null
    private var overlayContainer: LinearLayout? = null

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        isInteractive = false
        isFullscreen = true
        isScreenBright = true
        setContentView(buildDreamLayout())
    }

    override fun onDreamingStarted() {
        super.onDreamingStarted()
        startUsbPlayback()
    }

    override fun onDreamingStopped() {
        overlayJob?.cancel()
        overlayJob = null
        player?.release()
        player = null
        super.onDreamingStopped()
    }

    override fun onDetachedFromWindow() {
        overlayJob?.cancel()
        player?.release()
        player = null
        serviceScope.cancel()
        super.onDetachedFromWindow()
    }

    private fun buildDreamLayout(): View {
        val root = FrameLayout(this).apply {
            setBackgroundColor(Color.BLACK)
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        }

        val playerView = PlayerView(this).apply {
            id = View.generateViewId()
            useController = false
            resizeMode = AspectRatioFrameLayout.RESIZE_MODE_ZOOM
            setShowBuffering(PlayerView.SHOW_BUFFERING_NEVER)
            setShutterBackgroundColor(Color.BLACK)
            setKeepContentOnPlayerReset(true)
            setBackgroundColor(Color.BLACK)
            tag = "dream_player_view"
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
        }
        root.addView(playerView)

        val scrim = View(this).apply {
            background = GradientDrawable(
                GradientDrawable.Orientation.BOTTOM_TOP,
                intArrayOf(
                    Color.argb(175, 0, 0, 0),
                    Color.argb(55, 0, 0, 0),
                    Color.TRANSPARENT
                )
            )
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                dp(250),
                Gravity.BOTTOM
            )
        }
        root.addView(scrim)

        val outfitTypeface = ResourcesCompat.getFont(this, R.font.outfit) ?: Typeface.SANS_SERIF
        val interTypeface = ResourcesCompat.getFont(this, R.font.inter) ?: Typeface.SANS_SERIF

        val overlay = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.START
            setPadding(dp(40), dp(24), dp(40), dp(42))
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.WRAP_CONTENT,
                Gravity.BOTTOM or Gravity.START
            )
        }
        overlayContainer = overlay

        val timeClock = TextClock(this).apply {
            format12Hour = "h:mm"
            format24Hour = "HH:mm"
            setTextColor(Color.argb(242, 234, 240, 247))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 58f)
            typeface = outfitTypeface
            letterSpacing = -0.02f
            setShadowLayer(18f, 0f, 4f, Color.argb(160, 0, 0, 0))
            tag = "dream_clock"
        }
        overlay.addView(timeClock)

        val dateClock = TextClock(this).apply {
            format12Hour = "EEEE, MMMM d"
            format24Hour = "EEEE, d MMMM"
            setTextColor(Color.argb(210, 142, 197, 252))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f)
            typeface = interTypeface
            setPadding(dp(2), dp(2), 0, dp(12))
            setShadowLayer(10f, 0f, 2f, Color.argb(140, 0, 0, 0))
            tag = "dream_date"
        }
        overlay.addView(dateClock)

        val title = TextView(this).apply {
            setTextColor(Color.argb(235, 234, 240, 247))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 19f)
            typeface = outfitTypeface
            maxLines = 1
            setShadowLayer(12f, 0f, 2f, Color.argb(150, 0, 0, 0))
        }
        titleView = title
        overlay.addView(title)

        val folder = TextView(this).apply {
            setTextColor(Color.argb(180, 190, 204, 222))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f)
            typeface = interTypeface
            maxLines = 1
            setPadding(0, dp(3), 0, 0)
            setShadowLayer(10f, 0f, 2f, Color.argb(140, 0, 0, 0))
        }
        folderView = folder
        overlay.addView(folder)

        root.addView(overlay)
        return root
    }

    private fun startUsbPlayback() {
        val prefsRepo = AerialPreferencesRepository(applicationContext)
        val scanner = UsbVideoScanner(applicationContext)

        serviceScope.launch {
            activeSettings = prefsRepo.settings.first()
            val treeUri = prefsRepo.usbTreeUri.first()
            val fileUris = prefsRepo.individualVideoUris.first()
            val urlVideos = prefsRepo.customUrlVideos.first()
            val favoriteIds = prefsRepo.favoriteIds.first()
            applyOverlayVisibility()

            if (treeUri.isNullOrBlank() && fileUris.isEmpty() && urlVideos.isEmpty()) {
                titleView?.text = getString(R.string.empty_usb_title)
                folderView?.text = getString(R.string.empty_usb_subtitle)
                return@launch
            }

            val localVideos = if (!treeUri.isNullOrBlank() || fileUris.isNotEmpty()) {
                scanner.scanSources(treeUri, fileUris).getOrNull().orEmpty()
            } else {
                emptyList()
            }
            val videos = (localVideos + urlVideos).distinctBy { it.uriString }
            if (videos.isEmpty()) {
                titleView?.text = getString(R.string.error_usb_title)
                folderView?.text = getString(R.string.error_usb_subtitle)
                return@launch
            }

            val folderScoped = if (activeSettings.selectedFolder != "All") {
                videos.filter { it.folderName == activeSettings.selectedFolder }.ifEmpty { videos }
            } else {
                videos
            }

            val baseList = if (activeSettings.playFavoritesOnly && favoriteIds.isNotEmpty()) {
                folderScoped.filter { it.id in favoriteIds }.ifEmpty { folderScoped }
            } else {
                folderScoped
            }
            playlist = if (activeSettings.autoShuffle) baseList.shuffled() else baseList

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val useHdr = activeSettings.enableHdrColorMode && supportsHdrPlayback()
                window?.colorMode = if (useHdr) {
                    ActivityInfo.COLOR_MODE_HDR
                } else {
                    ActivityInfo.COLOR_MODE_DEFAULT
                }
            }

            val exoPlayer = ExoPlayer.Builder(this@AerialDreamService).build().apply {
                volume = 0f
                videoScalingMode = C.VIDEO_SCALING_MODE_SCALE_TO_FIT_WITH_CROPPING
                repeatMode = if (activeSettings.loopCurrent) {
                    Player.REPEAT_MODE_ONE
                } else {
                    Player.REPEAT_MODE_ALL
                }
                val mediaItems = playlist.map { video ->
                    MediaItem.Builder()
                        .setUri(Uri.parse(video.uriString))
                        .setMediaId(video.id)
                        .build()
                }
                setMediaItems(mediaItems)
                prepare()
                playWhenReady = true
            }
            player = exoPlayer

            window?.decorView?.findViewWithTag<PlayerView>("dream_player_view")?.player = exoPlayer
            startOverlayLoop()
        }
    }

    private fun applyOverlayVisibility() {
        val overlay = overlayContainer ?: return
        overlay.findViewWithTag<View>("dream_clock")?.visibility =
            if (activeSettings.showClock) View.VISIBLE else View.GONE
        overlay.findViewWithTag<View>("dream_date")?.visibility =
            if (activeSettings.showClock && activeSettings.showDate) View.VISIBLE else View.GONE
        titleView?.visibility =
            if (activeSettings.showVideoTitle) View.VISIBLE else View.GONE
        folderView?.visibility =
            if (activeSettings.showVideoTitle) View.VISIBLE else View.GONE
    }

    private fun startOverlayLoop() {
        overlayJob?.cancel()
        overlayJob = serviceScope.launch {
            var tick = 0
            while (isActive) {
                val p = player
                if (p != null && playlist.isNotEmpty() && activeSettings.showVideoTitle) {
                    val mediaId = p.currentMediaItem?.mediaId
                    val video = playlist.firstOrNull { it.id == mediaId } ?: playlist.firstOrNull()
                    if (video != null) {
                        if (titleView?.text?.toString() != video.title) {
                            titleView?.text = video.title
                        }
                        val meta = listOfNotNull(
                            video.folderName.takeIf { it.isNotBlank() },
                            video.extensionBadge,
                            video.formattedSize.takeIf { it.isNotBlank() }
                        ).joinToString("  ·  ")
                        if (folderView?.text?.toString() != meta) {
                            folderView?.text = meta
                        }
                    }
                }

                if (activeSettings.oledDrift) {
                    val angle = tick * 0.08
                    overlayContainer?.translationX = (sin(angle) * dp(12)).toFloat()
                    overlayContainer?.translationY = (cos(angle * 0.7) * dp(8)).toFloat()
                } else {
                    overlayContainer?.translationX = 0f
                    overlayContainer?.translationY = 0f
                }

                tick++
                delay(1500L)
            }
        }
    }

    private fun dp(value: Int): Int {
        return TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,
            value.toFloat(),
            resources.displayMetrics
        ).toInt()
    }
}

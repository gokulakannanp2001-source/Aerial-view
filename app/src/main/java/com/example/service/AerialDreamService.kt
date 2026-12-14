package com.example.service

import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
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
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import com.example.R
import com.example.data.model.AerialAsset
import com.example.data.model.AerialSettings
import com.example.data.model.supportsHdrPlayback
import com.example.data.preferences.AerialPreferencesRepository
import com.example.data.remote.AppleAerialFeedClient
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
    private var playlist: List<AerialAsset> = emptyList()
    private var activeSettings: AerialSettings = AerialSettings()
    private var overlayJob: Job? = null

    private var captionView: TextView? = null
    private var titleView: TextView? = null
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
        startAerialPlayback()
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
                    Color.argb(170, 7, 9, 13),
                    Color.argb(60, 7, 9, 13),
                    Color.TRANSPARENT
                )
            )
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                dp(260),
                Gravity.BOTTOM
            )
        }
        root.addView(scrim)

        val outfitTypeface = ResourcesCompat.getFont(this, R.font.outfit) ?: Typeface.SANS_SERIF
        val interTypeface = ResourcesCompat.getFont(this, R.font.inter) ?: Typeface.SANS_SERIF

        val overlay = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.START
            setPadding(dp(36), dp(24), dp(36), dp(42))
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
            setShadowLayer(18f, 0f, 4f, Color.argb(140, 0, 0, 0))
            tag = "dream_clock"
        }
        overlay.addView(timeClock)

        val dateClock = TextClock(this).apply {
            format12Hour = "EEEE, MMMM d"
            format24Hour = "EEEE, d MMMM"
            setTextColor(Color.argb(200, 142, 197, 252))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f)
            typeface = interTypeface
            setPadding(dp(2), dp(2), 0, dp(12))
            setShadowLayer(10f, 0f, 2f, Color.argb(120, 0, 0, 0))
            tag = "dream_date"
        }
        overlay.addView(dateClock)

        val title = TextView(this).apply {
            setTextColor(Color.argb(235, 234, 240, 247))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 18f)
            typeface = outfitTypeface
            setShadowLayer(12f, 0f, 2f, Color.argb(130, 0, 0, 0))
        }
        titleView = title
        overlay.addView(title)

        val caption = TextView(this).apply {
            setTextColor(Color.argb(190, 200, 212, 228))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f)
            typeface = interTypeface
            maxLines = 2
            setPadding(0, dp(4), 0, 0)
            setShadowLayer(10f, 0f, 2f, Color.argb(120, 0, 0, 0))
        }
        captionView = caption
        overlay.addView(caption)

        root.addView(overlay)
        playerView.tag = "dream_player_view"
        return root
    }

    private fun startAerialPlayback() {
        val prefsRepo = AerialPreferencesRepository(applicationContext)
        val feedClient = AppleAerialFeedClient()

        serviceScope.launch {
            activeSettings = prefsRepo.settings.first()
            val favoriteIds = prefsRepo.favoriteIds.first()
            applyOverlayVisibility()

            val catalogResult = feedClient.fetchCatalog()
            val assets = catalogResult.getOrNull().orEmpty()
            if (assets.isEmpty()) {
                titleView?.text = getString(R.string.error_feed_title)
                captionView?.text = getString(R.string.error_feed_subtitle)
                return@launch
            }

            val baseList = if (favoriteIds.isNotEmpty()) {
                assets.filter { it.id in favoriteIds }.ifEmpty { assets }
            } else {
                assets
            }
            playlist = if (activeSettings.autoShuffle) baseList.shuffled() else baseList

            val hdrSupported = supportsHdrPlayback()
            val mediaItems = playlist.mapNotNull { asset ->
                asset.resolveStreamUrl(activeSettings.quality, hdrSupported)?.let { url ->
                    MediaItem.Builder().setUri(url).setMediaId(asset.id).build()
                }
            }
            if (mediaItems.isEmpty()) {
                return@launch
            }

            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                val hasHdr = activeSettings.quality == com.example.data.model.VideoQuality.UHD_4K_HDR && hdrSupported
                window?.colorMode = if (hasHdr) {
                    android.content.pm.ActivityInfo.COLOR_MODE_HDR
                } else {
                    android.content.pm.ActivityInfo.COLOR_MODE_DEFAULT
                }
            }

            val exoPlayer = ExoPlayer.Builder(this@AerialDreamService).build().apply {
                volume = 0f
                videoScalingMode = androidx.media3.common.C.VIDEO_SCALING_MODE_SCALE_TO_FIT_WITH_CROPPING
                repeatMode = if (activeSettings.loopCurrent) {
                    Player.REPEAT_MODE_ONE
                } else {
                    Player.REPEAT_MODE_ALL
                }
                setMediaItems(mediaItems)
                prepare()
                playWhenReady = true
            }
            player = exoPlayer

            val root = window?.decorView
            root?.findViewWithTag<PlayerView>("dream_player_view")?.player = exoPlayer

            startOverlayLoop()
        }
    }

    private fun applyOverlayVisibility() {
        val overlay = overlayContainer ?: return
        overlay.findViewWithTag<View>("dream_clock")?.visibility =
            if (activeSettings.showClock) View.VISIBLE else View.GONE
        overlay.findViewWithTag<View>("dream_date")?.visibility =
            if (activeSettings.showClock && activeSettings.showDate) View.VISIBLE else View.GONE
        captionView?.visibility =
            if (activeSettings.showLocationCaptions) View.VISIBLE else View.GONE
    }

    private fun startOverlayLoop() {
        overlayJob?.cancel()
        overlayJob = serviceScope.launch {
            var tick = 0
            while (isActive) {
                val p = player
                if (p != null && playlist.isNotEmpty()) {
                    val mediaId = p.currentMediaItem?.mediaId
                    val asset = playlist.firstOrNull { it.id == mediaId } ?: playlist.firstOrNull()
                    if (asset != null) {
                        if (titleView?.text?.toString() != asset.title) {
                            titleView?.text = asset.title
                        }
                        if (activeSettings.showLocationCaptions) {
                            val sec = (p.currentPosition / 1000L).coerceAtLeast(0L)
                            val newCaption = asset.captionAtSeconds(sec).orEmpty()
                            if (captionView?.text?.toString() != newCaption) {
                                captionView?.animate()?.alpha(0f)?.setDuration(250)?.withEndAction {
                                    captionView?.text = newCaption
                                    captionView?.animate()?.alpha(1f)?.setDuration(350)?.start()
                                }?.start()
                            }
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

package com.example.data.model

import android.content.Context
import android.os.Build
import android.view.Display
import android.view.WindowManager
import java.util.Locale

data class UsbVideoItem(
    val id: String,
    val title: String,
    val uriString: String,
    val folderName: String,
    val mimeType: String,
    val sizeBytes: Long,
    val isRemote: Boolean = false
) {
    val extensionBadge: String
        get() {
            val fromMime = when {
                mimeType.contains("mp4", ignoreCase = true) -> "MP4"
                mimeType.contains("quicktime", ignoreCase = true) -> "MOV"
                mimeType.contains("matroska", ignoreCase = true) -> "MKV"
                mimeType.contains("webm", ignoreCase = true) -> "WEBM"
                mimeType.contains("x-msvideo", ignoreCase = true) -> "AVI"
                mimeType.contains("mp2t", ignoreCase = true) -> "TS"
                else -> null
            }
            if (fromMime != null) return fromMime
            val cleanPath = uriString.substringBefore('?').substringBefore('#')
            val extFromUrl = cleanPath.substringAfterLast('.', "").uppercase(Locale.US)
            if (isRemote && extFromUrl in setOf("MP4", "MOV", "MKV", "WEBM", "M4V", "AVI", "TS", "M3U8")) {
                return extFromUrl
            }
            val ext = title.substringAfterLast('.', "").uppercase(Locale.US)
            return ext.takeIf { it.length in 2..4 } ?: if (isRemote) "URL" else "VIDEO"
        }

    val formattedSize: String
        get() = when {
            sizeBytes <= 0L -> ""
            sizeBytes >= 1_073_741_824L -> String.format(Locale.US, "%.1f GB", sizeBytes / 1_073_741_824.0)
            sizeBytes >= 1_048_576L -> String.format(Locale.US, "%.0f MB", sizeBytes / 1_048_576.0)
            else -> String.format(Locale.US, "%.0f KB", sizeBytes / 1024.0)
        }
}

fun Context.supportsHdrPlayback(): Boolean {
    return try {
        val display: Display? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            this.display
        } else {
            @Suppress("DEPRECATION")
            (getSystemService(Context.WINDOW_SERVICE) as? WindowManager)?.defaultDisplay
        }
        val hdrTypes = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            display?.hdrCapabilities?.supportedHdrTypes ?: intArrayOf()
        } else {
            intArrayOf()
        }
        hdrTypes.isNotEmpty()
    } catch (_: Throwable) {
        false
    }
}

data class ScreensaverSettings(
    val selectedFolder: String = "All",
    val autoShuffle: Boolean = true,
    val playFavoritesOnly: Boolean = false,
    val loopCurrent: Boolean = false,
    val showClock: Boolean = true,
    val showDate: Boolean = true,
    val showVideoTitle: Boolean = true,
    val oledDrift: Boolean = true,
    val enableHdrColorMode: Boolean = false
)

sealed interface UsbLibraryState {
    data object Empty : UsbLibraryState
    data object Scanning : UsbLibraryState
    data class Ready(
        val videos: List<UsbVideoItem>,
        val folderLabel: String
    ) : UsbLibraryState
    data class Error(val message: String) : UsbLibraryState
}

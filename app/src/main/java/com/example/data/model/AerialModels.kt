package com.example.data.model

enum class AerialCategory(val displayName: String) {
    ALL("All"),
    SPACE("Space"),
    CITY("City"),
    NATURE("Nature"),
    OCEAN("Ocean"),
    DESERT("Desert"),
    EARTH("Earth")
}

enum class VideoQuality(val displayName: String, val badge: String) {
    HD_1080_H264("1080p H.264", "1080p"),
    HD_1080_SDR("1080p SDR", "1080p SDR"),
    UHD_4K_SDR("4K SDR", "4K"),
    UHD_4K_HDR("4K HDR", "4K HDR")
}

data class AerialAsset(
    val id: String,
    val title: String,
    val category: AerialCategory,
    val shotId: String,
    val url1080H264: String?,
    val url1080Sdr: String?,
    val url4kSdr: String?,
    val url4kHdr: String?,
    val pointsOfInterest: Map<Long, String>
) {
    fun resolveStreamUrl(preferred: VideoQuality): String? {
        return when (preferred) {
            VideoQuality.UHD_4K_HDR -> url4kHdr ?: url4kSdr ?: url1080Sdr ?: url1080H264
            VideoQuality.UHD_4K_SDR -> url4kSdr ?: url1080Sdr ?: url1080H264 ?: url4kHdr
            VideoQuality.HD_1080_SDR -> url1080Sdr ?: url1080H264 ?: url4kSdr ?: url4kHdr
            VideoQuality.HD_1080_H264 -> url1080H264 ?: url1080Sdr ?: url4kSdr ?: url4kHdr
        }
    }

    val availableQualityBadges: List<String>
        get() = buildList {
            if (url4kHdr != null) add("4K HDR")
            else if (url4kSdr != null) add("4K")
            if (url1080H264 != null || url1080Sdr != null) add("1080p")
        }

    fun captionAtSeconds(seconds: Long): String? {
        if (pointsOfInterest.isEmpty()) return null
        val matched = pointsOfInterest.entries
            .filter { it.key <= seconds }
            .maxByOrNull { it.key }
        return matched?.value ?: pointsOfInterest.entries.minByOrNull { it.key }?.value
    }
}

data class AerialSettings(
    val quality: VideoQuality = VideoQuality.HD_1080_H264,
    val autoShuffle: Boolean = true,
    val loopCurrent: Boolean = false,
    val showClock: Boolean = true,
    val showDate: Boolean = true,
    val showLocationCaptions: Boolean = true,
    val oledDrift: Boolean = true
)

sealed interface AerialCatalogState {
    data object Loading : AerialCatalogState
    data class Success(
        val assets: List<AerialAsset>,
        val lastUpdatedEpochMs: Long
    ) : AerialCatalogState
    data class Error(val message: String) : AerialCatalogState
}

package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.ScreensaverSettings
import com.example.data.model.UsbVideoItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONObject

private val Context.skydriftDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "skydrift_usb_preferences"
)

class AerialPreferencesRepository(private val context: Context) {

    val usbTreeUri: Flow<String?> = context.skydriftDataStore.data.map { prefs ->
        prefs[KEY_USB_TREE_URI]?.takeIf { it.isNotBlank() }
    }

    val individualVideoUris: Flow<Set<String>> = context.skydriftDataStore.data.map { prefs ->
        prefs[KEY_INDIVIDUAL_URIS] ?: emptySet()
    }

    val customUrlVideos: Flow<List<UsbVideoItem>> = context.skydriftDataStore.data.map { prefs ->
        val rawSet = prefs[KEY_CUSTOM_URL_VIDEOS] ?: emptySet()
        rawSet.mapNotNull { entry ->
            runCatching {
                val obj = JSONObject(entry)
                val url = obj.optString("url").trim()
                if (url.isBlank()) return@runCatching null
                val title = obj.optString("title").trim().ifBlank { deriveTitleFromUrl(url) }
                UsbVideoItem(
                    id = url,
                    title = title,
                    uriString = url,
                    folderName = "Web URL",
                    mimeType = "",
                    sizeBytes = 0L,
                    isRemote = true
                )
            }.getOrNull()
        }.sortedBy { it.title.lowercase() }
    }

    val favoriteIds: Flow<Set<String>> = context.skydriftDataStore.data.map { prefs ->
        prefs[KEY_FAVORITE_IDS] ?: emptySet()
    }

    val settings: Flow<ScreensaverSettings> = context.skydriftDataStore.data.map { prefs ->
        ScreensaverSettings(
            selectedFolder = prefs[KEY_SELECTED_FOLDER]?.takeIf { it.isNotBlank() } ?: "All",
            autoShuffle = prefs[KEY_AUTO_SHUFFLE] ?: true,
            playFavoritesOnly = prefs[KEY_FAVORITES_ONLY] ?: false,
            loopCurrent = prefs[KEY_LOOP_CURRENT] ?: false,
            showClock = prefs[KEY_SHOW_CLOCK] ?: true,
            showDate = prefs[KEY_SHOW_DATE] ?: true,
            showVideoTitle = prefs[KEY_SHOW_TITLE] ?: true,
            oledDrift = prefs[KEY_OLED_DRIFT] ?: true,
            enableHdrColorMode = prefs[KEY_HDR_COLOR_MODE] ?: false
        )
    }

    suspend fun setUsbTreeUri(uri: String?) {
        context.skydriftDataStore.edit { prefs ->
            if (uri.isNullOrBlank()) {
                prefs.remove(KEY_USB_TREE_URI)
            } else {
                prefs[KEY_USB_TREE_URI] = uri
            }
        }
    }

    suspend fun addIndividualVideoUris(uris: Collection<String>) {
        context.skydriftDataStore.edit { prefs ->
            val current = prefs[KEY_INDIVIDUAL_URIS] ?: emptySet()
            prefs[KEY_INDIVIDUAL_URIS] = current + uris
        }
    }

    suspend fun addCustomVideoUrl(url: String, customTitle: String) {
        val cleanUrl = url.trim()
        val cleanTitle = customTitle.trim().ifBlank { deriveTitleFromUrl(cleanUrl) }
        val encoded = JSONObject()
            .put("url", cleanUrl)
            .put("title", cleanTitle)
            .toString()
        context.skydriftDataStore.edit { prefs ->
            val current = (prefs[KEY_CUSTOM_URL_VIDEOS] ?: emptySet())
                .filterNot { entry ->
                    runCatching { JSONObject(entry).optString("url") == cleanUrl }.getOrDefault(false)
                }
                .toSet()
            prefs[KEY_CUSTOM_URL_VIDEOS] = current + encoded
        }
    }

    suspend fun removeCustomVideoUrl(url: String) {
        context.skydriftDataStore.edit { prefs ->
            val current = prefs[KEY_CUSTOM_URL_VIDEOS] ?: emptySet()
            prefs[KEY_CUSTOM_URL_VIDEOS] = current.filterNot { entry ->
                runCatching { JSONObject(entry).optString("url") == url }.getOrDefault(false)
            }.toSet()
        }
    }

    suspend fun clearCustomVideoUrls() {
        context.skydriftDataStore.edit { prefs ->
            prefs.remove(KEY_CUSTOM_URL_VIDEOS)
        }
    }

    suspend fun clearAllSources() {
        context.skydriftDataStore.edit { prefs ->
            prefs.remove(KEY_USB_TREE_URI)
            prefs.remove(KEY_INDIVIDUAL_URIS)
            prefs.remove(KEY_CUSTOM_URL_VIDEOS)
        }
    }

    private fun deriveTitleFromUrl(url: String): String {
        val path = url.substringBefore('?').substringBefore('#')
        val last = path.substringAfterLast('/').substringBeforeLast('.')
        return last
            .replace("%20", " ")
            .replace('_', ' ')
            .replace('-', ' ')
            .replace(Regex("\\s+"), " ")
            .trim()
            .ifBlank { "Web Video" }
    }

    suspend fun toggleFavorite(id: String) {
        context.skydriftDataStore.edit { prefs ->
            val current = prefs[KEY_FAVORITE_IDS] ?: emptySet()
            prefs[KEY_FAVORITE_IDS] = if (id in current) current - id else current + id
        }
    }

    suspend fun setSelectedFolder(folder: String) {
        context.skydriftDataStore.edit { it[KEY_SELECTED_FOLDER] = folder.ifBlank { "All" } }
    }

    suspend fun setAutoShuffle(enabled: Boolean) {
        context.skydriftDataStore.edit { it[KEY_AUTO_SHUFFLE] = enabled }
    }

    suspend fun setPlayFavoritesOnly(enabled: Boolean) {
        context.skydriftDataStore.edit { it[KEY_FAVORITES_ONLY] = enabled }
    }

    suspend fun setLoopCurrent(enabled: Boolean) {
        context.skydriftDataStore.edit { it[KEY_LOOP_CURRENT] = enabled }
    }

    suspend fun setShowClock(enabled: Boolean) {
        context.skydriftDataStore.edit { it[KEY_SHOW_CLOCK] = enabled }
    }

    suspend fun setShowDate(enabled: Boolean) {
        context.skydriftDataStore.edit { it[KEY_SHOW_DATE] = enabled }
    }

    suspend fun setShowVideoTitle(enabled: Boolean) {
        context.skydriftDataStore.edit { it[KEY_SHOW_TITLE] = enabled }
    }

    suspend fun setOledDrift(enabled: Boolean) {
        context.skydriftDataStore.edit { it[KEY_OLED_DRIFT] = enabled }
    }

    suspend fun setEnableHdrColorMode(enabled: Boolean) {
        context.skydriftDataStore.edit { it[KEY_HDR_COLOR_MODE] = enabled }
    }

    companion object {
        private val KEY_USB_TREE_URI = stringPreferencesKey("usb_tree_uri")
        private val KEY_INDIVIDUAL_URIS = stringSetPreferencesKey("individual_video_uris")
        private val KEY_CUSTOM_URL_VIDEOS = stringSetPreferencesKey("custom_video_urls")
        private val KEY_FAVORITE_IDS = stringSetPreferencesKey("favorite_ids")
        private val KEY_SELECTED_FOLDER = stringPreferencesKey("selected_folder")
        private val KEY_AUTO_SHUFFLE = booleanPreferencesKey("auto_shuffle")
        private val KEY_FAVORITES_ONLY = booleanPreferencesKey("play_favorites_only")
        private val KEY_LOOP_CURRENT = booleanPreferencesKey("loop_current")
        private val KEY_SHOW_CLOCK = booleanPreferencesKey("show_clock")
        private val KEY_SHOW_DATE = booleanPreferencesKey("show_date")
        private val KEY_SHOW_TITLE = booleanPreferencesKey("show_video_title")
        private val KEY_OLED_DRIFT = booleanPreferencesKey("oled_drift")
        private val KEY_HDR_COLOR_MODE = booleanPreferencesKey("hdr_color_mode")
    }
}

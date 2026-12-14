package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.AerialSettings
import com.example.data.model.VideoQuality
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.aerialDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "skydrift_preferences"
)

class AerialPreferencesRepository(private val context: Context) {

    val favoriteIds: Flow<Set<String>> = context.aerialDataStore.data.map { prefs ->
        prefs[KEY_FAVORITE_IDS] ?: emptySet()
    }

    val settings: Flow<AerialSettings> = context.aerialDataStore.data.map { prefs ->
        val qualityName = prefs[KEY_QUALITY] ?: VideoQuality.HD_1080_H264.name
        val quality = runCatching { VideoQuality.valueOf(qualityName) }
            .getOrDefault(VideoQuality.HD_1080_H264)
        AerialSettings(
            quality = quality,
            autoShuffle = prefs[KEY_AUTO_SHUFFLE] ?: true,
            loopCurrent = prefs[KEY_LOOP_CURRENT] ?: false,
            showClock = prefs[KEY_SHOW_CLOCK] ?: true,
            showDate = prefs[KEY_SHOW_DATE] ?: true,
            showLocationCaptions = prefs[KEY_SHOW_POI] ?: true,
            oledDrift = prefs[KEY_OLED_DRIFT] ?: true
        )
    }

    suspend fun toggleFavorite(id: String) {
        context.aerialDataStore.edit { prefs ->
            val current = prefs[KEY_FAVORITE_IDS] ?: emptySet()
            prefs[KEY_FAVORITE_IDS] = if (id in current) current - id else current + id
        }
    }

    suspend fun setQuality(quality: VideoQuality) {
        context.aerialDataStore.edit { it[KEY_QUALITY] = quality.name }
    }

    suspend fun setAutoShuffle(enabled: Boolean) {
        context.aerialDataStore.edit { it[KEY_AUTO_SHUFFLE] = enabled }
    }

    suspend fun setLoopCurrent(enabled: Boolean) {
        context.aerialDataStore.edit { it[KEY_LOOP_CURRENT] = enabled }
    }

    suspend fun setShowClock(enabled: Boolean) {
        context.aerialDataStore.edit { it[KEY_SHOW_CLOCK] = enabled }
    }

    suspend fun setShowDate(enabled: Boolean) {
        context.aerialDataStore.edit { it[KEY_SHOW_DATE] = enabled }
    }

    suspend fun setShowLocationCaptions(enabled: Boolean) {
        context.aerialDataStore.edit { it[KEY_SHOW_POI] = enabled }
    }

    suspend fun setOledDrift(enabled: Boolean) {
        context.aerialDataStore.edit { it[KEY_OLED_DRIFT] = enabled }
    }

    companion object {
        private val KEY_FAVORITE_IDS = stringSetPreferencesKey("favorite_ids")
        private val KEY_QUALITY = stringPreferencesKey("video_quality")
        private val KEY_AUTO_SHUFFLE = booleanPreferencesKey("auto_shuffle")
        private val KEY_LOOP_CURRENT = booleanPreferencesKey("loop_current")
        private val KEY_SHOW_CLOCK = booleanPreferencesKey("show_clock")
        private val KEY_SHOW_DATE = booleanPreferencesKey("show_date")
        private val KEY_SHOW_POI = booleanPreferencesKey("show_poi")
        private val KEY_OLED_DRIFT = booleanPreferencesKey("oled_drift")
    }
}
